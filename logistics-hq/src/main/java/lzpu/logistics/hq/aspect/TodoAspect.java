package lzpu.logistics.hq.aspect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
import lzpu.logistics.hq.domain.dto.DeptPostDTO;
import lzpu.logistics.hq.domain.vo.UserVO;
import lzpu.logistics.hq.schedule.ProjectScheduleManager;
import lzpu.logistics.hq.schedule.dao.ProjectScheduleInfo;
import lzpu.logistics.hq.service.*;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.utils.WeChatUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static lzpu.logistics.hq.utils.Constants.QUEUE_TODO;
import static lzpu.logistics.hq.utils.Constants.TODO_REMINDER;

/**
 * TodoAspect 负责处理与待办事项（Todo）相关的AOP逻辑。在项目审批、合同会签、验收等流程中，
 * 自动创建或更新 HqTodo 的状态与项目进度。
 */
@Slf4j
@Aspect
@Component
public class TodoAspect {

    //-------------------------------------------------------------------------
    // 依赖注入
    //-------------------------------------------------------------------------

    @Autowired
    private IHqProjectsService projectsService;
    @Autowired
    private IHqTodoService hqTodoService;
    @Autowired
    private IHqPrepBudgetProcessService hqPrepBudgetProcessService;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private ProjectScheduleManager projectScheduleManager;
    @Autowired
    private IHqUserService hqUserService;


    /**
     * 预算审批
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqPrepBudgetProcessServiceImpl.approval(..))")
    public void prepareBudget() {
    }

    /**
     * 事前审批
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqPreApprovalInfoServiceImpl.preApproval(..))")
    public void preApprovalPointcut() {
    }

    /**
     * 合同会签
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCountersignServiceImpl.start(..))")
    public void contractSigningPoint() {
    }

    /**
     * 施工审批提交
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqShigoongApprServiceImpl.insertHqShigoongAppr(..))")
    public void submitRectificationPointcut() {
    }

    /**
     * 点击完工
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqShigoongApprServiceImpl.toBeFinished(..))")
    public void clickFinishPointcut() {
    }

    /**
     * 验收相关方法（提交或更新验收，通知监理等）
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.insertHqCheck(..)) || " +
            "execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.updateHqCheck(..)) || " +
            "execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.acceptanceNotice(..)) || " +
            "execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.supervisorAuditing(..))")
    public void hqCheckServiceMethods() {
    }

    /**
     * 工程评价
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqEvaluationServiceImpl.deleteHqEvaluationById(..))")
    public void engineeringEvaluationPointcut() {
    }

    /**
     * 提交结算
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqSettlementReviewServiceImpl.insertHqSettlementReview(..))")
    public void settlementReviewPointcut() {
    }

    /**
     * 审核结算
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqSettlementReviewServiceImpl.updateHqSettlementReview(..))")
    public void auditSettlementPointcut() {
    }

    /**
     * 修改送审状态
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqSettlementReviewServiceImpl.editStatus(..))")
    public void editStatusPointcut() {
    }
    //-------------------------------------------------------------------------
    // Advice 方法：AfterReturning 通知
    //-------------------------------------------------------------------------

    /**
     * 预算审批后，处理待办事项及流程
     */
    @AfterReturning(pointcut = "prepareBudget()", returning = "nextProcess")
    public void prepareBudgetPending(JoinPoint joinPoint, HqPrepBudgetProcess nextProcess) {
        HqProjects project = getProjectByNumber(nextProcess.getPjtNumber());
        List<UserVO> users = hqUserService.getUsersByDeptOrPost(new DeptPostDTO() {{
            setDeptId(101L);
        }});
        if (project != null) {
            Long procName = nextProcess.getProcName();
            Long approvalUserId = nextProcess.getApprovalUserId();
            String processContent = getProcessContent(project.getPjtType(), procName);
            Long projectId = project.getId();
            List<Long> nextUserId = new ArrayList<>();
            nextUserId.add(approvalUserId);
            ApprovalDTO nowProcess = (ApprovalDTO) joinPoint.getArgs()[0];
            if (nowProcess != null) {
                HqPrepBudgetProcess process = hqPrepBudgetProcessService.selectById(nowProcess.getProcId());

                Long userId = SecurityUtils.getUserId();
                if (process.getProcName() == 2 && project.getPjtType() == 1) {
                    List<Long> nowUserId = users.stream().map(UserVO::getUserId).collect(Collectors.toList());
                    hqTodoService.remove(new LambdaQueryWrapper<HqTodo>()
                            .eq(HqTodo::getProcessName, "1" + process.getProcName())
                            .eq(HqTodo::getStatus, 0L)
                            .in(HqTodo::getUserId, nowUserId));
                }
                completeTodo(userId, "1" + process.getProcName());
            }

            if (nextProcess.getProcName() == 2 && project.getPjtType() == 1) {

                nextUserId = users.stream()
                        .map(UserVO::getUserId)
                        .filter(userId -> !Objects.equals(userId, project.getPrincipalId()))
                        .collect(Collectors.toList());
            }


            nextUserId.forEach(userId -> {
                createTodo(projectId, userId, !processContent.equals("事前审批") ? "1" + nextProcess.getProcName() : "2", processContent);
                pushToDoReminders(userId, project.getName(), processContent);
            });
        }


    }

