package com.turnbased.matchmaking.config;

import com.turnbased.matchmaking.websocket.MatchmakingWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket configuration for matchmaking
 * Allows users to receive real-time match notifications
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {
    
    private final MatchmakingWebSocketHandler matchmakingWebSocketHandler;
    
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(matchmakingWebSocketHandler, "/ws/matchmaking")
            .setAllowedOrigins("*"); // In production, restrict to frontend origin
    }
}

