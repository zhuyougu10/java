package lzpu.logistics.hq.controller;

import lzpu.logistics.common.annotation.Anonymous;
import lzpu.logistics.hq.utils.Constants;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.websocket.vo.Message;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
public class Test1Controller {


    @GetMapping("/test")
    @Anonymous
    public String test(String userId) {
        MsgUtil.sendPrivateNotify(userId, new Message(Constants.SYSTEM, userId, "私人消息", new Date()));
        return "test";
    }

    // 在Test1Controller中添加
    @GetMapping("/test-broadcast")
    @Anonymous
    public String broadcast() {
        MsgUtil.sendBroadcastMessage(new Message(Constants.SYSTEM, "all", "广播消息", new Date()));
        return "broadcast";
    }


}
