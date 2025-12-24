package com.football.repository;

import com.football.entity.Trade;
import com.football.entity.TradeStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findByStatus(TradeStatus status);

    @Query("SELECT t FROM Trade t WHERE t.fromTeam.id = :teamId OR t.toTeam.id = :teamId")
    List<Trade> findByTeamId(@Param("teamId") Long teamId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Trade t WHERE t.id = :id")
    Optional<Trade> findByIdForUpdate(@Param("id") Long id);

    List<Trade> findTop10ByStatusOrderByReviewedAtDesc(TradeStatus status);
}