    /**
     * 事前审批完成后，处理待办事项及流程
     */
    @AfterReturning(pointcut = "preApprovalPointcut()", returning = "info")
    public void preApprovalPending(JoinPoint joinPoint, HqPreApprovalInfo info) {

    }

    /**
     * 合同会签后，处理开工或提交工作记录的待办
     */
    @AfterReturning(pointcut = "contractSigningPoint()", returning = "countersign")
    public void contractSigningPending(JoinPoint joinPoint, HqCountersign countersign) {

    }

    /**
     * 施工审批提交后，如果内容非常规检查则创建“提交整改”待办
     */
    @AfterReturning(pointcut = "submitRectificationPointcut()", returning = "shigoongAppr")
    public void submitRectificationPending(JoinPoint joinPoint, HqShigoongAppr shigoongAppr) {

    }

    /**
     * 点击完工后，提醒验收
     */
    @AfterReturning(pointcut = "clickFinishPointcut()", returning = "project")
    public void clickFinishPending(JoinPoint joinPoint, HqProjects project) {

    }

    /**
     * 验收相关方法执行后，统一处理返回的 HqCheck 对象
     */
    @AfterReturning(pointcut = "hqCheckServiceMethods()", returning = "check")
    public void handleHqCheckServiceMethods(JoinPoint joinPoint, HqCheck check) {

    }

    /**
     * 工程评价
     */
    @AfterReturning(pointcut = "engineeringEvaluationPointcut()", returning = "evaluation")
    public void engineeringEvaluationPending(JoinPoint joinPoint, HqEvaluation evaluation) {

    }


    @AfterReturning(pointcut = "settlementReviewPointcut()", returning = "settlementReview")
    public void settlementReviewPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {


    }

    @AfterReturning(pointcut = "auditSettlementPointcut()", returning = "settlementReview")
    public void auditSettlementPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {


    }

    @AfterReturning(pointcut = "editStatusPointcut()", returning = "settlementReview")
    public void editStatusPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {


    }


    //-------------------------------------------------------------------------
    // 公共方法
    //-------------------------------------------------------------------------

    /**
     * 根据流程数值 (procName) 获取待办内容
     */
    private String getProcessContent(Long type, Long procName) {
        switch (procName.intValue()) {
            case 1:
                return "修改项目";
            case 2:
                if (type == 1) {
                    return "校内会签";
                } else {
                    return "部门审批";
                }
            case 3:
                return "上传预算";
            case 4:
                return "审核预算";
            default:
                return "事前审批";
        }
    }


    /**
     * 根据项目编号获取项目对象
     */
    private HqProjects getProjectByNumber(String pjtNumber) {
        List<HqProjects> projects = projectsService.selectHqProjectsList(
                new HqProjects() {{
                    setPjtNumber(pjtNumber);
                }}
        );
        return (projects.isEmpty()) ? null : projects.get(0);
    }

    /**
     * 添加并更新项目调度信息
     */
    private void buildProjectScheduleInfo(HqProjects project, boolean submitActive, boolean checkActive) {
        ProjectScheduleInfo info = new ProjectScheduleInfo(
                project.getPjtNumber(),
                LocalDateTime.now(),
                submitActive,
                checkActive
        );
        projectScheduleManager.addOrUpdateProjectInfo(info);
    }

    /**
     * 创建并保存新的待办
     */

    private void createTodo(Long projId, Long userId, String processName, String content) {
        HqTodo hqTodo = new HqTodo();
        hqTodo.setProjId(projId);
        hqTodo.setUserId(userId);
        hqTodo.setProcessName(processName);
        hqTodo.setContent(content);
        hqTodoService.save(hqTodo);
        updateCount(userId);
    }

    private void updateCount(Long userId) {
        MsgUtil.sendPrivateTodoCount(userId.toString());
    }

    private void pushToDoReminders(Long userId, String title, String content) {
        WeChatUtil.sendTodoMessage(userId.toString(), title, content);
        MsgUtil.sendPrivateMessage(userId.toString(), QUEUE_TODO, TODO_REMINDER, "您有新的待办事项，请及时处理");
    }


    public void completeTodo(Long userId, String processName) {
        hqTodoService.lambdaUpdate()
                .set(HqTodo::getStatus, 1L)
                .eq(HqTodo::getProcessName, processName)
                .eq(HqTodo::getUserId, userId)
                .update();
        updateCount(userId);
    }


    /**
     * 提交工作记录
     */
    public void submitWorkRecords(String pjtNumber) {

    }

    /**
     * 提醒验收
     */
    public void acceptanceReminder(String pjtNumber) {

    }
}
