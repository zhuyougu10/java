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


    @Log(title = "编制预算审批过程", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "审批")
    @PutMapping("/approval")
    public AjaxResult approval(@RequestBody ApprovalDTO approvalDTO) {
        return toAjax(hqPrepBudgetProcessService.approval(approvalDTO));
    }


}
