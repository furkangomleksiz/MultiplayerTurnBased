package com.turnbased.leaderboard.repository;

import com.turnbased.leaderboard.model.PlayerRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlayerRatingRepository extends JpaRepository<PlayerRating, UUID> {
    Optional<PlayerRating> findByPlayerId(String playerId);
    
    @Query("SELECT p FROM PlayerRating p ORDER BY p.rating DESC")
    List<PlayerRating> findTopByOrderByRatingDesc();
}

