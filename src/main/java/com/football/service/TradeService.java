package com.football.service;

import com.football.auth.AuthContext;
import com.football.dto.TradeRequest;
import com.football.entity.*;
import com.football.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class TradeService {
    private final TradeRepository tradeRepository;
    private final WalletRepository walletRepository;
    private final OwnershipRepository ownershipRepository;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final LedgerRepository ledgerRepository;
    private final ListingRepository listingRepository;
    private final SseService sseService;

    public TradeService(TradeRepository tradeRepository, WalletRepository walletRepository, OwnershipRepository ownershipRepository, PlayerRepository playerRepository, TeamRepository teamRepository, LedgerRepository ledgerRepository, ListingRepository listingRepository, SseService sseService) {
        this.tradeRepository = tradeRepository;
        this.walletRepository = walletRepository;
        this.ownershipRepository = ownershipRepository;
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
        this.ledgerRepository = ledgerRepository;
        this.listingRepository = listingRepository;
        this.sseService = sseService;
    }

    @Transactional
    public Trade submitTrade(TradeRequest request) {
        AuthContext.verifyTeamAccess(request.getFromTeamId());
        // Basic Validation
        if (request.getFromTeamId() == null || request.getToTeamId() == null) {
            throw new IllegalArgumentException("TEAM_REQUIRED");
        }
        if (request.getFromTeamId().equals(request.getToTeamId())) {
            throw new IllegalArgumentException("From and To teams must be different");
        }
        if (request.getOutPlayer1Id() == null) {
            throw new IllegalArgumentException("OUT_PLAYER_REQUIRED");
        }
        if (request.getFee() == null) {
            throw new IllegalArgumentException("FEE_REQUIRED");
        }
        if (request.getFee().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("FEE_NEGATIVE");
        }

        // Lock Wallet (To Team) - Payer
        Wallet toWallet = walletRepository.findByIdForUpdate(request.getToTeamId())
                .orElseThrow(() -> new RuntimeException("To Team Wallet not found"));

        // Check Balance
        if (toWallet.getAvailable().compareTo(request.getFee()) < 0) {
            throw new RuntimeException("INSUFFICIENT_AVAILABLE");
        }

        // Fetch and Lock Players (Ownership)
        // We need to lock ownerships. Since JPA doesn't have bulk lock easily, we fetch them one by one or use a query.
        // For MVP, fetching one by one is fine, but we should order them to avoid deadlocks if we were locking multiple wallets.
        // Here we only lock one wallet, then players.

        List<Long> playerIds = new ArrayList<>();
        playerIds.add(request.getOutPlayer1Id());
        if (request.getOutPlayer2Id() != null) playerIds.add(request.getOutPlayer2Id());
        if (request.getInPlayer1Id() != null) playerIds.add(request.getInPlayer1Id());
        if (request.getInPlayer2Id() != null) playerIds.add(request.getInPlayer2Id());

        // Check for duplicates
        if (playerIds.stream().distinct().count() != playerIds.size()) {
             throw new IllegalArgumentException("Duplicate players in trade");
        }

        List<Ownership> ownerships = new ArrayList<>();
        for (Long pid : playerIds) {
            // We should probably lock ownership row.
            // But OwnershipRepository doesn't have lock method yet. I'll add it or just use findById and rely on optimistic locking or add pessimistic lock.
            // User said "必须事务 + 行锁".
            // I'll assume I need to add lock to OwnershipRepository.
            Ownership ownership = ownershipRepository.findByPlayerIdForUpdate(pid)
                    .orElseThrow(() -> new RuntimeException("Ownership not found for player " + pid));
            ownerships.add(ownership);
        }

        // Validate Ownership and Status
        for (Ownership o : ownerships) {
            if (o.getLockedTradeId() != null) {
                throw new RuntimeException("PLAYER_LOCKED: " + o.getPlayer().getName());
            }
            if (o.getPlayer().getStatus() == PlayerStatus.FROZEN) {
                throw new RuntimeException("PLAYER_FROZEN: " + o.getPlayer().getName());
            }

            boolean isOut = o.getPlayer().getId().equals(request.getOutPlayer1Id()) ||
                            (request.getOutPlayer2Id() != null && o.getPlayer().getId().equals(request.getOutPlayer2Id()));

            if (isOut) {
                if (!o.getTeam().getId().equals(request.getFromTeamId())) {
                    throw new RuntimeException("PLAYER_OWNERSHIP_MISMATCH: " + o.getPlayer().getName() + " should belong to From Team");
                }
            } else {
                if (!o.getTeam().getId().equals(request.getToTeamId())) {
                    throw new RuntimeException("PLAYER_OWNERSHIP_MISMATCH: " + o.getPlayer().getName() + " should belong to To Team");
                }
            }
        }

        // Create Trade
        Trade trade = new Trade();
        trade.setFromTeam(teamRepository.getReferenceById(request.getFromTeamId()));
        trade.setToTeam(teamRepository.getReferenceById(request.getToTeamId()));
        trade.setFee(request.getFee());
        trade.setOutPlayer1(playerRepository.getReferenceById(request.getOutPlayer1Id()));
        if (request.getOutPlayer2Id() != null) trade.setOutPlayer2(playerRepository.getReferenceById(request.getOutPlayer2Id()));
        if (request.getInPlayer1Id() != null) trade.setInPlayer1(playerRepository.getReferenceById(request.getInPlayer1Id()));
        if (request.getInPlayer2Id() != null) trade.setInPlayer2(playerRepository.getReferenceById(request.getInPlayer2Id()));
        trade.setStatus(TradeStatus.SUBMITTED);

        trade = tradeRepository.save(trade);

        // Update Wallet
        if (request.getFee().compareTo(BigDecimal.ZERO) > 0) {
            toWallet.setAvailable(toWallet.getAvailable().subtract(request.getFee()));
            toWallet.setReserved(toWallet.getReserved().add(request.getFee()));
            walletRepository.save(toWallet);

            // Ledger
            Ledger ledger = new Ledger();
            ledger.setTeam(toWallet.getTeam());
            ledger.setTrade(trade);
            ledger.setType(LedgerType.RESERVE);
            ledger.setAmount(request.getFee());
            ledger.setAfterAvailable(toWallet.getAvailable());
            ledger.setAfterReserved(toWallet.getReserved());
            ledgerRepository.save(ledger);
        }

        // Lock Players
        for (Ownership o : ownerships) {
            o.setLockedTradeId(trade.getId());
            ownershipRepository.save(o);
        }

        sseService.broadcast("trade_submitted", trade);
        return trade;
    }

    @Transactional
    public void approveTrade(Long tradeId, String adminName) {
        // Lock Trade
        Trade trade = tradeRepository.findByIdForUpdate(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        if (trade.getStatus() != TradeStatus.SUBMITTED) {
            throw new RuntimeException("TRADE_NOT_SUBMITTED"); // Idempotency check
        }

        // Lock Wallets
        // Lock in order of ID to avoid deadlock if we were locking multiple, but here we have specific roles.
        // However, to be safe, we can lock both.
        // From Team (Receiver)
        Wallet fromWallet = walletRepository.findByIdForUpdate(trade.getFromTeam().getId())
                .orElseThrow(() -> new RuntimeException("From Team Wallet not found"));
        // To Team (Payer)
        Wallet toWallet = walletRepository.findByIdForUpdate(trade.getToTeam().getId())
                .orElseThrow(() -> new RuntimeException("To Team Wallet not found"));

        // Lock Ownerships
        List<Long> playerIds = new ArrayList<>();
        playerIds.add(trade.getOutPlayer1().getId());
        if (trade.getOutPlayer2() != null) playerIds.add(trade.getOutPlayer2().getId());
        if (trade.getInPlayer1() != null) playerIds.add(trade.getInPlayer1().getId());
        if (trade.getInPlayer2() != null) playerIds.add(trade.getInPlayer2().getId());

        List<Ownership> ownerships = new ArrayList<>();
        for (Long pid : playerIds) {
            Ownership o = ownershipRepository.findByPlayerIdForUpdate(pid)
                    .orElseThrow(() -> new RuntimeException("Ownership not found for player " + pid));
            ownerships.add(o);
        }

        // Validate
        for (Ownership o : ownerships) {
            if (!Objects.equals(o.getLockedTradeId(), tradeId)) {
                throw new RuntimeException("PLAYER_LOCKED_MISMATCH: " + o.getPlayer().getName());
            }
        }

        if (toWallet.getReserved().compareTo(trade.getFee()) < 0) {
            // This should not happen if logic is correct
            throw new RuntimeException("INSUFFICIENT_RESERVED");
        }

        // Execute Money Transfer
        if (trade.getFee().compareTo(BigDecimal.ZERO) > 0) {
            // Payer (To Team) - already reserved
            toWallet.setReserved(toWallet.getReserved().subtract(trade.getFee()));
            // Receiver (From Team)
            fromWallet.setAvailable(fromWallet.getAvailable().add(trade.getFee()));

            walletRepository.save(toWallet);
            walletRepository.save(fromWallet);

            // Ledger for Payer (Transfer Out) - Optional but good
            Ledger ledgerOut = new Ledger();
            ledgerOut.setTeam(toWallet.getTeam());
            ledgerOut.setTrade(trade);
            ledgerOut.setType(LedgerType.TRANSFER_OUT);
            ledgerOut.setAmount(trade.getFee());
            ledgerOut.setAfterAvailable(toWallet.getAvailable());
            ledgerOut.setAfterReserved(toWallet.getReserved());
            ledgerRepository.save(ledgerOut);

            // Ledger for Receiver (Transfer In)
            Ledger ledgerIn = new Ledger();
            ledgerIn.setTeam(fromWallet.getTeam());
            ledgerIn.setTrade(trade);
            ledgerIn.setType(LedgerType.TRANSFER_IN);
            ledgerIn.setAmount(trade.getFee());
            ledgerIn.setAfterAvailable(fromWallet.getAvailable());
            ledgerIn.setAfterReserved(fromWallet.getReserved());
            ledgerRepository.save(ledgerIn);
        }

        // Execute Player Transfer
        for (Ownership o : ownerships) {
            boolean isOut = o.getPlayer().getId().equals(trade.getOutPlayer1().getId()) ||
                    (trade.getOutPlayer2() != null && o.getPlayer().getId().equals(trade.getOutPlayer2().getId()));

            if (isOut) {
                o.setTeam(trade.getToTeam());
            } else {
                o.setTeam(trade.getFromTeam());
            }
            o.setLockedTradeId(null); // Unlock
            ownershipRepository.save(o);

            // Update Listings
            List<Listing> listings = listingRepository.findByPlayerIdAndStatus(o.getPlayer().getId(), ListingStatus.ACTIVE);
            for (Listing l : listings) {
                l.setStatus(ListingStatus.SOLD);
                listingRepository.save(l);
                sseService.broadcast("listing_removed", l);
            }
        }

        // Update Trade Status
        trade.setStatus(TradeStatus.APPROVED);
        trade.setReviewedBy(adminName);
        trade.setReviewedAt(LocalDateTime.now());
        tradeRepository.save(trade);

        sseService.broadcast("trade_approved", trade);
        sseService.broadcast("wallet_updated", toWallet);
        sseService.broadcast("wallet_updated", fromWallet);
    }

    @Transactional
    public void rejectTrade(Long tradeId, String reason, String adminName) {
        // Lock Trade
        Trade trade = tradeRepository.findByIdForUpdate(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        if (trade.getStatus() != TradeStatus.SUBMITTED) {
            throw new RuntimeException("TRADE_NOT_SUBMITTED");
        }

        // Lock Wallet (To Team) - to refund
        Wallet toWallet = walletRepository.findByIdForUpdate(trade.getToTeam().getId())
                .orElseThrow(() -> new RuntimeException("To Team Wallet not found"));

        // Unlock Players
        List<Long> playerIds = new ArrayList<>();
        playerIds.add(trade.getOutPlayer1().getId());
        if (trade.getOutPlayer2() != null) playerIds.add(trade.getOutPlayer2().getId());
        if (trade.getInPlayer1() != null) playerIds.add(trade.getInPlayer1().getId());
        if (trade.getInPlayer2() != null) playerIds.add(trade.getInPlayer2().getId());

        for (Long pid : playerIds) {
            Ownership o = ownershipRepository.findByPlayerIdForUpdate(pid)
                    .orElseThrow(() -> new RuntimeException("Ownership not found for player " + pid));
            if (Objects.equals(o.getLockedTradeId(), tradeId)) {
                o.setLockedTradeId(null);
                ownershipRepository.save(o);
            }
        }

        // Refund Money
        if (trade.getFee().compareTo(BigDecimal.ZERO) > 0) {
            toWallet.setReserved(toWallet.getReserved().subtract(trade.getFee()));
            toWallet.setAvailable(toWallet.getAvailable().add(trade.getFee()));
            walletRepository.save(toWallet);

            // Ledger
            Ledger ledger = new Ledger();
            ledger.setTeam(toWallet.getTeam());
            ledger.setTrade(trade);
            ledger.setType(LedgerType.RELEASE);
            ledger.setAmount(trade.getFee());
            ledger.setAfterAvailable(toWallet.getAvailable());
            ledger.setAfterReserved(toWallet.getReserved());
            ledgerRepository.save(ledger);
        }

        // Update Trade Status
        trade.setStatus(TradeStatus.REJECTED);
        trade.setReason(reason);
        trade.setReviewedBy(adminName);
        trade.setReviewedAt(LocalDateTime.now());
        tradeRepository.save(trade);

        sseService.broadcast("trade_rejected", trade);
        sseService.broadcast("wallet_updated", toWallet);
    }
}
