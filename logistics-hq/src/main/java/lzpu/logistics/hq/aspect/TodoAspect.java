package lzpu.logistics.hq.aspect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.AddShigoongApprDTO;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
import lzpu.logistics.hq.domain.dto.DeptPostDTO;
import lzpu.logistics.hq.domain.vo.UserVO;
import lzpu.logistics.hq.mapper.HqProjectChangeMapper;
import lzpu.logistics.hq.schedule.ProjectScheduleManager;
import lzpu.logistics.hq.service.*;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.utils.WeChatUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static lzpu.logistics.hq.utils.Constants.*;

/**
 * TodoAspect 负责处理与待办事项（Todo）相关的AOP逻辑。在项目审批、合同会签、验收等流程中，
 * 自动创建或更新 HqTodo 的状态与项目进度。
 */
@Slf4j
@Aspect
@Component
public class TodoAspect {
    // 在Redis中存储执行状态的键定义
    private static final String WORK_RECORD_LAST_EXECUTED = "schedule:workRecord:lastExecuted";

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
    private IHqUserService hqUserService;
    @Autowired
    private HqProjectChangeMapper hqProjectChangeMapper;

    @Autowired
    private ProjectScheduleManager projectScheduleManager;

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

    // 1. 拆分四个独立的Pointcut定义
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.insertHqCheck(..))")
    public void insertHqCheckPoint() {
    }

    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.updateHqCheck(..))")
    public void updateHqCheckPoint() {
    }

    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.acceptanceNotice(..))")
    public void acceptanceNoticePoint() {
    }

    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.supervisorAuditing(..))")
    public void supervisorAuditingPoint() {
    }

    /**
     * 施工方完成整改
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.completeRectification(..))")
    public void completeRectificationPointcut() {
    }

    /**
     * 监理审核验收
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqCheckServiceImpl.supervisorAuditing(..))")
    public void supervisorAuditingPointcut() {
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

    /**
     * 内审提交审核
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqSettlementReviewServiceImpl.submitInternalAudit(..))")
    public void submitInternalAuditPointcut() {
    }

    /**
     * 施工单位发起项目变更申请
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqProjectChangeServiceImpl.insertHqProjectChange(..))")
    public void projectChangeRequestPointcut() {
    }

    /**
     * 管理员审核施工方的项目变更
     */
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqProjectChangeServiceImpl.auditProjectChange(..))")
    public void projectChangeAuditPointcut() {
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
                completeTodo(userId, project.getId(), "1" + process.getProcName());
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
     * 事前审批状态变更后置处理
     *
     * @param joinPoint 切面连接点对象，包含被代理方法的相关信息（根据AOP规范自动注入）
     * @param info      事前审批信息对象，包含审批状态(pjtNumber、status等关键字段)
     *                  <p>
     *                  功能说明：
     *                  1. 当事前审批状态变为"已完成"时：
     *                  - 创建合同会签待办任务
     *                  - 完成当前用户的待办事项
     *                  2. 当项目状态为-1（特殊终止状态）时：
     *                  - 直接完成当前用户的待办事项
     */
    @AfterReturning(pointcut = "preApprovalPointcut()", returning = "info")
    public void preApprovalPending(JoinPoint joinPoint, HqPreApprovalInfo info) {
        // 根据项目编号获取项目详细信息
        HqProjects project = getProjectByNumber(info.getPjtNumber());

        if (project != null) {
            // 处理审批完成的情况
            if (info.getStatus().equals("已完成事前审批")) {
                // 创建合同会签待办事项
                createTodo(project.getId(), project.getPrincipalId(), "31", "合同会签");
                // 完成当前用户待办事项（类型2）
                completeTodo(SecurityUtils.getUserId(), project.getId(), "2");
            }
            // 处理项目终止状态
            else if (project.getStatus() == -1) {
                completeTodo(SecurityUtils.getUserId(), project.getId(), "2");
            }
        }
    }


    /**
     * 合同签订完成后处理待办事项的切面方法
     */

    HqProjects workProject = null;

    @AfterReturning(pointcut = "contractSigningPoint()", returning = "countersign")
    public void contractSigningPending(JoinPoint joinPoint, HqCountersign countersign) {
        // 获取关联项目信息
        workProject = getProjectByNumber(countersign.getPjtNumber());

        if (workProject != null) {
            // 完成当前用户的待办事项
            completeTodo(SecurityUtils.getUserId(), workProject.getId(), "31");

            /* 会签完成后的处理流程 */
            if (isCountersignComplete(workProject.getPjtNumber())) {
                completeTodo(SecurityUtils.getUserId(), workProject.getId(), "32");
                workRecord();
                redisCache.setCacheObject(WORK_RECORD_LAST_EXECUTED, System.currentTimeMillis());
                return;
            }

            /* 负责人存在时的业务处理 */
            if (redisCache.getCacheObject("project:countersign:principal:" + workProject.getPjtNumber()) != null) {
                // 打包项目创建验收待办
                if (workProject.getIsPkgPjt() == 1) {
                    createTodo(workProject.getId(), workProject.getConManagerId(), "51", "申请验收");
                    pushToDoReminders(workProject.getConManagerId(), workProject.getName(), "申请验收");
                    return;
                }
                // 常规项目创建开工待办
                createTodo(workProject.getId(), workProject.getConManagerId(), "32", "开工");
                pushToDoReminders(workProject.getConManagerId(), workProject.getName(), "开工");
            }
        }
    }

    public void workRecord() {
        createTodo(workProject.getId(), workProject.getPrincipalId(), "41", "填写工作记录");
        createTodo(workProject.getId(), workProject.getSupervisorUserId(), "41", "填写工作记录");
        pushToDoReminders(workProject.getPrincipalId(), workProject.getName(), "填写工作记录");
        pushToDoReminders(workProject.getSupervisorUserId(), workProject.getName(), "填写工作记录");
    }


    private boolean isCountersignComplete(String projectNumber) {
        return redisCache.getCacheObject("project:countersign:principal:" + projectNumber) != null
                && redisCache.getCacheObject("project:countersign:conManager:" + projectNumber) != null;
    }


    /**
     * 处理整改提交后的待办事项创建和消息推送
     *
     * @param joinPoint    切入点对象，提供被代理方法执行上下文信息
     * @param shigoongAppr 目标方法返回的审批对象，包含审批相关数据
     *                     需包含项目编号(pjtNumber)和审批内容(content)字段
     */
    @AfterReturning(pointcut = "submitRectificationPointcut()", returning = "shigoongAppr")
    public void submitRectificationPending(JoinPoint joinPoint, HqShigoongAppr shigoongAppr) {
        AddShigoongApprDTO dto = (AddShigoongApprDTO) joinPoint.getArgs()[0];
        // 根据项目编号获取项目信息
        HqProjects project = getProjectByNumber(shigoongAppr.getPjtNumber());

        // 当项目存在时创建待办事项并推送提醒
        if (project != null) {
            completeTodo(SecurityUtils.getUserId(), project.getId(), "41");
            // 过滤常规检查类型的审批
            if (shigoongAppr.getContent().equals("常规检查") && !dto.getPush()) {
                return;
            }
            // 创建整改待办事项（任务类型42）
            createTodo(project.getId(), project.getConManagerId(), "42", "  整改：" + shigoongAppr.getContent());

            // 向负责人推送待办提醒
            pushToDoReminders(project.getConManagerId(), project.getName(), "整改：" + shigoongAppr.getContent());
            pushToDoReminders(!Objects.equals(SecurityUtils.getUserId(), project.getSupervisorUserId()) ? project.getSupervisorUserId() : project.getPrincipalId(), project.getName(), "施工方整改：" + shigoongAppr.getContent());
        }
    }


    /**
     * 点击完工后，提醒验收
     */
    @AfterReturning(pointcut = "clickFinishPointcut()", returning = "project")
    public void clickFinishPending(JoinPoint joinPoint, HqProjects project) {
        projectScheduleManager.stopWorkRecordSchedule();
        // 创建验收待办事项
        createTodo(project.getId(), project.getConManagerId(), "51", "申请验收");
    }


    @AfterReturning(pointcut = "insertHqCheckPoint()", returning = "check")
    public void handleInsertHqCheck(JoinPoint joinPoint, HqCheck check) {
        HqProjects project = getProjectByNumber(check.getPjtNumber());
        if (project != null) {
            completeTodo(SecurityUtils.getUserId(), project.getId(), "51");
            createTodo(project.getId(), project.getPrincipalId(), "52", "材料审核");
            pushToDoReminders(project.getPrincipalId(), project.getName(), "材料审核");
        }
    }

    @AfterReturning(pointcut = "updateHqCheckPoint()", returning = "check")
    public void handleUpdateHqCheck(JoinPoint joinPoint, HqCheck check) {
        HqProjects project = getProjectByNumber(check.getPjtNumber());
        if (project != null) {
            completeTodo(SecurityUtils.getUserId(), project.getId(), "52");
            if (check.getStatus() == 1) {
                createTodo(project.getId(), project.getConManagerId(), "51", "重新申请验收");
                pushToDoReminders(project.getConManagerId(), project.getName(), "重新申请验收");
                return;
            }
            createTodo(project.getId(), project.getPrincipalId(), "53", "发送验收通知");
        }
    }

    @AfterReturning(pointcut = "acceptanceNoticePoint()", returning = "check")
    public void handleAcceptanceNotice(JoinPoint joinPoint, HqCheck check) {
        if (check != null) {
            HqProjects project = getProjectByNumber(check.getPjtNumber());
            if (project != null) {
                completeTodo(SecurityUtils.getUserId(), project.getId(), "53");
                createTodo(project.getId(), project.getSupervisorUserId(), "54", "竣工验收");
                String title = project.getName();
                String checkAddress = check.getCheckAddress();
                Date checkTime = check.getCheckTime();

                Map<String, String> noticeData = new HashMap<>();
                noticeData.put("pjtId", project.getId().toString());
                noticeData.put("title", title);
                noticeData.put("location", checkAddress);
                noticeData.put("time", DateUtils.parseDateToStr("yyyy-MM-dd HH:mm", checkTime));

                redisCache.setCacheMapValue(
                        "project:acceptance:notice:" + project.getConManagerId(),
                        project.getId().toString(),
                        noticeData
                );

                MsgUtil.sendPrivateMessage(project.getConManagerId().toString(), "/queue/acceptance", "acceptance", noticeData);
                HqWechat hqWechat = WeChatUtil.getHqWechat(project.getConManagerId().toString());
                if(hqWechat == null) return;
                String openId = hqWechat.getOpenId();
                WeChatUtil.sendTemplateMessage(openId, TEMPLATE_ACCEPTANCE_ID, BASE_URL, noticeData);

                // 新增：通知所有内审人员
                List<UserVO> internalAuditors = hqUserService.getUsersByDeptOrPost(new DeptPostDTO() {{ setPostId(104L); }});
                internalAuditors.forEach(user -> {
                    if (user != null && user.getUserId() != null) {
                        pushToDoReminders(user.getUserId(), project.getName(), "项目：" + project.getName() + " 已发布验收通知，请关注。");
                        MsgUtil.sendPrivateMessage(user.getUserId().toString(), QUEUE_ACCEPTANCE, "验收通知", check);
                    }
                });
            }
        }
    }

    @AfterReturning(pointcut = "supervisorAuditingPoint()", returning = "check")
    public void handleSupervisorAuditing(JoinPoint joinPoint, HqCheck check) {
        if (check != null) {
            HqProjects project = getProjectByNumber(check.getPjtNumber());
            if (project != null) {
                // 检查审核结果
                if (check.getCheckStatus() == 2L) { // 2: 基本合格
                    // 完成监理的"竣工验收"待办
                    completeTodo(SecurityUtils.getUserId(), project.getId(), "5");
                    // 为施工方创建"整改"待办
                    createTodo(project.getConManagerId(), project.getId(), "5_RECTIFY", "验收整改");
                    pushToDoReminders(project.getConManagerId(), project.getName(), "有新的验收整改要求，请及时处理");
                } else if (check.getCheckStatus() == 1L) { // 1: 合格
                    // 完成监理的"竣工验收"待办
                    completeTodo(SecurityUtils.getUserId(), project.getId(), "5");
                    // 为施工方创建"提交结算资料"待办
                    createTodo(project.getConManagerId(), project.getId(), "7", "提交结算资料");
                    pushToDoReminders(project.getConManagerId(), project.getName(), "项目已验收合格，请提交结算资料");
                }
            }
        }
    }

    /**
     * 施工方完成整改后，创建新的待办
     */
    @AfterReturning(pointcut = "completeRectificationPointcut()")
    public void handleCompleteRectification(JoinPoint joinPoint) {
        String pjtNumber = (String) joinPoint.getArgs()[0];
        HqProjects project = getProjectByNumber(pjtNumber);
        if (project != null) {
            // 完成施工方的"整改"待办
            completeTodo(SecurityUtils.getUserId(), project.getId(), "5_RECTIFY");
            // 为施工方创建"提交结算资料"待办
            createTodo(project.getConManagerId(), project.getId(), "7", "提交结算资料");
            pushToDoReminders(project.getConManagerId(), project.getName(), "项目已验收合格，请提交结算资料");
        }
    }

    /**
     * 工程评价
     */
    @AfterReturning(pointcut = "engineeringEvaluationPointcut()", returning = "evaluation")
    public void engineeringEvaluationPending(JoinPoint joinPoint, HqEvaluation evaluation) {
        // 获取项目信息
        HqProjects project = getProjectByNumber(evaluation.getPjtNumber());
        if (project != null) {
            // 完成当前用户的工程评价待办任务
            completeTodo(SecurityUtils.getUserId(), project.getId(), "61");

            // 创建结算审核待办任务
            createTodo(project.getId(), project.getConManagerId(), "71", "提交结算");
            pushToDoReminders(project.getConManagerId(), project.getName(), "请提交工程结算");

            // 记录日志
            log.info("工程评价完成，项目：{}，创建结算待办任务", project.getName());
        }
    }


    /**
     * 提交结算后的处理
     */
    @AfterReturning(pointcut = "settlementReviewPointcut()", returning = "settlementReview")
    public void settlementReviewPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {
        // 获取项目信息
        HqProjects project = getProjectByNumber(settlementReview.getPjtNumber());
        if (project != null) {
            // 完成当前用户的提交结算待办任务
            completeTodo(SecurityUtils.getUserId(), project.getId(), "71");

            // 创建结算审核待办任务给项目负责人
            createTodo(project.getId(), project.getPrincipalId(), "72", "审核结算");
            pushToDoReminders(project.getPrincipalId(), project.getName(), "请审核工程结算");

            log.info("结算已提交，项目：{}，等待审核", project.getName());
        }
    }

    /**
     * 审核结算后的处理
     */
    @AfterReturning(pointcut = "auditSettlementPointcut()", returning = "settlementReview")
    public void auditSettlementPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {
        // 获取项目信息
        HqProjects project = getProjectByNumber(settlementReview.getPjtNumber());
        if (project != null) {
            // 完成当前用户的审核结算待办任务
            completeTodo(SecurityUtils.getUserId(), project.getId(), "72");

            // 根据审核结果创建不同的待办任务
            if (settlementReview.getUnqualifiedList() != null && !settlementReview.getUnqualifiedList().isEmpty() && !settlementReview.getUnqualifiedList().contains("0")) {
                // 审核不通过，需要重新提交结算
                createTodo(project.getId(), project.getConManagerId(), "71", "重新提交结算");
                pushToDoReminders(project.getConManagerId(), project.getName(), "结算审核未通过，请修改后重新提交");
            } else {
                // 审核通过，为施工方创建"提交内审"的待办
                createTodo(project.getId(), project.getConManagerId(), "73", "提交内审");
                pushToDoReminders(project.getConManagerId(), project.getName(), "结算材料审核通过，请提交内审");
            }

            log.info("结算已审核，项目：{}，状态：{}", project.getName(),
                    settlementReview.getUnqualifiedList() != null && !settlementReview.getUnqualifiedList().isEmpty() && !settlementReview.getUnqualifiedList().contains("0") ? "不通过" : "通过");
        }
    }

    /**
     * 修改送审状态后的处理
     */
    @AfterReturning(pointcut = "editStatusPointcut()", returning = "settlementReview")
    public void editStatusPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {
        HqProjects project = getProjectByNumber(settlementReview.getPjtNumber());
        if (project != null) {
            Long currentStatus = settlementReview.getSubmissionStatus();
            Long currentUserId = SecurityUtils.getUserId();

            if (currentStatus == 3L) { // 施工方点击"提交内审"
                // 1. 完成施工方的待办
                completeTodo(currentUserId, project.getId(), "73");
                // 2. 为所有内审人员创建待办
                List<UserVO> internalAuditors = hqUserService.getUsersByDeptOrPost(new DeptPostDTO() {{ setPostId(104L); }});
                internalAuditors.forEach(user -> {
                    createTodo(project.getId(), user.getUserId(), "74", "结算内审");
                    pushToDoReminders(user.getUserId(), project.getName(), "您有一个新的结算项目需要进行内部审核");
                });
            } else if (currentStatus == 5L) { // 学校方点击"已转交纸质材料"
                // 完成学校方的待办
                completeTodo(currentUserId, project.getId(), "75");
            }
        }
    }

    /**
     * 内审提交后的处理
     */
    @AfterReturning(pointcut = "submitInternalAuditPointcut()", returning = "settlementReview")
    public void submitInternalAuditPending(JoinPoint joinPoint, HqSettlementReview settlementReview) {
        HqProjects project = getProjectByNumber(settlementReview.getPjtNumber());
        if (project != null) {
            // 1. 完成当前内审员的待办
            completeTodo(SecurityUtils.getUserId(), project.getId(), "74");
            // 2. 为项目负责人（学校方）创建待办
            createTodo(project.getId(), project.getPrincipalId(), "75", "接收内审结果并转交材料");
            pushToDoReminders(project.getPrincipalId(), project.getName(), "内审已完成，请接收结果并转交纸质材料");
        }
    }

    /**
     * 获取送审状态的文本描述
     */
    private String getSubmissionStatusText(Long status) {
        if (status == null) return "未知";
        switch (status.intValue()) {
            case 1: return "待审核";
            case 2: return "审核通过";
            case 3: return "已提交内审";
            case 4: return "内审完成";
            case 5: return "已转交纸质材料";
            default: return "未知状态";
        }
    }

    /**
     * 项目变更申请后，为项目管理员创建待办
     *
     * @param joinPoint     切面连接点
     * @param projectChange 返回的项目变更对象
     */
    @AfterReturning(pointcut = "projectChangeRequestPointcut()", returning = "projectChange")
    public void projectChangeRequestPending(JoinPoint joinPoint, HqProjectChange projectChange) {
        if (projectChange != null) {
            HqProjects project = projectsService.selectHqProjectsById(projectChange.getProjectId());
            if (project != null && project.getPrincipalId() != null) {
                // 为项目管理员创建待办
                createTodo(project.getId(), project.getPrincipalId(), "PROJECT_CHANGE_AUDIT", "项目变更审核");
                // 推送提醒
                pushToDoReminders(project.getPrincipalId(), project.getName(), "您有一个新的项目变更申请需要审核");
            }
        }
    }

    /**
     * 项目变更审核后，完成管理员的待办
     * @param joinPoint 切面连接点
     */
    @AfterReturning(pointcut = "projectChangeAuditPointcut()")
    public void projectChangeAuditComplete(JoinPoint joinPoint) {
        Long changeId = (Long) joinPoint.getArgs()[0];
        if (changeId != null) {
            HqProjectChange projectChange = hqProjectChangeMapper.selectById(changeId);
            if (projectChange != null) {
                Long adminUserId = SecurityUtils.getUserId();
                completeTodo(adminUserId, projectChange.getProjectId(), "PROJECT_CHANGE_AUDIT");
            }
        }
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
    public HqProjects getProjectByNumber(String pjtNumber) {
        List<HqProjects> projects = projectsService.selectHqProjectsList(
                new HqProjects() {{
                    setPjtNumber(pjtNumber);
                }}
        );
        return (projects.isEmpty()) ? null : projects.get(0);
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
        if (userId == null) {
            return;
        }
        MsgUtil.sendPrivateTodoCount(userId.toString());
    }

    public void pushToDoReminders(Long userId, String title, String content) {
        if (userId == null) {
            return;
        }
        Long count = hqTodoService.lambdaQuery()
                .eq(HqTodo::getUserId, userId)
                .eq(HqTodo::getStatus, 0)
                .count();
        MsgUtil.sendPrivateMessage(userId.toString(), QUEUE_TODO + "/matter", TODO_REMINDER, String.format("您有%s条新的待办事项，请及时处理", count));
        WeChatUtil.sendTodoMessage(userId.toString(), title, content);
    }


    public void completeTodo(Long userId, Long prodId, String processName) {
        hqTodoService.lambdaUpdate()
                .set(HqTodo::getStatus, 1L)
                .eq(HqTodo::getProjId, prodId)
                .eq(HqTodo::getProcessName, processName)
                .eq(HqTodo::getUserId, userId)
                .update();
        updateCount(userId);
    }


}
