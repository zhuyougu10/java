package lzpu.logistics.hq.controller.weChat;

import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lzpu.logistics.common.annotation.Anonymous;
import org.apache.coyote.Request;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqWechat;
import lzpu.logistics.hq.service.IHqWechatService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 微信Controller
 *
 * @author lgt
 * @date 2025-02-11
 */
@Api(tags = "微信管理")
@RestController
@RequestMapping("/hq/wechat")
public class HqWechatController extends BaseController {
    @Autowired
    private IHqWechatService hqWechatService;

    @GetMapping("/callback")
    @Anonymous
    public String handleMessage(
            @RequestParam("signature") String signature,
            @RequestParam("timestamp") String timestamp,
            @RequestParam("nonce") String nonce,
            @RequestParam("echostr") String echostr) {
        return hqWechatService.handleMessage(signature, timestamp, nonce, echostr);
    }

    @PostMapping(path = "/callback", produces = MediaType.TEXT_XML_VALUE)
    @ResponseBody
    public String handleMessage(HttpServletRequest request) {
        return hqWechatService.handleMessage(request);
    }


    @GetMapping("/getQrCode")
    public R<Map<String, Object>> getQrCode() {
        return R.ok(hqWechatService.getQrCode());
    }


}
