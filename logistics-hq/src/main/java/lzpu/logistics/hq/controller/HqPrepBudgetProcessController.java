package lzpu.logistics.hq.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 编制预算审批过程Controller
 *
 * @author lgt
 * @date 2024-11-23
 */
@RestController
@RequestMapping("/hq/process")
@Api(tags = "编制预算审批过程管理")
public class HqPrepBudgetProcessController extends BaseController {
    @Autowired
    private IHqPrepBudgetProcessService hqPrepBudgetProcessService;

    @ApiOperation(value = "根据项目编号查询未处理流程")
    @GetMapping("/{pjtNumber}")
    public AjaxResult selectAllByPjtNumber(@PathVariable String pjtNumber) {
        return AjaxResult.success(hqPrepBudgetProcessService.selectAllByPjtNumber(pjtNumber));
    }

    @ApiOperation(value = "根据项目编号查询项目审批流程")
    @GetMapping("/flow/{pjtNumber}")
    public AjaxResult selectProjectFlowWithUsers(@PathVariable String pjtNumber) {
        return AjaxResult.success(hqPrepBudgetProcessService.selectProjectFlowWithUsers(pjtNumber));
    }

    @ApiOperation(value = "审批流程")
    @PutMapping("/approval")
    public AjaxResult approval(@RequestBody ApprovalDTO approvalDTO) {
        return toAjax(hqPrepBudgetProcessService.approval(approvalDTO));
    }


    @PutMapping("/updateUserId")
    @ApiOperation(value = "部门审批修改审批人")
    public AjaxResult updateApprovalUserId(@RequestParam("procId") Long procId, @RequestParam("userId") Long approvalUserId) {
        return toAjax(hqPrepBudgetProcessService.updateApprovalUserId(procId, approvalUserId));
    }
    

}
