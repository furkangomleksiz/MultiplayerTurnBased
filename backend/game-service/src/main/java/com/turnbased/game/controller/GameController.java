package com.turnbased.game.controller;

import com.turnbased.game.dto.GameResponse;
import com.turnbased.game.dto.MoveRequest;
import com.turnbased.game.model.Game;
import com.turnbased.game.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Game REST endpoints
 */
@RestController
@RequestMapping("/game")
@RequiredArgsConstructor
public class GameController {
    
    private final GameService gameService;
    
    /**
     * Get game state by gameId
     */
    @GetMapping("/{gameId}")
    public ResponseEntity<GameResponse> getGame(@PathVariable String gameId) {
        Game game = gameService.getGame(UUID.fromString(gameId));
        return ResponseEntity.ok(toResponse(game));
    }
    
    /**
     * Get game state by matchId
     */
    @GetMapping("/match/{matchId}")
    public ResponseEntity<GameResponse> getGameByMatchId(@PathVariable String matchId) {
        Game game = gameService.getGameByMatchId(matchId);
        return ResponseEntity.ok(toResponse(game));
    }
    
    /**
     * Make a move (also available via WebSocket)
     */
    @PostMapping("/{gameId}/move")
    public ResponseEntity<GameResponse> makeMove(
            @PathVariable String gameId,
            @RequestBody MoveRequest request,
            @RequestHeader("X-User-Id") String userId) {
        
        Game game = gameService.makeMove(
            UUID.fromString(gameId),
            userId,
            request.getPosition()
        );
        
        return ResponseEntity.ok(toResponse(game));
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

