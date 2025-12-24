package com.football.controller;

import com.football.auth.AuthContext;
import com.football.auth.RequireRole;
import com.football.dto.TeamRequest;
import com.football.entity.Team;
import com.football.entity.Wallet;
import com.football.entity.Ownership;
import com.football.entity.UserRole;
import com.football.repository.OwnershipRepository;
import com.football.repository.TeamRepository;
import com.football.repository.WalletRepository;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {
    private final TeamRepository teamRepository;
    private final WalletRepository walletRepository;
    private final OwnershipRepository ownershipRepository;

    public TeamController(TeamRepository teamRepository, WalletRepository walletRepository, OwnershipRepository ownershipRepository) {
        this.teamRepository = teamRepository;
        this.walletRepository = walletRepository;
        this.ownershipRepository = ownershipRepository;
    }

    @GetMapping
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    @PostMapping
    @Transactional
    @RequireRole(UserRole.ADMIN)
    public Team createTeam(@Valid @RequestBody TeamRequest request) {
        Team team = new Team();
        team.setTeamName(request.getTeamName());
        team.setCoachName(request.getCoachName());
        team.setCoachQq(request.getCoachQq());
        Team saved = teamRepository.save(team);

        Wallet wallet = walletRepository.findById(saved.getId()).orElse(null);
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setTeam(saved);
            wallet.setTeamId(saved.getId());
            BigDecimal initial = request.getInitialBudget() == null ? BigDecimal.ZERO : request.getInitialBudget();
            if (initial.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("INITIAL_BUDGET_NEGATIVE");
            }
            wallet.setAvailable(initial);
            wallet.setReserved(BigDecimal.ZERO);
            walletRepository.save(wallet);
        }
        return saved;
    }

    @PutMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    public Team updateTeam(@PathVariable Long id, @RequestBody Team payload) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        if (payload.getTeamName() != null) {
            team.setTeamName(payload.getTeamName());
        }
        if (payload.getCoachName() != null) {
            team.setCoachName(payload.getCoachName());
        }
        if (payload.getCoachQq() != null) {
            team.setCoachQq(payload.getCoachQq());
        }
        return teamRepository.save(team);
    }

    @GetMapping("/{id}/roster")
    public List<Ownership> getRoster(@PathVariable Long id) {
        AuthContext.verifyTeamAccess(id);
        return ownershipRepository.findByTeamId(id);
    }
}

