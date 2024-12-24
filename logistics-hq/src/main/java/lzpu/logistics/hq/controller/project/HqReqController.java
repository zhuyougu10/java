package lzpu.logistics.hq.controller.project;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.github.pagehelper.Page;
import lzpu.logistics.hq.domain.HqApproval;
import lzpu.logistics.hq.domain.HqFinPay;
import lzpu.logistics.hq.domain.HqPayProc;
import lzpu.logistics.hq.domain.dto.ApplyForDTO;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqReq;
import lzpu.logistics.hq.service.IHqReqService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 请款Controller
 *
 * @author lgt
 * @date 2024-12-19
 */
@Api(tags = "请款管理")
@RestController
@RequestMapping("/hq/req")
public class HqReqController extends BaseController {
    @Autowired
    private IHqReqService hqReqService;

    @ApiOperation("施工方提交请款申请")
    @PostMapping("/submit")
    @PreAuthorize("@ss.hasRole('construction')")
    public R submit(@RequestBody ApplyForDTO dto) {
        return R.toAjax(hqReqService.submit(dto));
    }

    @ApiOperation("支付管理员审批")
    @PostMapping("/approve")
    @PreAuthorize("@ss.hasRole('pay')")
    public R approve(@RequestBody HqApproval hqApproval) {
        return R.toAjax(hqReqService.approve(hqApproval));
    }

    @ApiOperation("支付管理员上传支付流程审批单")
    @PostMapping("/upload")
    @PreAuthorize("@ss.hasRole('pay')")
    public R upload(@RequestBody HqPayProc hqPayProc) {
        return R.toAjax(hqReqService.upload(hqPayProc));
    }

    @ApiOperation("支付管理员完成纸质材料接收")
    @PostMapping("/finish")
    @PreAuthorize("@ss.hasRole('pay')")
    public R finish(Long reqId) {
        return R.toAjax(hqReqService.finish(reqId));
    }

    @ApiOperation("提交财务支付")
    @PostMapping("/pay")
    @PreAuthorize("@ss.hasRole('pay')")
    public R pay(@RequestBody HqFinPay hqFinPay) {
        return R.toAjax(hqReqService.pay(hqFinPay));
    }

    @ApiOperation("根据项目编号和项目流程获取请款申请列表")
    @GetMapping("/list")
    public TableDataInfo<HqReq> list(@Param("pjtNumber") String pjtNumber, @Param("process") Long process) {
        startPage();
        startOrderBy();
        return getDataTable(hqReqService.
                lambdaQuery()
                .eq(HqReq::getPjtNumber, pjtNumber)
                .eq(process != null, HqReq::getProcess, process)
                .list());
    }


    @ApiOperation("根据项目编号获取最新的请款申请")
    @GetMapping("/latest")
    public R<HqReq> latest(String pjtNumber) {
        return R.ok(hqReqService
                .lambdaQuery()
                .eq(HqReq::getPjtNumber, pjtNumber)
                .orderByDesc(HqReq::getId)
                .last("limit 1")
                .one());
    }

    @ApiOperation("获取请款申请详细信息")
    @GetMapping(value = "/{id}")
    public R<HqReq> getInfo(@PathVariable("id") Long id) {
        return R.ok(hqReqService.getById(id));
    }

    @ApiOperation("根据请款id获取审批列表")
    @GetMapping("/approval/{reqId}")
    public R<List<HqApproval>> approval(@PathVariable("reqId") Long reqId) {
        return R.ok(hqReqService.approvalList(reqId));
    }

    @ApiOperation("根据请款id获取最后一个审批")
    @GetMapping("/approval/last/{reqId}")
    public R<HqApproval> approvalLast(@PathVariable("reqId") Long reqId) {
        return R.ok(hqReqService.approvalList(reqId).get(0));
    }


    @ApiOperation("根据审核id获取审核详情")
    @GetMapping("/approval/detail/{id}")
    public R<HqApproval> approvalDetail(@PathVariable("id") Long id) {
        return R.ok(hqReqService.approvalDetail(id));
    }

    @ApiOperation("根据请款id获取校内支付流程")
    @GetMapping("/payProc/{reqId}")
    public R<HqPayProc> payProc(@PathVariable("reqId") Long reqId) {
        return R.ok(hqReqService.payProc(reqId));
    }

    @ApiOperation(value = "根据请款id获取财务支付流程")
    @GetMapping("/finPay/{reqId}")
    public R<HqFinPay> finPay(@PathVariable("reqId") Long reqId) {
        return R.ok(hqReqService.finPay(reqId));
    }

    @ApiOperation("根据项目编号获取财务支付历史列表")
    @GetMapping("/finPay/list")
    public TableDataInfo<HqFinPay> finPayList(@RequestParam("pjtNumber") String pjtNumber) {
        return getDataTable(hqReqService.finPayList(pjtNumber));
    }


}
