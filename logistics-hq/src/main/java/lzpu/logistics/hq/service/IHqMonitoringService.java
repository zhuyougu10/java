package lzpu.logistics.hq.service;

import lzpu.logistics.hq.domain.dto.AppealApprovalDto;
import lzpu.logistics.hq.domain.dto.MonitoringAppealDto;
import lzpu.logistics.hq.domain.dto.MonitoringSettingsDto;
import lzpu.logistics.hq.domain.vo.MonitoringListVo;
import lzpu.logistics.hq.domain.vo.MonitoringStatusVo;

import java.util.Date;
import java.util.List;

/**
 * 项目监控服务接口
 *
 * @author lgt
 * @date 2024-12-20
 */
public interface IHqMonitoringService {

    /**
     * 获取项目监控设置
     *
     * @param projectId 项目ID
     * @return 监控设置列表
     */
    List<MonitoringSettingsDto> getMonitoringSettings(Long projectId);

    /**
     * 保存项目监控设置
     *
     * @param projectId 项目ID
     * @param settingsList 监控设置列表
     * @return 操作结果
     */
    int saveMonitoringSettings(Long projectId, List<MonitoringSettingsDto> settingsList);

    /**
     * 获取监控列表
     *
     * @param currentUserId 当前用户ID
     * @param userRole 用户角色
     * @return 监控列表
     */
    List<MonitoringListVo> getMonitoringList(Long currentUserId, String userRole);

    /**
     * 提交申诉
     *
     * @param appealDto 申诉DTO
     * @param currentUserId 当前用户ID
     * @param currentUserName 当前用户姓名
     * @return 操作结果
     */
    int submitAppeal(MonitoringAppealDto appealDto, Long currentUserId, String currentUserName);

    /**
     * 同意申诉
     *
     * @param appealId 申诉ID
     * @param approvalDto 审批DTO
     * @param currentUserId 当前用户ID
     * @param currentUserName 当前用户姓名
     * @return 操作结果
     */
    int approveAppeal(Long appealId, AppealApprovalDto approvalDto, Long currentUserId, String currentUserName);

    /**
     * 驳回申诉
     *
     * @param appealId 申诉ID
     * @param approvalDto 审批DTO
     * @param currentUserId 当前用户ID
     * @param currentUserName 当前用户姓名
     * @return 操作结果
     */
    int rejectAppeal(Long appealId, AppealApprovalDto approvalDto, Long currentUserId, String currentUserName);

    /**
     * 修改计划完成时间
     *
     * @param monitoringId 监控项ID
     * @param plannedDate 新的计划完成时间
     * @return 操作结果
     */
    int updatePlannedDate(Long monitoringId, Date plannedDate);

    /**
     * 删除监控设置
     *
     * @param ids 监控项ID数组
     * @return 操作结果
     */
    int deleteMonitoringByIds(Long[] ids);

    /**
     * 获取项目的监控状态列表
     *
     * @param projectId 项目ID
     * @return 监控状态列表
     */
    List<MonitoringStatusVo> getProjectMonitoringStatus(Long projectId);

    /**
     * 更新监控状态(定时任务调用)
     *
     * @return 更新的记录数
     */
    int updateMonitoringStatus();

    /**
     * 检查并发送监控提醒(定时任务调用)
     *
     * @return 发送提醒的记录数
     */
    int checkAndSendMonitoringReminders();
}
