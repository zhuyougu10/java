package lzpu.logistics.hq.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lzpu.logistics.common.core.domain.entity.SysUser;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.DeptPostDTO;
import lzpu.logistics.hq.domain.vo.UserVO;
import lzpu.logistics.hq.event.*;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.service.IHqTodoService;
import lzpu.logistics.hq.service.IHqUserService;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.utils.WeChatUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 待办事项事件监听器
 * 负责监听领域事件并处理相关的待办任务
 */
@Component
public class TodoEventListener {

    @Autowired
    private IHqTodoService hqTodoService;
    @Autowired
    private HqProjectsMapper hqProjectsMapper;
    @Autowired
    private IHqUserService hqUserService;


    /**
     * 处理预算流程审批完成事件
     *
     * @param event 事件对象
     */
    @EventListener
    public void handleBudgetProcessApproved(HqPrepBudgetProcessApprovedEvent event) {
        HqProjects project = event.getProject();
        HqPrepBudgetProcess currentProcess = event.getCurrentProcess();
        HqPrepBudgetProcess nextProcess = event.getNextProcess();
        // 1. 完成当前用户的待办
        Long currentUserId = SecurityUtils.getUserId();
        completeTodo(currentUserId, project.getId(), "1" + currentProcess.getProcName());

        // 如果是特定情况（项目类型1，流程2），需要额外处理
        if (currentProcess.getProcName() == 2 && project.getPjtType() == 1) {
            List<UserVO> users = hqUserService.getUsersByDeptOrPost(new DeptPostDTO() {{
                setDeptId(101L);
            }});
            List<Long> nowUserId = users.stream().map(UserVO::getUserId).collect(Collectors.toList());
            hqTodoService.remove(new LambdaQueryWrapper<HqTodo>()
                    .eq(HqTodo::getProcessName, "1" + currentProcess.getProcName())
                    .eq(HqTodo::getStatus, 0L)
                    .in(HqTodo::getUserId, nowUserId));
        }

        // 2. 如果有下一个流程节点，为下一个处理人创建待办
        if (nextProcess != null) {
            // 检查是否为部门审批阶段
            if (nextProcess.getProcName() == 2) {
                // 如果是一般项目(pjtType=1)，则通知群体
                if (project.getPjtType() == 1) {
                    String todoContent = "项目会签";
                    List<UserVO> users = hqUserService.getUsersByDeptOrPost(new DeptPostDTO() {{
                        setDeptId(101L);
                    }});
                    for (UserVO user : users) {
                        if (!Objects.equals(user.getUserId(), project.getPrincipalId())) {
                            createTodo(project.getId(), user.getUserId(), "1" + nextProcess.getProcName(), todoContent);
                            pushToDoReminders(user.getUserId(), project.getName(), todoContent);
                        }

                    }
                } else {
                    // 如果是紧急项目(pjtType=2)或其他类型，则只通知单个审批人
                    String todoContent = "部门审批";
                    createTodo(project.getId(), nextProcess.getApprovalUserId(), "1" + nextProcess.getProcName(), todoContent);
                    pushToDoReminders(nextProcess.getApprovalUserId(), project.getName(), todoContent);
                }
            } else {
                // 其他非部门审批的流程节点，只通知单个审批人
                String todoContent = "未知流程";
                if (nextProcess.getProcName() == 3) {
                    todoContent = "施工方上传预算";
                } else if (nextProcess.getProcName() == 4) {
                    todoContent = "部门审批";
                } else if (nextProcess.getProcName() == 5) {
                    todoContent = "事前审批";
                }
                createTodo(project.getId(), nextProcess.getApprovalUserId(), "1" + nextProcess.getProcName(), todoContent);
                pushToDoReminders(nextProcess.getApprovalUserId(), project.getName(), todoContent);
            }
        }
    }


    /**
     * 处理事前审批完成事件
     *
     * @param event
     */
    @EventListener
    public void handlePreApprovalCompleted(PreApprovalCompletedEvent event) {
        HqPreApprovalInfo preApprovalInfo = event.getPreApprovalInfo();
        HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>()
                .eq(HqProjects::getPjtNumber, preApprovalInfo.getPjtNumber()));

