package lzpu.logistics.hq.controller.project;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.common.core.page.TableDataInfo;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.domain.dto.AppealApprovalDto;
import lzpu.logistics.hq.domain.dto.MonitoringAppealDto;
import lzpu.logistics.hq.domain.dto.MonitoringSettingsDto;
import lzpu.logistics.hq.service.IHqMonitoringService;
import lzpu.logistics.common.core.domain.entity.SysRole;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 项目监控控制器
 *
 * @author lgt
 * @date 2024-12-20
 */
@Api(tags = "项目监控管理")
@RestController
@RequestMapping("/monitoring")
@RequiredArgsConstructor
public class HqMonitoringController extends BaseController {

    private final IHqMonitoringService monitoringService;

    /**
     * 获取监控设置
     */
    @ApiOperation("获取项目监控设置")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:query')")
    @GetMapping("/projects/{projectId}/monitoring-settings")
    public AjaxResult getMonitoringSettings(
            @ApiParam(value = "项目ID", required = true)
            @PathVariable("projectId") Long projectId) {
        return success(monitoringService.getMonitoringSettings(projectId));
    }

    /**
     * 保存监控设置
     */
    @ApiOperation("保存项目监控设置")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:add')")
    @Log(title = "监控设置", businessType = BusinessType.INSERT)
    @PostMapping("/projects/{projectId}/monitoring-settings")
    public AjaxResult saveMonitoringSettings(
            @ApiParam(value = "项目ID", required = true)
            @PathVariable("projectId") Long projectId,
            @RequestBody @Validated List<MonitoringSettingsDto> settingsList) {
        return toAjax(monitoringService.saveMonitoringSettings(projectId, settingsList));
    }

    /**
     * 获取监控列表
     */
    @ApiOperation("获取监控列表")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:list')")
    @GetMapping("/list")
    public TableDataInfo getMonitoringList() {
        startPage();
        Long currentUserId = SecurityUtils.getUserId();
        // 检查用户是否有school角色来判断是否为科长
        List<SysRole> roles = SecurityUtils.getLoginUser().getUser().getRoles();
        String userRole = roles.stream()
                .anyMatch(role -> "school".equals(role.getRoleKey())) ? "school" : "other";
        List<?> list = monitoringService.getMonitoringList(currentUserId, userRole);
        return getDataTable(list);
    }

    /**
     * 提交申诉
     */
    @ApiOperation("提交监控申诉")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:appeal')")
    @Log(title = "监控申诉", businessType = BusinessType.INSERT)
    @PostMapping("/appeal")
    public AjaxResult submitAppeal(@RequestBody @Validated MonitoringAppealDto appealDto) {
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = SecurityUtils.getLoginUser().getUser().getNickName();
        return toAjax(monitoringService.submitAppeal(appealDto, currentUserId, currentUserName));
    }

    /**
     * 同意申诉
     */
    @ApiOperation("同意申诉")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:approve')")
    @Log(title = "申诉审批", businessType = BusinessType.UPDATE)
    @PostMapping("/appeals/{appealId}/approve")
    public AjaxResult approveAppeal(
            @ApiParam(value = "申诉ID", required = true)
            @PathVariable("appealId") Long appealId,
            @RequestBody AppealApprovalDto approvalDto) {
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = SecurityUtils.getLoginUser().getUser().getNickName();
        return toAjax(monitoringService.approveAppeal(appealId, approvalDto, currentUserId, currentUserName));
    }

    /**
     * 驳回申诉
     */
    @ApiOperation("驳回申诉")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:approve')")
    @Log(title = "申诉审批", businessType = BusinessType.UPDATE)
    @PostMapping("/appeals/{appealId}/reject")
    public AjaxResult rejectAppeal(
            @ApiParam(value = "申诉ID", required = true)
            @PathVariable("appealId") Long appealId,
            @RequestBody AppealApprovalDto approvalDto) {
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = SecurityUtils.getLoginUser().getUser().getNickName();
        return toAjax(monitoringService.rejectAppeal(appealId, approvalDto, currentUserId, currentUserName));
    }

    /**
     * 修改计划完成时间
     */
    @ApiOperation("修改计划完成时间")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:edit')")
    @Log(title = "监控时间修改", businessType = BusinessType.UPDATE)
    @PutMapping("/{monitoringId}/update-date")
    public AjaxResult updatePlannedDate(
            @ApiParam(value = "监控项ID", required = true)
            @PathVariable("monitoringId") Long monitoringId,
            @RequestBody Map<String, Object> requestBody) {
        Date plannedDate = (Date) requestBody.get("plannedDate");
        return toAjax(monitoringService.updatePlannedDate(monitoringId, plannedDate));
    }

    /**
     * 删除监控设置
     */
    @ApiOperation("删除监控设置")
    @PreAuthorize("@ss.hasPermi('hq:monitoring:remove')")
    @Log(title = "监控设置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(monitoringService.deleteMonitoringByIds(ids));
    }
}
