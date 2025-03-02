package lzpu.logistics.hq.websocket.config;

import lzpu.logistics.hq.websocket.handler.CustomWebSocketHandlerDecoratorFactory;
import lzpu.logistics.hq.websocket.handler.CustomHandshakeHandler;
import lzpu.logistics.hq.websocket.interceptor.TokenHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 设置广播和点对点的代理前缀
        config.enableSimpleBroker("/topic", "/queue");
        // 设置用户消息前缀
        config.setUserDestinationPrefix("/user");
        // 定义应用程序消息前缀
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .addInterceptors(new TokenHandshakeInterceptor())
                .setHandshakeHandler(new CustomHandshakeHandler())
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }


    @Override
    public void configureWebSocketTransport(WebSocketTransportRegistration registry) {
        // 注册 WebSocketHandlerDecorator 工厂，实现对旧连接的强制关闭
        registry.setDecoratorFactories(new CustomWebSocketHandlerDecoratorFactory());
    }
}
