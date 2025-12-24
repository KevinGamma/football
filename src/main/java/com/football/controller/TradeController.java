package com.football.controller;

import com.football.auth.AuthContext;
import com.football.auth.RequireRole;
import com.football.dto.TradeRequest;
import com.football.entity.Trade;
import com.football.entity.TradeStatus;
import com.football.entity.UserRole;
import com.football.repository.TradeRepository;
import com.football.service.TradeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradeController {
    private final TradeService tradeService;
    private final TradeRepository tradeRepository;

    public TradeController(TradeService tradeService, TradeRepository tradeRepository) {
        this.tradeService = tradeService;
        this.tradeRepository = tradeRepository;
    }

    @GetMapping
    public List<Trade> getTrades(@RequestParam(required = false) TradeStatus status) {
        if (status == null) {
            return tradeRepository.findAll();
        }
        return tradeRepository.findByStatus(status);
    }

    @GetMapping("/latest")
    public List<Trade> getLatestTrades(@RequestParam(defaultValue = "APPROVED") TradeStatus status) {
        return tradeRepository.findTop10ByStatusOrderByReviewedAtDesc(status);
    }

    @PostMapping
    public ResponseEntity<Trade> submitTrade(@Valid @RequestBody TradeRequest request) {
        return ResponseEntity.ok(tradeService.submitTrade(request));
    }

    @GetMapping("/team/{teamId}")
    public List<Trade> getTradesByTeam(@PathVariable Long teamId, @RequestParam(required = false) TradeStatus status) {
        AuthContext.verifyTeamAccess(teamId);
        List<Trade> trades = tradeRepository.findByTeamId(teamId);
        if (status == null) {
            return trades;
        }
        return trades.stream().filter(trade -> trade.getStatus() == status).toList();
    }

    @PostMapping("/{id}/approve")
    @RequireRole(UserRole.ADMIN)
    public ResponseEntity<Void> approveTrade(@PathVariable Long id, @RequestParam String adminName) {
        tradeService.approveTrade(id, adminName);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/reject")
    @RequireRole(UserRole.ADMIN)
    public ResponseEntity<Void> rejectTrade(@PathVariable Long id, @RequestParam String reason, @RequestParam String adminName) {
        tradeService.rejectTrade(id, reason, adminName);
        return ResponseEntity.ok().build();
    }
}

