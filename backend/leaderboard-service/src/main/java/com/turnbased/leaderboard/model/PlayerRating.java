package com.turnbased.leaderboard.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Player rating entity
 * Simple ELO-like rating system
 */
@Entity
@Table(name = "player_ratings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerRating {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false)
    private String playerId;
    
    @Column(nullable = false)
    private Integer rating; // Default 1000
    
    @Column(nullable = false)
    private Integer wins;
    
    @Column(nullable = false)
    private Integer losses;
    
    @Column(nullable = false)
    private Integer draws;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        if (rating == null) {
            rating = 1000;
        }
        if (wins == null) {
            wins = 0;
        }
        if (losses == null) {
            losses = 0;
        }
        if (draws == null) {
            draws = 0;
        }
        updatedAt = LocalDateTime.now();
    }
}

