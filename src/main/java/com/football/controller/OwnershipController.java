package com.football.controller;

import com.football.auth.RequireRole;
import com.football.dto.OwnershipAssignRequest;
import com.football.entity.Ownership;
import com.football.entity.UserRole;
import com.football.repository.OwnershipRepository;
import com.football.repository.PlayerRepository;
import com.football.repository.TeamRepository;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ownerships")
@RequireRole(UserRole.ADMIN)
public class OwnershipController {
    private final OwnershipRepository ownershipRepository;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;

    public OwnershipController(OwnershipRepository ownershipRepository, PlayerRepository playerRepository, TeamRepository teamRepository) {
        this.ownershipRepository = ownershipRepository;
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
    }

    @GetMapping
    public List<Ownership> getOwnerships(@RequestParam(required = false) Long teamId) {
        if (teamId == null) {
            return ownershipRepository.findAll();
        }
        return ownershipRepository.findByTeamId(teamId);
    }

    @PostMapping("/assign")
    @Transactional
    public Ownership assignPlayer(@Valid @RequestBody OwnershipAssignRequest request) {
        Ownership ownership = ownershipRepository.findByPlayerIdForUpdate(request.getPlayerId()).orElse(null);
        if (ownership == null) {
            ownership = new Ownership();
            ownership.setPlayer(playerRepository.getReferenceById(request.getPlayerId()));
        } else if (ownership.getLockedTradeId() != null && !request.isForce()) {
            throw new RuntimeException("PLAYER_LOCKED");
        }
        ownership.setTeam(teamRepository.getReferenceById(request.getTeamId()));
        return ownershipRepository.save(ownership);
    }
}
