package com.turnbased.game.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Game entity representing a Tic-Tac-Toe game
 */
@Entity
@Table(name = "games")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "match_id", nullable = false)
    private String matchId;
    
    @Column(name = "player1_id", nullable = false)
    private String player1Id;
    
    @Column(name = "player2_id", nullable = false)
    private String player2Id;
    
    @Column(name = "current_turn", nullable = false)
    private String currentTurn; // player1Id or player2Id
    
    @Column(nullable = false, length = 9)
    private String board; // "XOXOXOXOX" for 3x3 board
    
    @Column(name = "winner_id")
    private String winnerId; // null if ongoing or draw
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GameStatus status;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (board == null) {
            board = "         "; // Empty 3x3 board
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
    
    public enum GameStatus {
        IN_PROGRESS, FINISHED
    }
}

