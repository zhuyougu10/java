package lzpu.logistics.hq.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqPreApprovalInfo;
import lzpu.logistics.hq.service.IHqPreApprovalInfoService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 事前审批信息Controller
 *
 * @author lgt
 * @date 2024-11-26
 */
@RestController
@RequestMapping("/hq/info")
@Api(tags = "事前审批信息管理")
public class HqPreApprovalInfoController extends BaseController {
    @Autowired
    private IHqPreApprovalInfoService hqPreApprovalInfoService;

    @ApiOperation(value = "根据项目编号查询事前审批信息")
    @GetMapping("/{pjtNumber}")
    public AjaxResult selectOneByPjtNumber(@PathVariable String pjtNumber) {
        return AjaxResult.success(hqPreApprovalInfoService.selectOneByPjtNumber(pjtNumber));
    }

    @ApiOperation(value = "事前审批")
    @PostMapping("/preApproval")
    public AjaxResult preApproval(HqPreApprovalInfo hqPreApprovalInfo) {
        return toAjax(hqPreApprovalInfoService.preApproval(hqPreApprovalInfo));
    }


}
