package lzpu.logistics.hq.controller.project;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import lzpu.logistics.hq.domain.dto.AuditAndSettlementDTO;
import lzpu.logistics.hq.domain.dto.SubmitSettlementDTO;
import lzpu.logistics.hq.domain.dto.InternalAuditDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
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
import lzpu.logistics.hq.domain.HqSettlementReview;
import lzpu.logistics.hq.service.IHqSettlementReviewService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 结算送审Controller
 *
 * @author lgt
 * @date 2024-12-10
 */
@Api(tags = "结算送审管理")
@RestController
@RequestMapping("/hq/review")
public class HqSettlementReviewController extends BaseController {
    @Autowired
    private IHqSettlementReviewService hqSettlementReviewService;


    /**
     * 获取结算送审详细信息
     */
    @ApiOperation(value = "获取结算送审详细信息", notes = "根据项目编号查询结算送审详细信息")
    @GetMapping(value = "/{pjtNumber}")
    public R<HqSettlementReview> getInfo(@PathVariable("pjtNumber") String pjtNumber) {
        return R.ok(hqSettlementReviewService.selectHqSettlementReviewByPjtNumber(pjtNumber));
    }

    /**
     * 新增结算送审
     */
    @ApiOperation(value = "施工方提交结算申请", notes = "施工方提交结算申请")
    @Log(title = "结算送审", businessType = BusinessType.INSERT)
    @PostMapping
    public R add(@RequestBody SubmitSettlementDTO dto) {
        return R.toAjax(hqSettlementReviewService.insertHqSettlementReview(dto));
    }

    /**
     * 修改结算送审
     */
    @ApiOperation(value = "审核结算申请", notes = "学校方审核结算申请")
    @Log(title = "结算送审", businessType = BusinessType.UPDATE)
    @PutMapping
    public R edit(@RequestBody AuditAndSettlementDTO dto) {
        return R.toAjax(hqSettlementReviewService.updateHqSettlementReview(dto));
    }

    @ApiOperation(value = "修改送审状态", notes = "接受纸质材料和提交内审都调这个接口")
    @Log(title = "结算送审", businessType = BusinessType.UPDATE)
    @PutMapping("/status/{pjtNumber}")
    public R editStatus(@PathVariable("pjtNumber") String pjtNumber) {
        return R.toAjax(hqSettlementReviewService.editStatus(pjtNumber));
    }

    @ApiOperation(value = "内审提交审结结果", notes = "内审处提交审结结果，包括附件、审结金额和核减率")
    @Log(title = "结算送审", businessType = BusinessType.UPDATE)
    @PostMapping("/internal-audit")
    @PreAuthorize("@ss.hasAnyRoles('internal_audit')")
    public R submitInternalAudit(@RequestBody InternalAuditDTO dto) {
        return R.toAjax(hqSettlementReviewService.submitInternalAudit(dto));
    }

}
