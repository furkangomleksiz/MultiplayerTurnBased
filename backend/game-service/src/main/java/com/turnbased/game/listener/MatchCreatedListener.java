package com.turnbased.game.listener;

import com.turnbased.game.events.MatchCreatedEvent;
import com.turnbased.game.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listens to match.created events from RabbitMQ
 * Creates a new game when a match is created
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatchCreatedListener {
    
    private final GameService gameService;
    
    @RabbitListener(queues = "match-created-queue")
    public void handleMatchCreated(MatchCreatedEvent event) {
        log.info("Received match.created event: matchId={}, player1={}, player2={}", 
            event.getMatchId(), event.getPlayer1Id(), event.getPlayer2Id());
        
        gameService.createGame(
            event.getMatchId(),
            event.getPlayer1Id(),
            event.getPlayer2Id()
        );
    }
}

