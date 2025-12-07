package com.turnbased.leaderboard.service;

import com.turnbased.leaderboard.model.PlayerRating;
import com.turnbased.leaderboard.repository.PlayerRatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Leaderboard service for managing player ratings
 * Updates ratings based on game results
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardService {
    
    private final PlayerRatingRepository repository;
    private static final int K_FACTOR = 32; // ELO K-factor
    private static final int INITIAL_RATING = 1000;
    
    /**
     * Update ratings based on game result
     */
    @Transactional
    public void updateRatings(String player1Id, String player2Id, String winnerId) {
        PlayerRating rating1 = getOrCreateRating(player1Id);
        PlayerRating rating2 = getOrCreateRating(player2Id);
        
        if (winnerId == null) {
            // Draw
            rating1.setDraws(rating1.getDraws() + 1);
            rating2.setDraws(rating2.getDraws() + 1);
        } else if (winnerId.equals(player1Id)) {
            // Player 1 wins
            updateRating(rating1, rating2, true);
            rating1.setWins(rating1.getWins() + 1);
            rating2.setLosses(rating2.getLosses() + 1);
        } else {
            // Player 2 wins
            updateRating(rating2, rating1, true);
            rating2.setWins(rating2.getWins() + 1);
            rating1.setLosses(rating1.getLosses() + 1);
        }
        
        repository.save(rating1);
        repository.save(rating2);
        
        log.info("Updated ratings: {}={}, {}={}", 
            player1Id, rating1.getRating(), player2Id, rating2.getRating());
    }
    
    /**
     * Get or create a player rating
     */
    private PlayerRating getOrCreateRating(String playerId) {
        return repository.findByPlayerId(playerId)
            .orElseGet(() -> {
                PlayerRating rating = new PlayerRating();
                rating.setPlayerId(playerId);
                rating.setRating(INITIAL_RATING);
                rating.setWins(0);
                rating.setLosses(0);
                rating.setDraws(0);
                return repository.save(rating);
            });
    }
    
    /**
     * Update ELO rating
     */
    private void updateRating(PlayerRating winner, PlayerRating loser, boolean isWin) {
        double expectedScoreWinner = 1.0 / (1.0 + Math.pow(10.0, (loser.getRating() - winner.getRating()) / 400.0));
        double expectedScoreLoser = 1.0 - expectedScoreWinner;
        
        int actualScoreWinner = isWin ? 1 : 0;
        int actualScoreLoser = isWin ? 0 : 1;
        
        int newRatingWinner = (int) Math.round(winner.getRating() + K_FACTOR * (actualScoreWinner - expectedScoreWinner));
        int newRatingLoser = (int) Math.round(loser.getRating() + K_FACTOR * (actualScoreLoser - expectedScoreLoser));
        
        winner.setRating(newRatingWinner);
        loser.setRating(newRatingLoser);
    }
    
    /**
     * Get top players by rating
     */
    public List<PlayerRating> getTopPlayers(int limit) {
        return repository.findAll().stream()
            .sorted((a, b) -> b.getRating().compareTo(a.getRating()))
            .limit(limit)
            .toList();
    }
    
    /**
     * Get player rating
     */
    public PlayerRating getPlayerRating(String playerId) {
        return getOrCreateRating(playerId);
    }
}

