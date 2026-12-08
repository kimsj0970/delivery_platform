package com.delivery.notification.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// 라이더·사용자 앱이 게이트웨이를 거쳐 /ws로 STOMP 연결을 맺는다
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 서버 → 앱 구독 경로. 사용자별 메시지는 /user/queue/... 로 보낸다
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }
}
/**
 *   ┌─────────────────┬─────────────────────┬───────────────────────┐
 *   │     접두사       │        방향          │       누가 쓰나         │
 *   ├─────────────────┼─────────────────────┼───────────────────────┤
 *   │ /app            │ 앱 → 서버            │ 앱이 메시지를 보낼 때     │
 *   ├─────────────────┼─────────────────────┼───────────────────────┤
 *   │ /topic          │ 서버 → 앱 (여러 명)    │ 앱이 구독해서 받음       │
 *   ├─────────────────┼─────────────────────┼───────────────────────┤
 *   │ /queue          │ 서버 → 앱 (1명)       │ 앱이 구독해서 받음       │
 *   ├─────────────────┼─────────────────────┼───────────────────────┤
 *   │ /user/queue/... │ 서버 → 특정 사용자     │ 앱이 구독해서 받음       │
 *   └─────────────────┴─────────────────────┴───────────────────────┘
 */