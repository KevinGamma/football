package com.football.repository;

import com.football.entity.Ledger;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LedgerRepository extends JpaRepository<Ledger, Long> {
    List<Ledger> findByTeamIdOrderByCreatedAtDesc(Long teamId);
}

