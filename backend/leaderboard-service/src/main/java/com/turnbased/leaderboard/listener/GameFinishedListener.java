package com.turnbased.leaderboard.listener;

import com.turnbased.leaderboard.events.GameFinishedEvent;
import com.turnbased.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listens to game.finished events from RabbitMQ
 * Updates player ratings when a game finishes
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GameFinishedListener {
    
    private final LeaderboardService leaderboardService;
    
    @RabbitListener(queues = "game-finished-queue")
    public void handleGameFinished(GameFinishedEvent event) {
        log.info("Received game.finished event: gameId={}, winner={}", 
            event.getGameId(), event.getWinnerId());
        
        leaderboardService.updateRatings(
            event.getPlayer1Id(),
            event.getPlayer2Id(),
            event.getWinnerId()
        );
    }
}

