package lzpu.logistics.hq.controller.project;

import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.dto.AcceptanceNoticeDTO;
import lzpu.logistics.hq.domain.dto.AddFileDTO;
import lzpu.logistics.hq.domain.dto.AuditingCheckDTO;
import lzpu.logistics.hq.domain.dto.SupervisorAuditingDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqCheck;
import lzpu.logistics.hq.service.IHqCheckService;

/**
 * 验收Controller
 *
 * @author lgt
 * @date 2024-12-09
 */
@Api(tags = "验收管理")
@RestController
@RequestMapping("/hq/check")
public class HqCheckController extends BaseController {
    @Autowired
    private IHqCheckService hqCheckService;


    /**
     * 获取验收详细信息
     */
    @ApiOperation(value = "获取验收详细信息", notes = "根据项目编号查询验收详细信息")
    @GetMapping(value = "/{pjtNumber}")
    public R<HqCheck> getInfo(@PathVariable("pjtNumber") String pjtNumber) {
        return R.ok(hqCheckService.selectHqCheckByPjtNumber(pjtNumber));
    }

    /**
     * 新增验收
     */
    @ApiOperation(value = "提交验收", notes = "施工方提交验收信息")
    @Log(title = "验收", businessType = BusinessType.INSERT)
    @PostMapping
    @PreAuthorize("@ss.hasAnyRoles('construction')")
    public R add(@RequestBody AddFileDTO dto) {
        return R.toAjax(hqCheckService.insertHqCheck(dto));
    }

    /**
     * 修改验收
     */
    @ApiOperation(value = "学校方审核", notes = "学校方审核项目验收信息")
    @Log(title = "验收", businessType = BusinessType.UPDATE)
    @PostMapping("/school")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R edit(@RequestBody AuditingCheckDTO dto) {
        return R.toAjax(hqCheckService.updateHqCheck(dto));
    }

    @ApiOperation(value = "验收通知", notes = "通知施工方验收")
    @PostMapping("/acceptanceNotice")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R acceptanceNotice(@RequestBody AcceptanceNoticeDTO dto) {
        return R.toAjax(hqCheckService.acceptanceNotice(dto));
    }

    @ApiOperation(value = "监理方审核", notes = "监理方审核项目验收信息")
    @PostMapping("/supervisor")
    @PreAuthorize("@ss.hasAnyRoles('supervision')")
    public R supervisor(@RequestBody SupervisorAuditingDTO dto) {
        return R.toAjax(hqCheckService.supervisorAuditing(dto));
    }

    @ApiOperation(value = "完成整改", notes = "施工单位完成整改")
    @PostMapping("/rectification/{pjtNumber}")
    @PreAuthorize("@ss.hasAnyRoles('construction')")
    public R completeRectification(@PathVariable("pjtNumber") String pjtNumber) {
        return R.toAjax(hqCheckService.completeRectification(pjtNumber));
    }

}
