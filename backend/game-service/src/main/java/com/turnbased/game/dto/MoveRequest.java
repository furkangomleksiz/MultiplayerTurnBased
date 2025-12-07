package com.turnbased.game.dto;

import lombok.Data;

@Data
public class MoveRequest {
    private int position; // 0-8 for 3x3 board
}

