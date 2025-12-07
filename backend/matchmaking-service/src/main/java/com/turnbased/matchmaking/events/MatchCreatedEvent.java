package com.turnbased.matchmaking.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event published when two users are matched for a game
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchCreatedEvent implements Serializable {
    private String matchId;
    private String player1Id;
    private String player2Id;
    private Long timestamp;
}

