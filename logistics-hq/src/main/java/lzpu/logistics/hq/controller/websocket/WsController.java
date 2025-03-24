package lzpu.logistics.hq.controller.websocket;

import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.hq.utils.Constants;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.websocket.vo.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Date;
import java.util.HashMap;

@RestController
public class WsController extends BaseController {

    @Autowired
    private RedisCache redisCache;

    @GetMapping("/test")
    public String test() {
        String userId = getUserId().toString();
        MsgUtil.sendPrivateMessage(userId, Constants.QUEUE_NOTIFY, Constants.SYSTEM, "私信消息");
        return "test";
    }

    // 在Test1Controller中添加
    @GetMapping("/test-broadcast")
    public String broadcast() {
        MsgUtil.sendPublicMessage(Constants.SYSTEM, "广播消息");
        return "broadcast";
    }

    @MessageMapping("/heartbeat")
    @SendToUser("/queue/heartbeat")
    public Message handleHeartbeat(Message heartbeatMessage,
                                   Principal principal,
                                   SimpMessageHeaderAccessor accessor) {
        logger.info("收到心跳消息: {}", heartbeatMessage);
        String userId = principal.getName();
        return new Message(
                "server",
                userId,
                new HashMap<String, Object>() {{
                    put("status", "pong");
                    put("timestamp", new Date().getTime());
                }},
                new Date()
        );
    }

    @MessageMapping("/acceptance")
    @SendToUser("/queue/acceptance")
    public R handleAcceptance(Message acceptanceMessage,
                              Principal principal,
                              SimpMessageHeaderAccessor accessor) {
        logger.info("收到验收消息: {}", acceptanceMessage);
        redisCache.deleteCacheMapValue("project:acceptance:notice:" + principal.getName(), acceptanceMessage.getMessage().toString());
        return R.ok();
    }


}
