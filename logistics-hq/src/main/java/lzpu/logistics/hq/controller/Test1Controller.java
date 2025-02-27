package lzpu.logistics.hq.controller;

import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.hq.utils.Constants;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.websocket.vo.Message;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
public class Test1Controller extends BaseController {


    @GetMapping("/test")
    public String test() {
        String userId = getUserId().toString();
        MsgUtil.sendPrivateMessage(userId, Constants.SYSTEM, "私信消息");
        return "test";
    }

    // 在Test1Controller中添加
    @GetMapping("/test-broadcast")
    public String broadcast() {
        MsgUtil.sendPublicMessage(Constants.SYSTEM, "广播消息");
        return "broadcast";
    }


}
