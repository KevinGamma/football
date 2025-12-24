package com.football.controller;

import com.football.auth.AuthContext;
import com.football.auth.RequireRole;
import com.football.dto.WalletAdjustRequest;
import com.football.entity.Wallet;
import com.football.entity.UserRole;
import com.football.repository.WalletRepository;
import com.football.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {
    private final WalletRepository walletRepository;
    private final WalletService walletService;

    public WalletController(WalletRepository walletRepository, WalletService walletService) {
        this.walletRepository = walletRepository;
        this.walletService = walletService;
    }

    @GetMapping
    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    @GetMapping("/{teamId}")
    public Wallet getWallet(@PathVariable Long teamId) {
        AuthContext.verifyTeamAccess(teamId);
        return walletRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }

    @PostMapping("/{teamId}/adjust")
    @RequireRole(UserRole.ADMIN)
    public void adjustWallet(@PathVariable Long teamId, @Valid @RequestBody WalletAdjustRequest request) {
        walletService.adjustBalance(teamId, request.getAmount(), request.getReason());
    }
}
