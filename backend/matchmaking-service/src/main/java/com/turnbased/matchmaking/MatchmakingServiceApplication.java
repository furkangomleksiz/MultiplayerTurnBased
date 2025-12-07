package com.turnbased.matchmaking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Matchmaking Service
 * Manages matchmaking queue and publishes match events when players are matched
 */
@SpringBootApplication
public class MatchmakingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MatchmakingServiceApplication.class, args);
    }
}

