package com.turnbased.matchmaking.controller;

import com.turnbased.matchmaking.dto.MatchmakingResponse;
import com.turnbased.matchmaking.service.MatchmakingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Matchmaking endpoints
 */
@RestController
@RequestMapping("/matchmaking")
@RequiredArgsConstructor
public class MatchmakingController {
    
    private final MatchmakingService matchmakingService;
    
    /**
     * Find a match - adds user to queue
     * Returns matchId if matched immediately, null if waiting
     */
    @PostMapping("/find")
    public ResponseEntity<MatchmakingResponse> findMatch(@RequestHeader("X-User-Id") String userId) {
        String matchId = matchmakingService.enqueue(userId);
        
        if (matchId != null) {
            return ResponseEntity.ok(new MatchmakingResponse(matchId, "matched"));
        } else {
            return ResponseEntity.ok(new MatchmakingResponse(null, "waiting"));
        }
    }
    
    /**
     * Cancel matchmaking
     */
    @PostMapping("/cancel")
    public ResponseEntity<Void> cancelMatchmaking(@RequestHeader("X-User-Id") String userId) {
        matchmakingService.dequeue(userId);
        return ResponseEntity.ok().build();
    }
}

