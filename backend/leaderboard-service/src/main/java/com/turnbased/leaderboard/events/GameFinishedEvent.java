package com.turnbased.leaderboard.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event published when a game finishes (win/draw)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameFinishedEvent implements Serializable {
    private String gameId;
    private String winnerId; // null if draw
    private String player1Id;
    private String player2Id;
    private Long timestamp;
}

