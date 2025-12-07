package com.turnbased.matchmaking.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket handler for matchmaking notifications
 * Clients connect to /ws/matchmaking?userId={userId}
 * Receives match notifications when matched with another player
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatchmakingWebSocketHandler extends TextWebSocketHandler {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Map of userId -> WebSocket session
    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = extractUserId(session);
        
        if (userId != null) {
            userSessions.put(userId, session);
            log.info("WebSocket connected: userId={}", userId);
            
            // Send connection confirmation
            sendMessage(session, new MatchmakingMessage("connected", null));
        } else {
            log.warn("WebSocket connection without userId, closing");
            session.close(CloseStatus.BAD_DATA);
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String userId = extractUserId(session);
        
        if (userId != null) {
            userSessions.remove(userId);
            log.info("WebSocket disconnected: userId={}", userId);
        }
    }
    
    /**
     * Send match found notification to a specific user
     */
    public void notifyMatchFound(String userId, String matchId) {
        WebSocketSession session = userSessions.get(userId);
        
        if (session != null && session.isOpen()) {
            try {
                sendMessage(session, new MatchmakingMessage("match_found", matchId));
                log.info("Sent match notification to userId={}, matchId={}", userId, matchId);
            } catch (IOException e) {
                log.error("Error sending match notification to userId={}", userId, e);
            }
        } else {
            log.warn("No active WebSocket session for userId={}", userId);
        }
    }
    
    private void sendMessage(WebSocketSession session, MatchmakingMessage message) throws IOException {
        String json = objectMapper.writeValueAsString(message);
        session.sendMessage(new TextMessage(json));
    }
    
    private String extractUserId(WebSocketSession session) {
        String query = session.getUri().getQuery();
        if (query != null && query.contains("userId=")) {
            // Extract userId from query parameter
            for (String param : query.split("&")) {
                if (param.startsWith("userId=")) {
                    return param.substring(7);
                }
            }
        }
        return null;
    }
    
    /**
     * Message structure for matchmaking WebSocket messages
     */
    private record MatchmakingMessage(String type, String matchId) {}
}

