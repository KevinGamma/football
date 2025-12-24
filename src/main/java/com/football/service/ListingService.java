package com.football.service;

import com.football.auth.AuthContext;
import com.football.dto.ListingRequest;
import com.football.dto.ListingUpdateRequest;
import com.football.entity.Listing;
import com.football.entity.ListingStatus;
import com.football.entity.Ownership;
import com.football.entity.PlayerStatus;
import com.football.repository.ListingRepository;
import com.football.repository.OwnershipRepository;
import com.football.repository.PlayerRepository;
import com.football.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ListingService {
    private final ListingRepository listingRepository;
    private final OwnershipRepository ownershipRepository;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final SseService sseService;

    public ListingService(ListingRepository listingRepository, OwnershipRepository ownershipRepository, PlayerRepository playerRepository, TeamRepository teamRepository, SseService sseService) {
        this.listingRepository = listingRepository;
        this.ownershipRepository = ownershipRepository;
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
        this.sseService = sseService;
    }

    @Transactional
    public Listing createListing(ListingRequest request) {
        AuthContext.verifyTeamAccess(request.getTeamId());
        Ownership ownership = ownershipRepository.findByPlayerIdForUpdate(request.getPlayerId())
                .orElseThrow(() -> new RuntimeException("Ownership not found"));
        if (!ownership.getTeam().getId().equals(request.getTeamId())) {
            throw new RuntimeException("PLAYER_OWNERSHIP_MISMATCH");
        }
        if (ownership.getLockedTradeId() != null) {
            throw new RuntimeException("PLAYER_LOCKED");
        }
        if (ownership.getPlayer().getStatus() == PlayerStatus.FROZEN) {
            throw new RuntimeException("PLAYER_FROZEN");
        }
        if (request.getRecommendedFee() != null && request.getRecommendedFee().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("RECOMMENDED_FEE_NEGATIVE");
        }

        List<Listing> existing = listingRepository.findByPlayerIdAndStatus(request.getPlayerId(), ListingStatus.ACTIVE);
        if (!existing.isEmpty()) {
            throw new RuntimeException("LISTING_EXISTS");
        }

        Listing listing = new Listing();
        listing.setPlayer(playerRepository.getReferenceById(request.getPlayerId()));
        listing.setTeam(teamRepository.getReferenceById(request.getTeamId()));
        listing.setRecommendedFee(request.getRecommendedFee());
        listing.setRemark(request.getRemark());
        listing.setStatus(ListingStatus.ACTIVE);
        Listing saved = listingRepository.save(listing);
        sseService.broadcast("listing_created", saved);
        return saved;
    }

    @Transactional
    public Listing updateListing(Long id, ListingUpdateRequest request) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        AuthContext.verifyTeamAccess(listing.getTeam().getId());
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new RuntimeException("LISTING_NOT_ACTIVE");
        }
        if (request.getRecommendedFee() != null) {
            if (request.getRecommendedFee().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("RECOMMENDED_FEE_NEGATIVE");
            }
            listing.setRecommendedFee(request.getRecommendedFee());
        }
        if (request.getRemark() != null) {
            listing.setRemark(request.getRemark());
        }
        Listing saved = listingRepository.save(listing);
        sseService.broadcast("listing_updated", saved);
        return saved;
    }

    @Transactional
    public void removeListing(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        AuthContext.verifyTeamAccess(listing.getTeam().getId());
        if (listing.getStatus() != ListingStatus.REMOVED) {
            listing.setStatus(ListingStatus.REMOVED);
            listingRepository.save(listing);
            sseService.broadcast("listing_removed", listing);
        }
    }
}
