package com.turnbased.leaderboard.controller;

import com.turnbased.leaderboard.dto.LeaderboardEntry;
import com.turnbased.leaderboard.dto.PlayerRatingResponse;
import com.turnbased.leaderboard.model.PlayerRating;
import com.turnbased.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Leaderboard endpoints
 */
@RestController
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {
    
    private final LeaderboardService leaderboardService;
    
    /**
     * Get top players leaderboard
     */
    @GetMapping("/top")
    public ResponseEntity<List<LeaderboardEntry>> getTopPlayers(@RequestParam(defaultValue = "10") int limit) {
        List<PlayerRating> ratings = leaderboardService.getTopPlayers(limit);
        List<LeaderboardEntry> entries = ratings.stream()
            .map(r -> new LeaderboardEntry(
                r.getPlayerId(),
                r.getRating(),
                r.getWins(),
                r.getLosses(),
                r.getDraws()
            ))
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(entries);
    }
    
    /**
     * Get player rating
     */
    @GetMapping("/player/{playerId}")
    public ResponseEntity<PlayerRatingResponse> getPlayerRating(@PathVariable String playerId) {
        PlayerRating rating = leaderboardService.getPlayerRating(playerId);
        return ResponseEntity.ok(new PlayerRatingResponse(
            rating.getPlayerId(),
            rating.getRating(),
            rating.getWins(),
            rating.getLosses(),
            rating.getDraws()
        ));
    }
}

