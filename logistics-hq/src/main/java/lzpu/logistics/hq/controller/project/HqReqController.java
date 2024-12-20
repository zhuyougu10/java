package lzpu.logistics.hq.controller.project;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import lzpu.logistics.hq.domain.HqApproval;
import lzpu.logistics.hq.domain.HqFinPay;
import lzpu.logistics.hq.domain.HqPayProc;
import lzpu.logistics.hq.domain.dto.ApplyForDTO;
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

//    @ApiOperation("查看支付记录")
//    @GetMapping("/pay/{pjtNumber}")
//    public R pay(@PathVariable String pjtNumber) {
//        return R.ok(hqReqService.pay(pjtNumber));
//    }


}
