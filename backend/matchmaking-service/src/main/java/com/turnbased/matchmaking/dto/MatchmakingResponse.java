package com.turnbased.matchmaking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchmakingResponse {
    private String matchId;
    private String status; // "matched" or "waiting"
}

