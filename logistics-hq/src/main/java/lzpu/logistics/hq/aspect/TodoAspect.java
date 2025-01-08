package lzpu.logistics.hq.aspect;

import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.schedule.dao.ProjectScheduleInfo;
import lzpu.logistics.hq.schedule.ProjectScheduleManager;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import lzpu.logistics.hq.service.IHqProjectsService;
import lzpu.logistics.hq.service.IHqShigoongApprService;
import lzpu.logistics.hq.service.IHqTodoService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * TodoAspect 负责处理与待办事项（Todo）相关的切面逻辑，
 * 如项目审批、合同会签等流程触发时更新待办事项。
 * 定时任务功能已抽取至 ProjectScheduleManager 中。
 */
@Aspect
@Component
public class TodoAspect {

    @Autowired
    private IHqProjectsService projectsService;

    @Autowired
    private IHqTodoService hqTodoService;

    @Autowired
    private IHqPrepBudgetProcessService hqPrepBudgetProcessService;

    @Autowired
    private IHqShigoongApprService hqShigoongApprService;

    @Autowired
    private RedisCache redisCache;

    /**
     * 注入抽取出的项目调度管理类，用于管理项目状态或定时任务逻辑。
     */
    @Autowired
    private ProjectScheduleManager projectScheduleManager;

    // HqPrepBudgetProcessServiceImpl 类中 approval 方法的切入点
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqPrepBudgetProcessServiceImpl.approval(..))")
    public void prepareBudget() {
    }

    // prepareBudget 切入点的返回通知
    @AfterReturning(pointcut = "prepareBudget()", returning = "process")
    public void prepareBudgetPending(JoinPoint joinPoint, HqPrepBudgetProcess process) {
        HqProjects project = getProjectByNumber(process.getPjtNumber());
        List<HqPrepBudgetProcess> processes = hqPrepBudgetProcessService.selectProjectFlowWithUsers(process.getPjtNumber());
        if (project != null && processes.size() > 1) {
            String content;
            switch (process.getProcName().intValue()) {
                case 1:
                    content = "待修改项目";
                    break;
                case 2:
                    content = "待部门审批";
                    break;
                case 3:
                    content = "待上传预算";
                    break;
                case 4:
                    content = "待审核预算";
                    break;
                default:
                    content = "待事前审批";
                    break;
            }
            createTodo(project.getId(), process.getApprovalUserId(), content);
        }
    }

    // HqPreApprovalInfoServiceImpl 类中 preApproval 方法的切入点
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqPreApprovalInfoServiceImpl.preApproval(..))")
    public void preApprovalPointcut() {
    }

    // preApproval 切入点的返回通知
    @AfterReturning(pointcut = "preApprovalPointcut()", returning = "info")
    public void preApprovalPending(JoinPoint joinPoint, HqPreApprovalInfo info) {
        HqProjects project = getProjectByNumber(info.getPjtNumber());
        if (project != null && "已完成事前审批".equals(info.getStatus())) {
            createTodo(project.getId(), project.getPrincipalId(), "合同会签");
        }
    }

    // HqCountersignServiceImpl 类中 start 方法的切入点
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCountersignServiceImpl.start(..))")
    public void contractSigningPoint() {
    }

    @AfterReturning(pointcut = "contractSigningPoint()", returning = "countersign")
    public void contractSigningPending(JoinPoint joinPoint, HqCountersign countersign) {
        HqProjects project = getProjectByNumber(countersign.getPjtNumber());
        if (project != null) {
            if (project.getStatus() == 5) {
                createTodo(project.getId(), project.getConManagerId(), "验收申请");
            } else {
                if (redisCache.getCacheObject("countersign:conManager:" + countersign.getPjtNumber()) != null) {
                    createTodo(project.getId(), project.getConManagerId(), "待验收");

                    // 创建并存储项目信息
                    ProjectScheduleInfo info = new ProjectScheduleInfo(
                            countersign.getPjtNumber(),
                            LocalDateTime.now(),
                            true,
                            project.getSupervisorUserId(),
                            project.getPrincipalId(),
                            project.getConManagerId(),
                            project.getId()
                    );
                    // 将项目调度信息添加到 ProjectScheduleManager
                    projectScheduleManager.addOrUpdateProjectInfo(info);

                    // 立即执行一次提交工作记录的逻辑
                    submitWorkRecords(countersign.getPjtNumber());
                }
                if (redisCache.getCacheObject("countersign:principal:" + countersign.getPjtNumber()) != null)
                    createTodo(project.getId(), project.getConManagerId(), "待开工");
            }
        }
    }

    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqShigoongApprServiceImpl.insertHqShigoongAppr(..))")
    public void submitRectificationPointcut() {
    }

    @AfterReturning(pointcut = "submitRectificationPointcut()", returning = "shigoongAppr")
    public void submitRectificationPending(JoinPoint joinPoint, HqShigoongAppr shigoongAppr) {
        HqProjects project = getProjectByNumber(shigoongAppr.getPjtNumber());
        if (project != null)
            if (!shigoongAppr.getContent().equals("常规检查"))
                createTodo(project.getId(), project.getConManagerId(), "待整改");
    }

    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqShigoongApprServiceImpl.toBeFinished(..))")
    public void clickFinishPointcut() {
    }

    @AfterReturning(pointcut = "clickFinishPointcut()", returning = "project")
    public void clickFinishPending(JoinPoint joinPoint, HqProjects project) {
        if (project != null) {
            createTodo(project.getId(), project.getConManagerId(), "待验收");
        }
    }

    /**
     * 提交工作记录时，仍保留在 TodoAspect 中的核心逻辑。
     * 如果需要由定时任务触发，可以在 ProjectScheduleManager 或其他地方调用此方法。
     */
    public void submitWorkRecords(String pjtNumber) {
        ProjectScheduleInfo info = projectScheduleManager.getProjectInfo(pjtNumber);
        if (info != null) {
            HqTodo supervisor = hqTodoService
                    .lambdaQuery()
                    .eq(HqTodo::getProjId, info.getProjId())
                    .eq(HqTodo::getStatus, 0)
                    .eq(HqTodo::getUserId, info.getSupervisorUserId()
                    ).one();
            HqTodo principal = hqTodoService
                    .lambdaQuery()
                    .eq(HqTodo::getProjId, info.getProjId())
                    .eq(HqTodo::getStatus, 0)
                    .eq(HqTodo::getUserId, info.getPrincipalId())
                    .one();
            if (supervisor == null) {
                createTodo(info.getProjId(), info.getSupervisorUserId(), "待填写工作记录");
            }
            if (principal == null) {
                createTodo(info.getProjId(), info.getPrincipalId(), "待填写工作记录");
            }
        }
    }

    /**
     * 创建新的待办事项的方法
     */
    public void createTodo(Long projId, Long userId, String content) {
        HqTodo hqTodo = new HqTodo();
        hqTodo.setProjId(projId);
        hqTodo.setUserId(userId);
        hqTodo.setContent(content);
        hqTodoService.save(hqTodo);
    }

    /**
     * 根据项目编号获取项目信息
     */
    public HqProjects getProjectByNumber(String pjtNumber) {
        List<HqProjects> projects = projectsService.selectHqProjectsList(new HqProjects() {{
            setPjtNumber(pjtNumber);
        }});

        if (!projects.isEmpty()) {
            return projects.get(0);
        }
        return null;
    }
}
