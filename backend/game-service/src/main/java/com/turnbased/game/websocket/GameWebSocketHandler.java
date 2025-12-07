package com.turnbased.game.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.turnbased.game.dto.GameResponse;
import com.turnbased.game.dto.MoveRequest;
import com.turnbased.game.model.Game;
import com.turnbased.game.service.GameService;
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
 * WebSocket handler for real-time game updates
 * Clients connect to /ws/game/{gameId}
 * Sends game state updates to all connected clients
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GameWebSocketHandler extends TextWebSocketHandler {
    
    private final GameService gameService;
    private final ObjectMapper objectMapper;
    private final Map<String, Map<WebSocketSession, String>> gameSessions = new ConcurrentHashMap<>();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String gameId = extractGameId(session);
        String userId = extractUserId(session);
        
        gameSessions.computeIfAbsent(gameId, k -> new ConcurrentHashMap<>()).put(session, userId);
        log.info("WebSocket connected: gameId={}, userId={}", gameId, userId);
        
        // Send current game state
        sendGameState(gameId, session);
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String gameId = extractGameId(session);
        String userId = extractUserId(session);
        
        try {
            MoveRequest moveRequest = objectMapper.readValue(message.getPayload(), MoveRequest.class);
            
            // Make move
            Game game = gameService.makeMove(
                java.util.UUID.fromString(gameId),
                userId,
                moveRequest.getPosition()
            );
            
            // Broadcast updated state to all connected clients
            broadcastGameState(gameId, game);
            
        } catch (Exception e) {
            log.error("Error handling move", e);
            session.sendMessage(new TextMessage("{\"error\":\"" + e.getMessage() + "\"}"));
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String gameId = extractGameId(session);
        Map<WebSocketSession, String> sessions = gameSessions.get(gameId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                gameSessions.remove(gameId);
            }
        }
        log.info("WebSocket disconnected: gameId={}", gameId);
    }
    
    /**
     * Broadcast game state to all clients connected to a game
     */
    public void broadcastGameState(String gameId, Game game) {
        Map<WebSocketSession, String> sessions = gameSessions.get(gameId);
        if (sessions != null) {
            GameResponse response = toResponse(game);
            try {
                String json = objectMapper.writeValueAsString(response);
                TextMessage message = new TextMessage(json);
                
                for (WebSocketSession session : sessions.keySet()) {
                    if (session.isOpen()) {
                        session.sendMessage(message);
                    }
                }
            } catch (IOException e) {
                log.error("Error broadcasting game state", e);
            }
        }
    }
    
    private void sendGameState(String gameId, WebSocketSession session) {
        try {
            Game game = gameService.getGame(java.util.UUID.fromString(gameId));
            GameResponse response = toResponse(game);
            String json = objectMapper.writeValueAsString(response);
            session.sendMessage(new TextMessage(json));
        } catch (Exception e) {
            log.error("Error sending game state", e);
        }
    }
    
    private String extractGameId(WebSocketSession session) {
        String path = session.getUri().getPath();
        // /ws/game/{gameId}
        String[] parts = path.split("/");
        return parts[parts.length - 1];
    }
    
    private String extractUserId(WebSocketSession session) {
        // In a real implementation, you'd extract this from the session or query params
        // For simplicity, we'll use a query parameter
        String query = session.getUri().getQuery();
        if (query != null && query.startsWith("userId=")) {
            return query.substring(7);
        }
        return "unknown";
    }
    
    private GameResponse toResponse(Game game) {
        return new GameResponse(
            game.getId().toString(),
            game.getMatchId(),
            game.getPlayer1Id(),
            game.getPlayer2Id(),
            game.getCurrentTurn(),
            game.getBoard(),
            game.getWinnerId(),
            game.getStatus().toString()
        );
    }
}

