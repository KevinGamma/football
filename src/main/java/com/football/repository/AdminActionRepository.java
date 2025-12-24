package com.football.repository;

import com.football.entity.AdminAction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdminActionRepository extends JpaRepository<AdminAction, Long> {
    List<AdminAction> findTop20ByOrderByCreatedAtDesc();
}

