package com.turnbased.game.service;

import com.turnbased.game.events.GameFinishedEvent;
import com.turnbased.game.model.Game;
import com.turnbased.game.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Game service for managing Tic-Tac-Toe game logic
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameService {
    
    private final GameRepository gameRepository;
    private final RabbitTemplate rabbitTemplate;
    
    /**
     * Create a new game from a match
     */
    @Transactional
    public Game createGame(String matchId, String player1Id, String player2Id) {
        Game game = new Game();
        game.setMatchId(matchId);
        game.setPlayer1Id(player1Id);
        game.setPlayer2Id(player2Id);
        game.setCurrentTurn(player1Id); // Player 1 starts
        game.setBoard("         "); // Empty board
        game.setStatus(Game.GameStatus.IN_PROGRESS);
        
        game = gameRepository.save(game);
        log.info("Created game {} for match {}", game.getId(), matchId);
        return game;
    }
    
    /**
     * Make a move on the board
     * Returns updated game state
     */
    @Transactional
    public Game makeMove(UUID gameId, String userId, int position) {
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        // Validate turn
        if (!game.getCurrentTurn().equals(userId)) {
            throw new IllegalArgumentException("Not your turn");
        }
        
        // Validate position
        if (position < 0 || position >= 9) {
            throw new IllegalArgumentException("Invalid position");
        }
        
        // Check if position is already taken
        char[] board = game.getBoard().toCharArray();
        if (board[position] != ' ') {
            throw new IllegalArgumentException("Position already taken");
        }
        
        // Make move
        char symbol = userId.equals(game.getPlayer1Id()) ? 'X' : 'O';
        board[position] = symbol;
        game.setBoard(new String(board));
        
        // Check for win or draw
        String winner = checkWinner(game, board);
        if (winner != null) {
            game.setWinnerId(winner);
            game.setStatus(Game.GameStatus.FINISHED);
            publishGameFinished(game);
        } else if (isBoardFull(board)) {
            game.setStatus(Game.GameStatus.FINISHED);
            publishGameFinished(game);
        } else {
            // Switch turn
            game.setCurrentTurn(
                game.getCurrentTurn().equals(game.getPlayer1Id()) 
                    ? game.getPlayer2Id() 
                    : game.getPlayer1Id()
            );
        }
        
        return gameRepository.save(game);
    }
    
    /**
     * Check if there's a winner
     * Returns playerId if winner found, null otherwise
     */
    private String checkWinner(Game game, char[] board) {
        // Check rows
        for (int i = 0; i < 3; i++) {
            if (board[i*3] != ' ' && board[i*3] == board[i*3+1] && board[i*3+1] == board[i*3+2]) {
                return board[i*3] == 'X' ? game.getPlayer1Id() : game.getPlayer2Id();
            }
        }
        
        // Check columns
        for (int i = 0; i < 3; i++) {
            if (board[i] != ' ' && board[i] == board[i+3] && board[i+3] == board[i+6]) {
                return board[i] == 'X' ? game.getPlayer1Id() : game.getPlayer2Id();
            }
        }
        
        // Check diagonals
        if (board[0] != ' ' && board[0] == board[4] && board[4] == board[8]) {
            return board[0] == 'X' ? game.getPlayer1Id() : game.getPlayer2Id();
        }
        if (board[2] != ' ' && board[2] == board[4] && board[4] == board[6]) {
            return board[2] == 'X' ? game.getPlayer1Id() : game.getPlayer2Id();
        }
        
        return null;
    }
    
    /**
     * Check if board is full (draw)
     */
    private boolean isBoardFull(char[] board) {
        for (char c : board) {
            if (c == ' ') {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Publish game.finished event to RabbitMQ
     */
    private void publishGameFinished(Game game) {
        GameFinishedEvent event = new GameFinishedEvent(
            game.getId().toString(),
            game.getWinnerId(),
            game.getPlayer1Id(),
            game.getPlayer2Id(),
            System.currentTimeMillis()
        );
        
        rabbitTemplate.convertAndSend("game-exchange", "", event);
        log.info("Published game.finished event: gameId={}, winner={}", 
            game.getId(), game.getWinnerId());
    }
    
    public Game getGame(UUID gameId) {
        return gameRepository.findById(gameId)
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
    }
    
    public Game getGameByMatchId(String matchId) {
        return gameRepository.findByMatchId(matchId)
            .orElseThrow(() -> new IllegalArgumentException("Game not found for matchId: " + matchId));
    }
}

