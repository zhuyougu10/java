package lzpu.logistics.hq.websocket.handler;

import lombok.extern.log4j.Log4j2;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;
import org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Log4j2
public class CustomWebSocketHandlerDecoratorFactory implements WebSocketHandlerDecoratorFactory {

    // 存储用户 userId 与对应的 WebSocketSession 映射，只允许一个活跃 session
    public static final Map<String, WebSocketSession> userSessionMap = new ConcurrentHashMap<>();

    @Override
    public WebSocketHandler decorate(final WebSocketHandler handler) {
        return new WebSocketHandlerDecorator(handler) {
            @Override
            public void afterConnectionEstablished(WebSocketSession session) throws Exception {
                // 从 session attribute 中获取 userId（在握手阶段已存入）
                String userId = (String) session.getAttributes().get("userId");
                if (userId != null) {
                    log.info("用户 [{}] 建立新连接，session id 为 [{}]。", userId, session.getId());
                    // 如果已存在该用户的连接，则直接关闭旧连接
                    if (userSessionMap.containsKey(userId)) {
                        WebSocketSession oldSession = userSessionMap.get(userId);
                        if (oldSession != null && oldSession.isOpen()) {
                            log.info("检测到用户 [{}] 已存在的活跃连接，session id 为 [{}]。正在关闭旧连接。", userId, oldSession.getId());
                            oldSession.close(CloseStatus.NORMAL);
                        }
                    }
                    userSessionMap.put(userId, session);
                    log.info("用户 [{}] 现在使用的 session id 为 [{}]。", userId, session.getId());
                } else {
                    log.warn("session id 为 [{}] 的连接中未找到 userId 信息。", session.getId());
                }
                super.afterConnectionEstablished(session);
            }

            @Override
            public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
                // 从 session attribute 中获取 userId
                String userId = (String) session.getAttributes().get("userId");
                if (userId != null) {
                    log.info("用户 [{}] 的连接关闭，session id 为 [{}]，关闭状态为 {}。", userId, session.getId(), closeStatus);
                    // 只有当断开的是当前活跃的连接时，才移除该映射
                    WebSocketSession currentSession = userSessionMap.get(userId);
                    if (currentSession != null && currentSession.getId().equals(session.getId())) {
                        userSessionMap.remove(userId);
                        log.info("成功移除用户 [{}] 的 session 映射。", userId);
                    }
                } else {
                    log.warn("在关闭 session 时未找到 session id 为 [{}] 的 userId 信息。", session.getId());
                }
                super.afterConnectionClosed(session, closeStatus);
            }
        };
    }
}
