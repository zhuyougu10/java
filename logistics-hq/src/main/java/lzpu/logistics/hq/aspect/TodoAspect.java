package lzpu.logistics.hq.aspect;

import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static lzpu.logistics.hq.utils.Constants.QUEUE_TODO;
import static lzpu.logistics.hq.utils.Constants.TODO_REMINDER;

/**
 * TodoAspect 负责处理与待办事项（Todo）相关的AOP逻辑。在项目审批、合同会签、验收等流程中，
 * 自动创建或更新 HqTodo 的状态与项目进度。
 */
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

    //-------------------------------------------------------------------------
    // 缓存 Key 前缀
    //-------------------------------------------------------------------------

    private static final String PREPARE_BUDGET_KEY = "project:todo:prepareBudget:"; // 预算准备阶段的键前缀

    private static final String PREAPPROVAL_KEY = "project:todo:preApproval:"; // 预审批阶段的键前缀

    private static final String CONTRACT_SIGN_KEY = "project:todo:contractSign:"; // 合同签订阶段的键前缀

    private static final String START_UP_KEY = "project:todo:countersign:start:"; // 项目启动阶段的键前缀

    private static final String WORK_RECORD_PRINCIPAL_KEY = "project:todo:principal:workRecord:"; // 项目经理工作记录的键前缀

    private static final String WORK_RECORD_SUPERVISOR_KEY = "project:todo:supervisor:workRecord:"; // 监理工作记录的键前缀

    private static final String WORK_RECORD_CON_MANAGER_KEY = "project:todo:conManager:workRecord:"; // 施工管理工作记录的键前缀

    public static final String ACCEPTANCE_KEY = "project:todo:acceptance:"; // 项目验收阶段的键前缀

    private static final String PROJECT_MANAGER_AUDIT_KEY = "project:todo:projectManagerAudit:"; // 项目经理审核的键前缀

    private static final String SUPERVISOR_AUDIT_KEY = "project:todo:supervisorAudit:"; // 监理审核的键前缀

    private static final String ENGINEERING_EVALUATION_KEY = "project:todo:engineeringEvaluation:"; // 工程评估的键前缀

    private static final String SETTLEMENT_REVIEW_KEY = "project:todo:settlementReview:"; // 结算审核的键前缀

    private static final String PAYMENT_KEY = "project:todo:payment:"; // 付款的键前缀

    private static final String SUBMIT_PAPER_MATERIAL_KEY = "project:todo:submitPaperMaterial:"; // 提交纸质材料的键前缀

    private static final String SETTLEMENT_AUDIT_KEY = "project:todo:settlementAudit:"; // 结算审计的键前缀

    private static final String SUBMIT_INTERNAL_AUDIT_KEY = "project:todo:submitInternalAudit:"; // 提交内部审计的键前缀

    //-------------------------------------------------------------------------
    // Pointcuts 定义
    //-------------------------------------------------------------------------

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
        if (project == null) return;

        List<HqPrepBudgetProcess> processes =
                hqPrepBudgetProcessService.selectProjectFlowWithUsers(project.getPjtNumber());
        if (processes == null || processes.isEmpty()) return;

        String processContent = getProcessContent(nextProcess.getProcName());
        String key = "事前审批".equals(processContent)
                ? PREAPPROVAL_KEY + project.getPjtNumber()
                : PREPARE_BUDGET_KEY + project.getPjtNumber();

        // 获取当前流程参数并完成上一步的待办
        ApprovalDTO nowProcess = (ApprovalDTO) joinPoint.getArgs()[0];
        if (nowProcess != null) {
            completeTodo(key);

        }
        // 创建新的待办
        createTodo(
                project.getId(),
                nextProcess.getApprovalUserId(),
                processContent,
                key
        );
        if (nowProcess != null && !Objects.equals(nowProcess.getUserId(), nextProcess.getApprovalUserId())) {
            String projectName = project.getName();
            String title = "待办提醒";
            String content;
            switch (nextProcess.getProcName().intValue()) {
                case 1:
                    content = String.format("项目【%s】需要您修改项目信息", projectName);
                    break;
                case 2:
                    content = String.format("项目【%s】需要您进行部门审批", projectName);
                    break;
                case 3:
                    content = String.format("项目【%s】需要您上传预算材料", projectName);
                    break;
                case 4:
                    content = String.format("项目【%s】需要您审核预算方案", projectName);
                    break;
                default:
                    content = String.format("项目【%s】需要您进行事前审批", projectName);
                    break;
            }
            pushToDoReminders(nextProcess.getApprovalUserId(), title, content);
        }

    }

    /**
     * 事前审批完成后，处理待办事项及流程
     */
    @AfterReturning(pointcut = "preApprovalPointcut()", returning = "info")
    public void preApprovalPending(JoinPoint joinPoint, HqPreApprovalInfo info) {
        HqProjects project = getProjectByNumber(info.getPjtNumber());
        if (project == null) return;

        boolean termination = project.getStatus() == -1;
        // 事前审批完成或项目被终止
        if (info.getStatus().equals("已完成事前审批") || termination) {
            completeTodo(PREAPPROVAL_KEY + project.getPjtNumber());
            if (termination) return;
            // 创建合同会签待办
            createTodo(
                    project.getId(),
                    project.getPrincipalId(),
                    "合同会签",
                    CONTRACT_SIGN_KEY + project.getPjtNumber()
            );
        }
    }

    /**
     * 合同会签后，处理开工或提交工作记录的待办
     */
    @AfterReturning(pointcut = "contractSigningPoint()", returning = "countersign")
    public void contractSigningPending(JoinPoint joinPoint, HqCountersign countersign) {
        HqProjects project = getProjectByNumber(countersign.getPjtNumber());
        if (project == null) return;
        completeTodo(CONTRACT_SIGN_KEY + project.getPjtNumber());

        if (getCacheObject("project:countersign:conManager:" + project.getPjtNumber()) != null) {
            completeTodo(START_UP_KEY + project.getPjtNumber());
            submitWorkRecords(project.getPjtNumber());
        } else if (getCacheObject("project:countersign:principal:" + project.getPjtNumber()) != null) {
            createTodo(
                    project.getId(),
                    project.getConManagerId(),
                    "开工",
                    START_UP_KEY + project.getPjtNumber()
            );
            pushToDoReminders(project.getConManagerId(), "待办提醒", "项目【" + project.getName() + "】需要您进行开工操作");

        }
    }

    /**
     * 施工审批提交后，如果内容非常规检查则创建“提交整改”待办
     */
    @AfterReturning(pointcut = "submitRectificationPointcut()", returning = "shigoongAppr")
    public void submitRectificationPending(JoinPoint joinPoint, HqShigoongAppr shigoongAppr) {
        HqProjects project = getProjectByNumber(shigoongAppr.getPjtNumber());
        if (project == null) return;

        // 根据操作者类型完成相应的工作记录待办
        if (shigoongAppr.getOperatorOrg() == 0) {
            completeTodo(WORK_RECORD_PRINCIPAL_KEY + project.getPjtNumber());
        } else if (shigoongAppr.getOperatorOrg() == 1) {
            completeTodo(WORK_RECORD_SUPERVISOR_KEY + project.getPjtNumber());
        }

        // 若不是常规检查则需要“提交整改”待办
        if (!"常规检查".equals(shigoongAppr.getContent())) {
            createTodo(
                    project.getId(),
                    project.getConManagerId(),
                    "提交整改",
                    WORK_RECORD_CON_MANAGER_KEY + project.getPjtNumber()
            );
            pushToDoReminders(project.getConManagerId(), "待办提醒", "项目【" + project.getName() + "】需要您进行整改操作");
        }
    }

    /**
     * 点击完工后，提醒验收
     */
    @AfterReturning(pointcut = "clickFinishPointcut()", returning = "project")
    public void clickFinishPending(JoinPoint joinPoint, HqProjects project) {
        acceptanceReminder(project.getPjtNumber());
    }

    /**
     * 验收相关方法执行后，统一处理返回的 HqCheck 对象
     */
    @AfterReturning(pointcut = "hqCheckServiceMethods()", returning = "check")
    public void handleHqCheckServiceMethods(JoinPoint joinPoint, HqCheck check) {
        if (check == null) return;
        HqProjects project = getProjectByNumber(check.getPjtNumber());
        if (project == null) return;
        String methodName = joinPoint.getSignature().getName();
        switch (methodName) {
            case "insertHqCheck":
                handleInsertHqCheck(project, check);
                break;
            case "updateHqCheck":
                handleUpdateHqCheck(project, check);
                break;
            case "acceptanceNotice":
                createTodo(
                        project.getId(),
                        project.getSupervisorUserId(),
                        "竣工验收",
                        SUPERVISOR_AUDIT_KEY + project.getPjtNumber()
                );
                break;
            case "supervisorAuditing":
                handleSupervisorAuditing(project, check);
                break;
            default:
                // 不做处理
                break;
        }
    }

    /**
     * 工程评价
     */
    @AfterReturning(pointcut = "engineeringEvaluationPointcut()", returning = "evaluation")
    public void engineeringEvaluationPending(JoinPoint joinPoint, HqEvaluation evaluation) {
        HqProjects project = getProjectByNumber(evaluation.getPjtNumber());
        if (project == null) return;
        completeTodo(ENGINEERING_EVALUATION_KEY + project.getPjtNumber());
    }


    @AfterReturning(pointcut = "settlementReviewPointcut()", returning = "settlementReview")
    public void settlementReviewPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {
        HqProjects project = getProjectByNumber(settlementReview.getPjtNumber());
        if (project == null) return;
        completeTodo(SETTLEMENT_REVIEW_KEY + project.getPjtNumber());
        createTodo(
                project.getId(),
                project.getConManagerId(),
                "结算审核",
                SETTLEMENT_AUDIT_KEY + project.getPjtNumber()
        );

    }

    @AfterReturning(pointcut = "auditSettlementPointcut()", returning = "settlementReview")
    public void auditSettlementPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {
        HqProjects project = getProjectByNumber(settlementReview.getPjtNumber());
        if (project == null) return;
        completeTodo(SETTLEMENT_AUDIT_KEY + project.getPjtNumber());
        if (settlementReview.getSubmissionStatus() == 1) {
            createTodo(
                    project.getId(),
                    project.getConManagerId(),
                    "申请结算",
                    SETTLEMENT_REVIEW_KEY + project.getPjtNumber()
            );
        } else if (settlementReview.getSubmissionStatus() == 2) {
            createTodo(
                    project.getId(),
                    project.getConManagerId(),
                    "提交纸质材料",
                    SUBMIT_PAPER_MATERIAL_KEY + project.getPjtNumber()
            );
        }

    }

    @AfterReturning(pointcut = "editStatusPointcut()", returning = "settlementReview")
    public void editStatusPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {
        HqProjects project = getProjectByNumber(settlementReview.getPjtNumber());
        if (project == null) return;
        String key = SUBMIT_INTERNAL_AUDIT_KEY + project.getPjtNumber();
        if (settlementReview.getSubmissionStatus() == 3) {
            completeTodo(SETTLEMENT_REVIEW_KEY + project.getPjtNumber());
            createTodo(
                    project.getId(),
                    project.getPrincipalId(),
                    "提交内审",
                    key
            );
        } else if (settlementReview.getSubmissionStatus() == 4) {
            completeTodo(key);
        }

    }
    //-------------------------------------------------------------------------
    // 封装的处理方法
    //-------------------------------------------------------------------------

    /**
     * 新创建的验收检查流程
     */
    private void handleInsertHqCheck(HqProjects project, HqCheck check) {
        // status=2：材料审核阶段
        if (check.getStatus() == 2) {
            buildProjectScheduleInfo(project, false, false);
            completeTodo(ACCEPTANCE_KEY + project.getPjtNumber());
            createTodo(
                    project.getId(),
                    project.getPrincipalId(),
                    "材料审核",
                    PROJECT_MANAGER_AUDIT_KEY + project.getPjtNumber()
            );
            pushToDoReminders(project.getPrincipalId(), "待办提醒", "项目【" + project.getName() + "】需要您进行材料审核");
        }
    }

    /**
     * 更新验收检查流程
     */
    private void handleUpdateHqCheck(HqProjects project, HqCheck check) {
        completeTodo(PROJECT_MANAGER_AUDIT_KEY + project.getPjtNumber());
        // status=1:重新申请验收
        if (check.getStatus() == 1) {
            acceptanceReminder(project.getPjtNumber());
        }
    }

    /**
     * 监理完成验收审查后，根据结果执行后续流程
     */
    private void handleSupervisorAuditing(HqProjects project, HqCheck check) {
        completeTodo(SUPERVISOR_AUDIT_KEY + project.getPjtNumber());
        if (check.getCheckStatus() == 3) {
            // 重新验收
            acceptanceReminder(project.getPjtNumber());
        } else {
            // 验收通过，工程结束
            projectScheduleManager.stopProject(project.getPjtNumber());
            createTodo(
                    project.getId(),
                    project.getPrincipalId(),
                    "工程评价",
                    ENGINEERING_EVALUATION_KEY + project.getPjtNumber()
            );
            createTodo(
                    project.getId(),
                    project.getConManagerId(),
                    "申请结算",
                    SETTLEMENT_REVIEW_KEY + project.getPjtNumber()
            );
            pushToDoReminders(project.getPrincipalId(), "待办提醒", "项目【" + project.getName() + "】需要您进行工程评价");
            pushToDoReminders(project.getConManagerId(), "待办提醒", "项目【" + project.getName() + "】需要您进行结算审核");
            if (project.getUnpaid().compareTo(BigDecimal.ZERO) > 0) {
                createTodo(
                        project.getId(),
                        project.getConManagerId(),
                        "请款",
                        PAYMENT_KEY + project.getPjtNumber()
                );
            }
        }
    }


    //-------------------------------------------------------------------------
    // 公共方法
    //-------------------------------------------------------------------------

    /**
     * 根据流程数值 (procName) 获取待办内容
     */
    private String getProcessContent(Long procName) {
        switch (procName.intValue()) {
            case 1:
                return "修改项目";
            case 2:
                return "部门审批";
            case 3:
                return "上传预算";
            case 4:
                return "审核预算";
            default:
                return "事前审批";
        }
    }

    /**
     * 获取缓存对象
     */
    private Long getCacheObject(String key) {
        return redisCache.getCacheObject(key);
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

    private void createTodo(Long projId, Long userId, String content, String key) {
        HqTodo hqTodo = new HqTodo();
        hqTodo.setProjId(projId);
        hqTodo.setUserId(userId);
        hqTodo.setContent(content);
        hqTodoService.save(hqTodo);

        HashMap<String, Long> hashMap = new HashMap<>();
        hashMap.put("todoId", hqTodo.getId());
        hashMap.put("userId", userId);
        redisCache.setCacheObject(key, hashMap);
        updateCount(userId);
    }

    private void updateCount(Long userId) {
        MsgUtil.sendPrivateTodoCount(userId.toString());
    }

    private void pushToDoReminders(Long userId, String title, String content) {
        WeChatUtil.sendTodoMessage(userId.toString(), title, content);
        MsgUtil.sendPrivateMessage(userId.toString(), QUEUE_TODO,TODO_REMINDER, "您有新的待办事项，请及时处理");
    }

    /**
     * 根据Redis存储的Todo ID将待办标记为完成，并删除缓存
     */
    private void completeTodo(String cacheKey) {
        Map<String, Long> map = redisCache.getCacheObject(cacheKey);
        if (map == null) return;
        Long todoId = map.get("todoId");
        Long userId = map.get("userId");
        markingCompleted(cacheKey, todoId);
        updateCount(userId);
    }

    /**
     * 标记 Todo 已完成并删除缓存
     */
    private void markingCompleted(String cacheKey, Long todoId) {
        hqTodoService.lambdaUpdate()
                .eq(HqTodo::getId, todoId)
                .set(HqTodo::getStatus, 1)
                .update();
        redisCache.deleteObject(cacheKey);
    }

    /**
     * 提交工作记录
     */
    public void submitWorkRecords(String pjtNumber) {
        HqProjects project = getProjectByNumber(pjtNumber);
        if (project == null) return;
        buildProjectScheduleInfo(project, true, false);

        int principalCount = hqTodoService.lambdaQuery()
                .eq(HqTodo::getProjId, project.getId())
                .eq(HqTodo::getContent, "填写工作记录")
                .eq(HqTodo::getStatus, 0)
                .eq(HqTodo::getUserId, project.getPrincipalId())
                .count().intValue();

        int supervisorCount = hqTodoService.lambdaQuery()
                .eq(HqTodo::getProjId, project.getId())
                .eq(HqTodo::getContent, "填写工作记录")
                .eq(HqTodo::getStatus, 0)
                .eq(HqTodo::getUserId, project.getSupervisorUserId())
                .count().intValue();

        if (principalCount == 0) {
            createTodo(project.getId(), project.getPrincipalId(), "填写工作记录",
                    WORK_RECORD_PRINCIPAL_KEY + project.getPjtNumber());
        }
        if (supervisorCount == 0) {
            createTodo(project.getId(), project.getSupervisorUserId(), "填写工作记录",
                    WORK_RECORD_SUPERVISOR_KEY + project.getPjtNumber());
        }
        pushToDoReminders(project.getPrincipalId(), "待办提醒", "项目【" + project.getName() + "】需要您填写工作记录");
        pushToDoReminders(project.getSupervisorUserId(), "待办提醒", "项目【" + project.getName() + "】需要您填写工作记录");
    }

    /**
     * 提醒验收
     */
    public void acceptanceReminder(String pjtNumber) {
        HqProjects project = getProjectByNumber(pjtNumber);
        if (project == null) return;
        buildProjectScheduleInfo(project, false, true);

        int count = hqTodoService.lambdaQuery()
                .eq(HqTodo::getProjId, project.getId())
                .eq(HqTodo::getContent, "申请验收")
                .eq(HqTodo::getStatus, 0)
                .eq(HqTodo::getUserId, project.getConManagerId())
                .count().intValue();

        if (count == 0) {
            createTodo(
                    project.getId(),
                    project.getConManagerId(),
                    "申请验收",
                    ACCEPTANCE_KEY + project.getPjtNumber()
            );
        }
        pushToDoReminders(project.getConManagerId(), "待办提醒", "项目【" + project.getName() + "】需要您进行验收操作");
    }
}
