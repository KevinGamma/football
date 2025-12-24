package com.football.service;

import com.football.entity.*;
import com.football.repository.LedgerRepository;
import com.football.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final LedgerRepository ledgerRepository;
    private final SseService sseService;

    public WalletService(WalletRepository walletRepository, LedgerRepository ledgerRepository, SseService sseService) {
        this.walletRepository = walletRepository;
        this.ledgerRepository = ledgerRepository;
        this.sseService = sseService;
    }

    @Transactional
    public void adjustBalance(Long teamId, BigDecimal amount, String reason) {
        Wallet wallet = walletRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setAvailable(wallet.getAvailable().add(amount));
        walletRepository.save(wallet);

        Ledger ledger = new Ledger();
        ledger.setTeam(wallet.getTeam());
        ledger.setType(LedgerType.ADMIN_ADJUST);
        ledger.setAmount(amount);
        ledger.setAfterAvailable(wallet.getAvailable());
        ledger.setAfterReserved(wallet.getReserved());
        ledgerRepository.save(ledger);

        sseService.broadcast("wallet_updated", wallet);
    }
}

