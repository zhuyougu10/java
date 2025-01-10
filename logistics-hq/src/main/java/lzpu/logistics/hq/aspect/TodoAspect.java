package lzpu.logistics.hq.aspect;

import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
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

import java.math.BigDecimal;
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

    private static final String PROJECT_TODO_PROCESS_KEY_PREFIX = "project:todo:process:";
    private static final String PROJECT_TODO_INFO_KEY_PREFIX = "project:todo:info:";


    // HqPrepBudgetProcessServiceImpl 类中 approval 方法的切入点
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqPrepBudgetProcessServiceImpl.approval(..))")
    public void prepareBudget() {
    }

    // prepareBudget 切入点的返回通知
    // 在 prepareBudgetPending 方法中的修改
    @AfterReturning(pointcut = "prepareBudget()", returning = "process")
    public void prepareBudgetPending(JoinPoint joinPoint, HqPrepBudgetProcess process) {
        HqProjects project = getProjectByNumber(process.getPjtNumber());
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            ApprovalDTO dto = (ApprovalDTO) args[0];
            HqPrepBudgetProcess process1 = hqPrepBudgetProcessService.selectById(dto.getProcId());
            if (process1 != null && process1.getIsAgree() != 0) {
                Long todoId = redisCache.getCacheObject(PROJECT_TODO_PROCESS_KEY_PREFIX + process.getPjtNumber());
                if (todoId != null) {
                    markingCompleted(todoId);
                    redisCache.deleteObject(PROJECT_TODO_PROCESS_KEY_PREFIX + process.getPjtNumber());
                }
            }
        }
        List<HqPrepBudgetProcess> processes = hqPrepBudgetProcessService.selectProjectFlowWithUsers(process.getPjtNumber());
        if (project != null && processes.size() > 1) {
            String content;
            switch (process.getProcName().intValue()) {
                case 1:
                    content = "修改项目";
                    break;
                case 2:
                    content = "部门审批";
                    break;
                case 3:
                    content = "上传预算";
                    break;
                case 4:
                    content = "审核预算";
                    break;
                default:
                    content = "事前审批";
                    break;
            }
            HqTodo todo = createTodo(project.getId(), process.getApprovalUserId(), content);
            if ("事前审批".equals(content)) {
                redisCache.setCacheObject(PROJECT_TODO_INFO_KEY_PREFIX + process.getPjtNumber(), todo.getId());
            } else {
                redisCache.setCacheObject(PROJECT_TODO_PROCESS_KEY_PREFIX + process.getPjtNumber(), todo.getId());
            }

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
            markingCompleted(redisCache.getCacheObject(PROJECT_TODO_INFO_KEY_PREFIX + info.getPjtNumber()));
            redisCache.deleteObject(PROJECT_TODO_INFO_KEY_PREFIX + info.getPjtNumber());
            HqTodo todo = createTodo(project.getId(), project.getPrincipalId(), "合同会签");
        } else if (project != null && project.getStatus() == -1) {
            redisCache.deleteObject(PROJECT_TODO_INFO_KEY_PREFIX + info.getPjtNumber());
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
            // 创建并存储项目信息
            ProjectScheduleInfo info = new ProjectScheduleInfo(
                    countersign.getPjtNumber(),
                    LocalDateTime.now(),
                    false,
                    false,
                    project.getSupervisorUserId(),
                    project.getPrincipalId(),
                    project.getConManagerId(),
                    project.getId(),
                    null
            );
            if (project.getStatus() == 5) {
                info.setCheckActive(true);
                createTodo(project.getId(), project.getConManagerId(), "验收申请");
            } else {
                if (redisCache.getCacheObject("countersign:conManager:" + countersign.getPjtNumber()) != null) {
                    info.setSubmitActive(true);
                    // 将项目调度信息添加到 ProjectScheduleManager
                    projectScheduleManager.addOrUpdateProjectInfo(info);
                    HqTodo todo = createTodo(project.getId(), project.getPrincipalId(), "工作记录");
                    info.setTodoId(todo.getId());
                }
                if (redisCache.getCacheObject("countersign:principal:" + countersign.getPjtNumber()) != null)
                    createTodo(project.getId(), project.getConManagerId(), "开工");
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
                createTodo(project.getId(), project.getConManagerId(), "提交整改");
    }

    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqShigoongApprServiceImpl.toBeFinished(..))")
    public void clickFinishPointcut() {
    }

    @AfterReturning(pointcut = "clickFinishPointcut()", returning = "project")
    public void clickFinishPending(JoinPoint joinPoint, HqProjects project) {
        if (project != null) {
            HqTodo todo = createTodo(project.getId(), project.getConManagerId(), "验收申请");
            ProjectScheduleInfo info = new ProjectScheduleInfo(
                    project.getPjtNumber(),
                    LocalDateTime.now(),
                    false,
                    true,
                    project.getSupervisorUserId(),
                    project.getPrincipalId(),
                    project.getConManagerId(),
                    project.getId(),
                    todo.getId()
            );
            projectScheduleManager.addOrUpdateProjectInfo(info);
        }
    }

    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.insertHqCheck(..)) || " +
            "execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.updateHqCheck(..)) || " +
            "execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.acceptanceNotice(..)) || " +
            "execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.supervisorAuditing(..))")
    public void hqCheckServiceMethods() {
    }

    @AfterReturning(pointcut = "hqCheckServiceMethods()", returning = "check")
    public void handleHqCheckServiceMethods(JoinPoint joinPoint, HqCheck check) {
        HqProjects project = getProjectByNumber(check.getPjtNumber());
        if (project != null) {
            String methodName = joinPoint.getSignature().getName();
            switch (methodName) {
                case "insertHqCheck":
                    handleInsertHqCheck(project, check);
                    break;
                case "updateHqCheck":
                    handleUpdateHqCheck(project, check);
                    break;
                case "acceptanceNotice":
                    handleAcceptanceNotice(project);
                    break;
                case "supervisorAuditing":
                    handleSupervisorAuditing(project, check);
                    break;
                default:
                    break;
            }
        }
    }

    private void handleInsertHqCheck(HqProjects project, HqCheck check) {
        if (check == null || check.getStatus() == 1) {
            HqTodo todo = createTodo(project.getId(), project.getPrincipalId(), "材料审核");
            ProjectScheduleInfo info = new ProjectScheduleInfo(
                    project.getPjtNumber(),
                    LocalDateTime.now(),
                    false,
                    false,
                    project.getSupervisorUserId(),
                    project.getPrincipalId(),
                    project.getConManagerId(),
                    project.getId(),
                    todo.getId()
            );
            projectScheduleManager.addOrUpdateProjectInfo(info);
        }
    }

    private void handleUpdateHqCheck(HqProjects project, HqCheck check) {
        ProjectScheduleInfo info = new ProjectScheduleInfo(
                project.getPjtNumber(),
                LocalDateTime.now(),
                false,
                false,
                project.getSupervisorUserId(),
                project.getPrincipalId(),
                project.getConManagerId(),
                project.getId(),
                null
        );
        HqTodo todo = createTodo(project.getId(), project.getConManagerId(), check.getStatus() == 1 ? "重新申请验收" : "发送验收通知");
        info.setCheckActive(check.getStatus() == 1);
        info.setTodoId(check.getStatus() == 1 ? todo.getId() : null);
        projectScheduleManager.addOrUpdateProjectInfo(info);
    }

    private void handleAcceptanceNotice(HqProjects project) {
        createTodo(project.getId(), project.getSupervisorUserId(), "验收项目");
    }

    private void handleSupervisorAuditing(HqProjects project, HqCheck check) {
        if (check.getCheckStatus() == 3) {
            HqTodo todo = createTodo(project.getId(), project.getConManagerId(), "重新申请验收");
            ProjectScheduleInfo info = new ProjectScheduleInfo(
                    project.getPjtNumber(),
                    LocalDateTime.now(),
                    false,
                    true,
                    project.getSupervisorUserId(),
                    project.getPrincipalId(),
                    project.getConManagerId(),
                    project.getId(),
                    todo.getId()
            );
            projectScheduleManager.addOrUpdateProjectInfo(info);
        } else {
            createTodo(project.getId(), project.getPrincipalId(), "工程评价");
            createTodo(project.getId(), project.getConManagerId(), "结算送审");
            if (project.getUnpaid().compareTo(BigDecimal.ZERO) > 0) {
                createTodo(project.getId(), project.getConManagerId(), "请款");
            }
            projectScheduleManager.stopProject(project.getPjtNumber());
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
                    .eq(HqTodo::getUserId, info.getSupervisorUserId())
                    .one();
            HqTodo principal = hqTodoService
                    .lambdaQuery()
                    .eq(HqTodo::getProjId, info.getProjId())
                    .eq(HqTodo::getStatus, 0)
                    .eq(HqTodo::getUserId, info.getPrincipalId())
                    .one();
            if (supervisor == null) {
                HqTodo todo = createTodo(info.getProjId(), info.getSupervisorUserId(), "待填写工作记录");
                info.setTodoId(todo.getId());
                projectScheduleManager.addOrUpdateProjectInfo(info);
            }
            if (principal == null) {
                HqTodo todo = createTodo(info.getProjId(), info.getPrincipalId(), "待填写工作记录");
                info.setTodoId(todo.getId());
                projectScheduleManager.addOrUpdateProjectInfo(info);
            }
        }
    }

    public void acceptanceReminder(String pjtNumber) {
        ProjectScheduleInfo info = projectScheduleManager.getProjectInfo(pjtNumber);
        if (info != null) {
            HqTodo manager = hqTodoService
                    .lambdaQuery()
                    .eq(HqTodo::getId, info.getTodoId())
                    .eq(HqTodo::getStatus, 0)
                    .eq(HqTodo::getUserId, info.getManagerId())
                    .one();
            if (manager == null) {
                HqTodo todo = createTodo(info.getProjId(), info.getManagerId(), "验收申请");
                info.setTodoId(todo.getId());
                projectScheduleManager.addOrUpdateProjectInfo(info);
            }
        }
    }


    /**
     * 创建新的待办事项的方法
     */
    public HqTodo createTodo(Long projId, Long userId, String content) {
        HqTodo hqTodo = new HqTodo();
        hqTodo.setProjId(projId);
        hqTodo.setUserId(userId);
        hqTodo.setContent(content);
        hqTodoService.save(hqTodo);
        return hqTodo;
    }

    public void markingCompleted(Long id) {
        hqTodoService.lambdaUpdate().eq(HqTodo::getId, id).set(HqTodo::getStatus, 1).update();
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
