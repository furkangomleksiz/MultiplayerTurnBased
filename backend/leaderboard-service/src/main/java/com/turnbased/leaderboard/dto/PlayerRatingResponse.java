package com.turnbased.leaderboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerRatingResponse {
    private String playerId;
    private Integer rating;
    private Integer wins;
    private Integer losses;
    private Integer draws;
}