        if (project == null) return;

        // 事前审批流程较为简单，此处仅完成经办人自己的待办
        // 具体的下一步流程应由其他业务操作触发
        completeTodo(preApprovalInfo.getApprovalUserId(), project.getId(), "15");
    }


    /**
     * 处理合同会签流程事件
     *
     * @param event
     */
    @EventListener
    public void handleContractStarted(ContractStartedEvent event) {
        HqCountersign countersign = event.getCountersign();
        HqProjects project = event.getProject();

        if (project == null) return;

        boolean isPrincipalSigned = countersign.getPrincipalSignedAt() != null;
        boolean isConManagerSigned = countersign.getConManagerSignedAt() != null;

        Long principalId = project.getPrincipalId();
        Long conManagerId = project.getConManagerId();
        Long supervisorId = project.getSupervisorUserId();

        // 场景一: 校方负责人先确认，通知施工方
        if (isPrincipalSigned && !isConManagerSigned) {
            // 完成校方"合同会签"的待办 (processName "3")
            if (principalId != null) {
                completeTodo(principalId, project.getId(), "3");
            }
            // 为施工方创建"确认开工"的待办 (processName "31")
            if (conManagerId != null) {
                createTodo(project.getId(), conManagerId, "31", "确认开工");
                pushToDoReminders(conManagerId, project.getName(), "请确认开工");
            }
        }
        // 场景二: 双方都已确认，进入施工阶段
        else if (isPrincipalSigned) {
             // 完成施工方"确认开工"的待办 (processName "31")
            if (conManagerId != null) {
                completeTodo(conManagerId, project.getId(), "31");
            }

            // 为校方负责人和监理创建"填写工作记录"的待办 (processName "41")
            if (principalId != null) {
                createTodo(project.getId(), principalId, "41", "填写工作记录");
                pushToDoReminders(principalId, project.getName(), "项目已开工，请及时填写工作记录");
            }
            if (supervisorId != null) {
                createTodo(project.getId(), supervisorId, "41", "填写工作记录");
                pushToDoReminders(supervisorId, project.getName(), "项目已开工，请及时填写工作记录");
            }
        }
    }

    /**
     * 处理整改意见提交事件
     *
     * @param event
     */
    @EventListener
    public void handleRectificationSubmitted(RectificationSubmittedEvent event) {
        HqShigoongAppr appr = event.getShigoongAppr();
        HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>().eq(HqProjects::getPjtNumber, appr.getPjtNumber()));
        if (project == null) return;

        SysUser user = SecurityUtils.getLoginUser().getUser();
        String role = SecurityUtils.hasRole("school") ? "school" : "supervision";

        if ("school".equals(role)) {
            completeTodo(user.getUserId(), project.getId(), "41");
        } else { // supervision
            completeTodo(user.getUserId(), project.getId(), "41");
        }

        createTodo(project.getId(), project.getConManagerId(), "42" + appr.getId(), "整改：" + appr.getContent());
        pushToDoReminders(project.getConManagerId(), project.getName(), "整改：" + appr.getContent());
    }


    /**
     * 标记为完工后触发
     *
     * @param event
     */
    @EventListener
    public void handleProjectFinished(ProjectFinishedEvent event) {
        HqProjects project = event.getProject();
        completeTodo(SecurityUtils.getUserId(), project.getId(), "41"); // 施工方/监理
        createTodo(project.getId(), project.getPrincipalId(), "51", "申请验收");
        pushToDoReminders(project.getPrincipalId(), project.getName(), "申请验收");
    }

    /**
     * 提交验收后触发
     *
     * @param event
     */
    @EventListener
    public void handleCheckSubmitted(CheckSubmittedEvent event) {
        HqCheck check = event.getCheck();
        HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>().eq(HqProjects::getPjtNumber, check.getPjtNumber()));
        if (project == null) return;

        // 完成当前用户(施工方)"申请验收"的待办 (51)
        completeTodo(SecurityUtils.getUserId(), project.getId(), "51");
        // 为项目负责人创建"材料审核"的待办 (52)
        createTodo(project.getId(), project.getPrincipalId(), "52", "材料审核");
        pushToDoReminders(project.getPrincipalId(), project.getName(), "材料审核");
    }

    /**
     * 内审提交后触发
     *
     * @param event
     */
    @EventListener
    public void handleInternalAuditSubmitted(InternalAuditSubmittedEvent event) {
        HqSettlementReview settlementReview = event.getSettlementReview();
        HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>().eq(HqProjects::getPjtNumber, settlementReview.getPjtNumber()));
        if (project == null) return;

        // 完成当前用户（通常是基建处审核人员）的"提交内审"待办（73）
        completeTodo(SecurityUtils.getUserId(), project.getId(), "73");

        // 为所有内审岗（postId=104）创建"结算内审"待办（74）
        List<UserVO> internalAuditors = hqUserService.getUsersByDeptOrPost(new DeptPostDTO() {{
            setPostId(104L);
        }});
        internalAuditors.forEach(user -> {
            createTodo(project.getId(), user.getUserId(), "74", "结算内审");
            pushToDoReminders(user.getUserId(), project.getName(), "您有一个新的结算项目需要进行内部审核");
        });
    }


    /**
     * 结算状态变更后触发
     *
     * @param event
     */
    @EventListener
    public void handleSettlementSubmissionStatusChanged(SettlementSubmissionStatusChangedEvent event) {
        HqSettlementReview settlementReview = event.getSettlementReview();
        HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>().eq(HqProjects::getPjtNumber, settlementReview.getPjtNumber()));
        if (project == null) return;

        Long currentStatus = settlementReview.getSubmissionStatus();
        Long currentUserId = SecurityUtils.getUserId();

        if (currentStatus == 3L) { // 施工方点击"提交内审"
            completeTodo(currentUserId, project.getId(), "73");
            List<UserVO> internalAuditors = hqUserService.getUsersByDeptOrPost(new DeptPostDTO() {{
                setPostId(104L);
            }});
            internalAuditors.forEach(user -> {
                createTodo(project.getId(), user.getUserId(), "74", "结算内审");
                pushToDoReminders(user.getUserId(), project.getName(), "您有一个新的结算项目需要进行内部审核");
            });
        } else if (currentStatus == 5L) { // 学校方点击"已转交纸质材料"
            completeTodo(currentUserId, project.getId(), "75");
        }
    }


    // -------------------------------------------------------------------------
    // 私有辅助方法
    // -------------------------------------------------------------------------
    private void completeTodo(Long userId, Long projId, String processName) {
        if (userId == null || projId == null || processName == null) return;
        hqTodoService.lambdaUpdate()
                .set(HqTodo::getStatus, 1)
                .eq(HqTodo::getProjId, projId)
                .eq(HqTodo::getProcessName, processName)
                .eq(HqTodo::getUserId, userId)
                .update();
        updateTodoCount(userId);
    }

    private void createTodo(Long projId, Long userId, String processName, String content) {
        if (projId == null || userId == null) return;
        HqTodo hqTodo = new HqTodo();
        hqTodo.setProjId(projId);
        hqTodo.setUserId(userId);
        hqTodo.setProcessName(processName);
        hqTodo.setContent(content);
        hqTodoService.save(hqTodo);
        updateTodoCount(userId);
    }

    private void pushToDoReminders(Long userId, String title, String content) {
        if (userId == null) return;
        long count = hqTodoService.lambdaQuery().eq(HqTodo::getUserId, userId).eq(HqTodo::getStatus, 0).count();
        MsgUtil.sendPrivateMessage(userId.toString(), "/queue/todo/matter", "todo_reminder", String.format("您有%s条新的待办事项，请及时处理", count));
        WeChatUtil.sendTodoMessage(userId.toString(), title, content);
    }

    private void updateTodoCount(Long userId) {
        if (userId == null) return;
        MsgUtil.sendPrivateTodoCount(userId.toString());
    }
}
