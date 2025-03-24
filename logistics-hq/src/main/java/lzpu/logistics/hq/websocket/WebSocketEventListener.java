package lzpu.logistics.hq.websocket;

import lombok.extern.log4j.Log4j2;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.hq.utils.MsgUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.Map;

@Component
@Log4j2
public class WebSocketEventListener {

    @Autowired
    private RedisCache redisCache;

    @EventListener
    public void handleSessionConnectedEvent(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = accessor.getUser();

        if (principal != null) {
            String userId = principal.getName();
            // 发送私信
            new java.util.Timer().schedule(
                    new java.util.TimerTask() {
                        @Override
                        public void run() {
                            MsgUtil.sendPrivateTodoCount(userId);

                            String key = "project:acceptance:notice:" + userId;
                            Map<String, Map<String, Object>> noticeMap = redisCache.getCacheMap(key);
                            if (noticeMap != null) {
                                for (Map<String, Object> map : noticeMap.values()) {
                                    MsgUtil.sendPrivateMessage(userId, "/queue/acceptance", "acceptance", map);
                                }
                            }


                        }
                    },
                    200
            );
        }

    }

    @EventListener
    public void handleDisconnectEvent(SessionDisconnectEvent event) {
        // 获取断开连接的会话信息
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        String username = accessor.getUser().getName();
        log.info("用户已断开连接: {}, Session ID: {}", username, sessionId);
    }

}
