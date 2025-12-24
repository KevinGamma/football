package com.football.repository;

import com.football.entity.Ownership;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface OwnershipRepository extends JpaRepository<Ownership, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Ownership o WHERE o.player.id = :playerId")
    Optional<Ownership> findByPlayerIdForUpdate(@Param("playerId") Long playerId);

    Optional<Ownership> findByPlayerId(Long playerId);

    List<Ownership> findByTeamId(Long teamId);
}
