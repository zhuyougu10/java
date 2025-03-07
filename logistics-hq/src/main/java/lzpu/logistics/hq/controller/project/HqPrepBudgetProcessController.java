package lzpu.logistics.hq.controller.project;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.common.core.page.TableDataInfo;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
import lzpu.logistics.hq.domain.vo.ProjectSignVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;

import java.util.List;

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
    public R<HqPrepBudgetProcess> selectAllByPjtNumber(@PathVariable String pjtNumber) {
        return R.ok(hqPrepBudgetProcessService.selectAllByPjtNumber(pjtNumber));
    }

    @ApiOperation(value = "根据项目编号查询项目审批流程")
    @GetMapping("/flow/{pjtNumber}")
    public R<List<HqPrepBudgetProcess>> selectProjectFlowWithUsers(@PathVariable String pjtNumber) {
        return R.ok(hqPrepBudgetProcessService.selectProjectFlowWithUsers(pjtNumber));
    }

    @ApiOperation(value = "审批流程")
    @PutMapping("/approval")
    public R approval(@RequestBody ApprovalDTO approvalDTO) {
        approvalDTO.setUserId(getUserId());
        return R.toAjax(hqPrepBudgetProcessService.approval(approvalDTO));
    }


    @PutMapping("/updateUserId")
    @ApiOperation(value = "部门审批修改审批人")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R updateApprovalUserId(@RequestParam("procId") Long procId, @RequestParam("userId") Long approvalUserId) {
        return R.toAjax(hqPrepBudgetProcessService.updateApprovalUserId(procId, approvalUserId));
    }

    @ApiOperation(value = "项目会签列表")
    @GetMapping("/getProjectSignList")
    public TableDataInfo<HqProjects> getProjectSignList(int isSign) {
        return getDataTable(hqPrepBudgetProcessService.getProjectSignList(isSign));
    }

}
