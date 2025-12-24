package com.football.repository;

import com.football.entity.UserAccount;
import com.football.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsername(String username);

    Optional<UserAccount> findBySessionToken(String sessionToken);

    boolean existsByUsername(String username);

    boolean existsByTeamId(Long teamId);

    long countByRole(UserRole role);
}
