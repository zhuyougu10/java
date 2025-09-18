package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lzpu.logistics.common.exception.ServiceException;
import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.hq.domain.HqMonitoringAppeal;
import lzpu.logistics.hq.domain.HqProjectMonitoring;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.AppealApprovalDto;
import lzpu.logistics.hq.domain.dto.MonitoringAppealDto;
import lzpu.logistics.hq.domain.dto.MonitoringSettingsDto;
import lzpu.logistics.hq.domain.vo.MonitoringListVo;
import lzpu.logistics.hq.domain.vo.MonitoringStatusVo;
import lzpu.logistics.hq.mapper.HqMonitoringAppealMapper;
import lzpu.logistics.hq.mapper.HqProjectMonitoringMapper;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.service.IHqMonitoringService;
import lzpu.logistics.hq.websocket.MonitoringMessageSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 项目监控服务实现
 *
 * @author lgt
 * @date 2024-12-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HqMonitoringServiceImpl implements IHqMonitoringService {

    private final HqProjectMonitoringMapper monitoringMapper;
    private final HqMonitoringAppealMapper appealMapper;
    private final HqProjectsMapper projectsMapper;
    private final MonitoringMessageSender messageSender;

    /**
     * 监控节点配置映射
     */
    private static final Map<String, String> NODE_LABELS = Map.of(
            "budgetPreparation", "编制预算",
            "preApproval", "启动前审查",
            "contractSign", "合同会签",
            "construction", "施工环节",
            "acceptance", "验收环节"
    );

    private static final Map<String, Integer> NODE_STEP_VALUES = Map.of(
            "budgetPreparation", 1,
            "preApproval", 2,
            "contractSign", 3,
            "construction", 4,
            "acceptance", 5
    );

    @Override
    public List<MonitoringSettingsDto> getMonitoringSettings(Long projectId) {
        LambdaQueryWrapper<HqProjectMonitoring> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HqProjectMonitoring::getProjectId, projectId)
                .eq(HqProjectMonitoring::getIsEnabled, 1);
        
        List<HqProjectMonitoring> monitoringList = monitoringMapper.selectList(queryWrapper);
        
        return monitoringList.stream()
                .collect(Collectors.groupingBy(HqProjectMonitoring::getNodeType))
                .entrySet().stream()
                .map(entry -> {
                    MonitoringSettingsDto dto = new MonitoringSettingsDto();
                    dto.setNodeKey(entry.getKey());
                    
                    List<HqProjectMonitoring> nodeMonitorings = entry.getValue();
                    for (HqProjectMonitoring monitoring : nodeMonitorings) {
                        if (monitoring.getSubNodeType() == null) {
                            dto.setPlannedDate(monitoring.getPlannedDate());
                        } else {
                            switch (monitoring.getSubNodeType()) {
                                case "reviewPlannedDate":
                                    dto.setReviewPlannedDate(monitoring.getPlannedDate());
                                    break;
                                case "signPlannedDate":
                                    dto.setSignPlannedDate(monitoring.getPlannedDate());
                                    break;
                                case "applicationPlannedDate":
                                    dto.setApplicationPlannedDate(monitoring.getPlannedDate());
                                    break;
                                case "materialAuditPlannedDate":
                                    dto.setMaterialAuditPlannedDate(monitoring.getPlannedDate());
                                    break;
                            }
                        }
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveMonitoringSettings(Long projectId, List<MonitoringSettingsDto> settingsList) {
        // 删除原有的监控设置
        LambdaQueryWrapper<HqProjectMonitoring> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(HqProjectMonitoring::getProjectId, projectId);
        monitoringMapper.delete(deleteWrapper);
        
        int result = 0;
        for (MonitoringSettingsDto dto : settingsList) {
            List<HqProjectMonitoring> monitoringList = createMonitoringFromDto(projectId, dto);
            for (HqProjectMonitoring monitoring : monitoringList) {
                result += monitoringMapper.insert(monitoring);
            }
        }
        
        return result;
    }

    private List<HqProjectMonitoring> createMonitoringFromDto(Long projectId, MonitoringSettingsDto dto) {
        List<HqProjectMonitoring> list = new ArrayList<>();
        String nodeType = dto.getNodeKey();
        String nodeLabel = NODE_LABELS.get(nodeType);
        
        if ("contractSign".equals(nodeType)) {
            // 合同会签节点有两个时间点
            if (dto.getReviewPlannedDate() != null) {
                list.add(createMonitoring(projectId, nodeType, nodeLabel + "-合同审查", 
                        dto.getReviewPlannedDate(), "reviewPlannedDate"));
            }
            if (dto.getSignPlannedDate() != null) {
                list.add(createMonitoring(projectId, nodeType, nodeLabel + "-合同签订", 
                        dto.getSignPlannedDate(), "signPlannedDate"));
            }
        } else if ("acceptance".equals(nodeType)) {
            // 验收节点有两个时间点
            if (dto.getApplicationPlannedDate() != null) {
                list.add(createMonitoring(projectId, nodeType, nodeLabel + "-验收申请", 
                        dto.getApplicationPlannedDate(), "applicationPlannedDate"));
            }
            if (dto.getMaterialAuditPlannedDate() != null) {
                list.add(createMonitoring(projectId, nodeType, nodeLabel + "-材料审核", 
                        dto.getMaterialAuditPlannedDate(), "materialAuditPlannedDate"));
            }
        } else {
            // 单一时间点的节点
            if (dto.getPlannedDate() != null) {
                list.add(createMonitoring(projectId, nodeType, nodeLabel, dto.getPlannedDate(), null));
            }
        }
        
        return list;
    }

    private HqProjectMonitoring createMonitoring(Long projectId, String nodeType, String nodeLabel, 
            Date plannedDate, String subNodeType) {
        HqProjectMonitoring monitoring = new HqProjectMonitoring();
        monitoring.setProjectId(projectId);
        monitoring.setNodeType(nodeType);
        monitoring.setNodeLabel(nodeLabel);
        monitoring.setPlannedDate(plannedDate);
        monitoring.setSubNodeType(subNodeType);
        monitoring.setMonitoringStatus("notStarted");
        monitoring.setOvertimeCount(0);
        monitoring.setIsEnabled(1);
        monitoring.setCreateTime(DateUtils.getNowDate());
        return monitoring;
    }

    @Override
    public List<MonitoringListVo> getMonitoringList(Long currentUserId, String userRole) {
        List<HqProjectMonitoring> monitoringList;
        
        if ("school".equals(userRole)) {
            // 科长角色查看所有监控项目
            monitoringList = monitoringMapper.selectAllMonitoringWithProject();
        } else {
            // 干事角色仅查看负责的项目
            monitoringList = monitoringMapper.selectMonitoringByPrincipal(currentUserId);
        }
        
        return monitoringList.stream().map(this::convertToMonitoringListVo).collect(Collectors.toList());
    }

    private MonitoringListVo convertToMonitoringListVo(HqProjectMonitoring monitoring) {
        MonitoringListVo vo = new MonitoringListVo();
        vo.setId(monitoring.getId());
        vo.setProjectName(monitoring.getProject() != null ? monitoring.getProject().getName() : "");
        vo.setProjectNumber(monitoring.getProject() != null ? monitoring.getProject().getPjtNumber() : "");
        vo.setNodeLabel(monitoring.getNodeLabel());
        vo.setPlannedDate(monitoring.getPlannedDate());
        vo.setMonitoringStatus(monitoring.getMonitoringStatus());
        
        // 计算剩余天数
        int remainingDays = calculateRemainingDays(monitoring.getPlannedDate());
        vo.setRemainingDays(remainingDays);
        vo.setOverdueDays(remainingDays < 0 ? Math.abs(remainingDays) : null);
        
        // 设置完成状态
        vo.setIsCompleted(monitoring.getActualDate() != null);
        
        // 查询申诉信息
        setAppealInfo(vo, monitoring.getId());
        
        return vo;
    }

    private void setAppealInfo(MonitoringListVo vo, Long monitoringId) {
        LambdaQueryWrapper<HqMonitoringAppeal> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HqMonitoringAppeal::getMonitoringId, monitoringId)
                .orderByDesc(HqMonitoringAppeal::getCreateTime)
                .last("LIMIT 1");
        
        HqMonitoringAppeal appeal = appealMapper.selectOne(queryWrapper);
        if (appeal != null) {
            vo.setAppealId(String.valueOf(appeal.getId()));
            vo.setAppealReason(appeal.getReason());
            
            switch (appeal.getAppealStatus()) {
                case "pending":
                    vo.setAppealResult("待审批");
                    vo.setCanAppeal(true);
                    break;
                case "approved":
                    vo.setAppealResult("审批通过");
                    vo.setCanAppeal(true); // 可以多次申诉
                    break;
                case "rejected":
                    vo.setAppealResult("已驳回");
                    vo.setCanAppeal(true); // 可以多次申诉
                    break;
            }
        } else {
            vo.setAppealResult(null);
            vo.setCanAppeal(vo.getRemainingDays() < 0); // 超时才能申诉
        }
    }

    private int calculateRemainingDays(Date plannedDate) {
        if (plannedDate == null) return 0;
        
        LocalDate planned = plannedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate now = LocalDate.now();
        return (int) ChronoUnit.DAYS.between(now, planned);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitAppeal(MonitoringAppealDto appealDto, Long currentUserId, String currentUserName) {
        // 先获取监控项信息，确保存在
        HqProjectMonitoring monitoring = monitoringMapper.selectById(appealDto.getMonitoredNodeId());
        if (monitoring == null) {
            throw new ServiceException("监控项不存在，ID：" + appealDto.getMonitoredNodeId());
        }
        
        if (monitoring.getProjectId() == null) {
            throw new ServiceException("监控项缺少项目关联信息");
        }
        
        HqMonitoringAppeal appeal = new HqMonitoringAppeal();
        appeal.setMonitoringId(appealDto.getMonitoredNodeId());
        appeal.setProjectId(monitoring.getProjectId()); // 确保项目ID不为空
        appeal.setAppealerId(currentUserId);
        appeal.setAppealerName(currentUserName);
        appeal.setReason(appealDto.getReason());
        appeal.setOriginalPlannedDate(monitoring.getPlannedDate());
        appeal.setAppealStatus("pending");
        
        appeal.setCreateTime(DateUtils.getNowDate());
        
        int result = appealMapper.insert(appeal);
        
        if (result > 0) {
            // 推送WebSocket消息给科长
            String projectName = monitoring != null && monitoring.getProject() != null ? 
                monitoring.getProject().getName() : "";
            String nodeLabel = monitoring != null ? monitoring.getNodeLabel() : "";
            
            messageSender.sendAppealSubmittedNotification(appeal.getId(), projectName, nodeLabel, currentUserName);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int approveAppeal(Long appealId, AppealApprovalDto approvalDto, Long currentUserId, String currentUserName) {
        HqMonitoringAppeal appeal = appealMapper.selectById(appealId);
        if (appeal == null) {
            return 0;
        }
        
        // 更新申诉状态
        appeal.setAppealStatus("approved");
        appeal.setApproverId(currentUserId);
        appeal.setApproverName(currentUserName);
        appeal.setApprovalTime(DateUtils.getNowDate());
        appeal.setApprovalComment(approvalDto.getApprovalComment());
        appeal.setNewPlannedDate(approvalDto.getNewPlannedDate());
        
        int result = appealMapper.updateById(appeal);
        
        // 如果有新的计划时间且环节未完成，更新监控表
        if (approvalDto.getNewPlannedDate() != null) {
            HqProjectMonitoring monitoring = monitoringMapper.selectById(appeal.getMonitoringId());
            if (monitoring != null && monitoring.getActualDate() == null) {
                monitoring.setPlannedDate(approvalDto.getNewPlannedDate());
                monitoringMapper.updateById(monitoring);
            }
        }
        
        if (result > 0) {
            // 推送WebSocket消息
            messageSender.sendAppealResultNotification(appealId, 
                appeal.getMonitoring() != null && appeal.getMonitoring().getProject() != null ? 
                    appeal.getMonitoring().getProject().getName() : "", 
                appeal.getMonitoring() != null ? appeal.getMonitoring().getNodeLabel() : "",
                "approved", appeal.getAppealerId());
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int rejectAppeal(Long appealId, AppealApprovalDto approvalDto, Long currentUserId, String currentUserName) {
        HqMonitoringAppeal appeal = appealMapper.selectById(appealId);
        if (appeal == null) {
            return 0;
        }
        
        appeal.setAppealStatus("rejected");
        appeal.setApproverId(currentUserId);
        appeal.setApproverName(currentUserName);
        appeal.setApprovalTime(DateUtils.getNowDate());
        appeal.setApprovalComment(approvalDto.getApprovalComment());
        
        int result = appealMapper.updateById(appeal);
        
        if (result > 0) {
            // 推送WebSocket消息
            messageSender.sendAppealResultNotification(appealId,
                appeal.getMonitoring() != null && appeal.getMonitoring().getProject() != null ? 
                    appeal.getMonitoring().getProject().getName() : "", 
                appeal.getMonitoring() != null ? appeal.getMonitoring().getNodeLabel() : "",
                "rejected", appeal.getAppealerId());
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePlannedDate(Long monitoringId, Date plannedDate) {
        LambdaUpdateWrapper<HqProjectMonitoring> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(HqProjectMonitoring::getId, monitoringId)
                .set(HqProjectMonitoring::getPlannedDate, plannedDate)
                .set(HqProjectMonitoring::getUpdateTime, DateUtils.getNowDate());
        
        int result = monitoringMapper.update(null, updateWrapper);
        
        if (result > 0) {
            // 推送WebSocket消息
            messageSender.broadcastToChiefs("PLANNED_DATE_UPDATED");
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMonitoringByIds(Long[] ids) {
        return monitoringMapper.deleteBatchIds(Arrays.asList(ids));
    }

    @Override
    public List<MonitoringStatusVo> getProjectMonitoringStatus(Long projectId) {
        LambdaQueryWrapper<HqProjectMonitoring> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HqProjectMonitoring::getProjectId, projectId)
                .eq(HqProjectMonitoring::getIsEnabled, 1);
        
        List<HqProjectMonitoring> monitoringList = monitoringMapper.selectList(queryWrapper);
        
        Map<String, List<HqProjectMonitoring>> nodeGroups = monitoringList.stream()
                .collect(Collectors.groupingBy(HqProjectMonitoring::getNodeType));
        
        return nodeGroups.entrySet().stream()
                .map(entry -> {
                    String nodeType = entry.getKey();
                    List<HqProjectMonitoring> nodeMonitorings = entry.getValue();
                    
                    // 计算节点的整体状态
                    String overallStatus = calculateNodeOverallStatus(nodeMonitorings);
                    int maxOvertimeCount = nodeMonitorings.stream()
                            .mapToInt(HqProjectMonitoring::getOvertimeCount)
                            .max().orElse(0);
                    
                    return MonitoringStatusVo.builder()
                            .stepValue(NODE_STEP_VALUES.get(nodeType))
                            .status(overallStatus)
                            .overtimeCount(maxOvertimeCount)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private String calculateNodeOverallStatus(List<HqProjectMonitoring> nodeMonitorings) {
        // 如果所有子节点都已完成，取最严重的状态
        boolean allCompleted = nodeMonitorings.stream()
                .allMatch(m -> m.getActualDate() != null);
        
        if (allCompleted) {
            boolean hasTimeout = nodeMonitorings.stream()
                    .anyMatch(m -> "timeoutComplete".equals(m.getMonitoringStatus()));
            return hasTimeout ? "timeoutComplete" : "onTimeComplete";
        } else {
            // 有未完成的子节点，检查是否超时
            boolean hasOverdue = nodeMonitorings.stream()
                    .anyMatch(m -> "overdue".equals(m.getMonitoringStatus()));
            return hasOverdue ? "overdue" : "inProgress";
        }
    }

    @Override
    public int updateMonitoringStatus() {
        // 定时任务更新监控状态的逻辑
        List<HqProjectMonitoring> allMonitoring = monitoringMapper.selectList(null);
        
        int updateCount = 0;
        for (HqProjectMonitoring monitoring : allMonitoring) {
            String newStatus = calculateMonitoringStatus(monitoring);
            if (!newStatus.equals(monitoring.getMonitoringStatus())) {
                monitoring.setMonitoringStatus(newStatus);
                monitoringMapper.updateById(monitoring);
                updateCount++;
            }
        }
        
        return updateCount;
    }

    private String calculateMonitoringStatus(HqProjectMonitoring monitoring) {
        Date plannedDate = monitoring.getPlannedDate();
        Date actualDate = monitoring.getActualDate();
        Date now = new Date();
        
        if (actualDate != null) {
            // 已完成
            return actualDate.after(plannedDate) ? "timeoutComplete" : "onTimeComplete";
        } else {
            // 未完成
            return now.after(plannedDate) ? "overdue" : "inProgress";
        }
    }

    @Override
    public int checkAndSendMonitoringReminders() {
        // 查找剩余时间小于3天的监控项
        List<HqProjectMonitoring> urgentMonitoring = monitoringMapper.selectUrgentMonitoring();
        
        int reminderCount = 0;
        for (HqProjectMonitoring monitoring : urgentMonitoring) {
            // 发送提醒消息
            messageSender.sendUrgentReminder(monitoring);
            reminderCount++;
        }
        
        return reminderCount;
    }
}
