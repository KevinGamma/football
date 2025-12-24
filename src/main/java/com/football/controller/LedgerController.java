package com.football.controller;

import com.football.auth.AuthContext;
import com.football.entity.Ledger;
import com.football.repository.LedgerRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ledgers")
public class LedgerController {
    private final LedgerRepository ledgerRepository;

    public LedgerController(LedgerRepository ledgerRepository) {
        this.ledgerRepository = ledgerRepository;
    }

    @GetMapping
    public List<Ledger> getLedgers(@RequestParam Long teamId, @RequestParam(defaultValue = "50") int limit) {
        AuthContext.verifyTeamAccess(teamId);
        int safeLimit = Math.max(1, Math.min(limit, 200));
        List<Ledger> ledgers = ledgerRepository.findByTeamIdOrderByCreatedAtDesc(teamId);
        if (ledgers.size() <= safeLimit) {
            return ledgers;
        }
        return ledgers.subList(0, safeLimit);
    }
}
