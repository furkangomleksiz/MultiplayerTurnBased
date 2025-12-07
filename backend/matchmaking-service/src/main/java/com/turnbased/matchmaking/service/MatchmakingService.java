package com.turnbased.matchmaking.service;

import com.turnbased.matchmaking.events.MatchCreatedEvent;
import com.turnbased.matchmaking.websocket.MatchmakingWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Matchmaking service that queues players and matches them
 * When 2 players are matched, publishes a MatchCreatedEvent to RabbitMQ
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MatchmakingService {
    
    private final RabbitTemplate rabbitTemplate;
    private final MatchmakingWebSocketHandler webSocketHandler;
    private final Queue<String> matchmakingQueue = new ConcurrentLinkedQueue<>();
    
    /**
     * Add player to matchmaking queue
     * If another player is waiting, create a match
     */
    public String enqueue(String userId) {
        log.info("Player {} joined matchmaking queue", userId);
        
        String matchedPlayer = matchmakingQueue.poll();
        
        if (matchedPlayer == null) {
            // No one waiting, add to queue
            matchmakingQueue.offer(userId);
            return null;
        } else {
            // Found a match!
            String matchId = UUID.randomUUID().toString();
            publishMatchCreated(matchId, matchedPlayer, userId);
            
            // Notify both players via WebSocket
            webSocketHandler.notifyMatchFound(userId, matchId);
            webSocketHandler.notifyMatchFound(matchedPlayer, matchId);
            
            return matchId;
        }
    }
    
    /**
     * Remove player from queue
     */
    public void dequeue(String userId) {
        matchmakingQueue.remove(userId);
        log.info("Player {} left matchmaking queue", userId);
    }
    
    /**
     * Publish match.created event to RabbitMQ fanout exchange
     */
    private void publishMatchCreated(String matchId, String player1Id, String player2Id) {
        MatchCreatedEvent event = new MatchCreatedEvent(
            matchId,
            player1Id,
            player2Id,
            System.currentTimeMillis()
        );
        
        rabbitTemplate.convertAndSend("match-exchange", "", event);
        log.info("Published match.created event: matchId={}, player1={}, player2={}", 
            matchId, player1Id, player2Id);
    }
}

