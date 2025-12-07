package com.turnbased.game.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameResponse {
    private String id;
    private String matchId;
    private String player1Id;
    private String player2Id;
    private String currentTurn;
    private String board;
    private String winnerId;
    private String status;
}

