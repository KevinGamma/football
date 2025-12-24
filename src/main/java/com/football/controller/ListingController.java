package com.football.controller;

import com.football.auth.AuthContext;
import com.football.auth.RequireRole;
import com.football.dto.ListingRequest;
import com.football.dto.ListingUpdateRequest;
import com.football.entity.Listing;
import com.football.entity.ListingStatus;
import com.football.entity.UserRole;
import com.football.repository.ListingRepository;
import com.football.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {
    private final ListingRepository listingRepository;
    private final ListingService listingService;

    public ListingController(ListingRepository listingRepository, ListingService listingService) {
        this.listingRepository = listingRepository;
        this.listingService = listingService;
    }

    @GetMapping
    public List<Listing> getActiveListings() {
        return listingRepository.findByStatus(ListingStatus.ACTIVE);
    }

    @GetMapping("/all")
    @RequireRole(UserRole.ADMIN)
    public List<Listing> getAllListings(@RequestParam(required = false) ListingStatus status) {
        if (status == null) {
            return listingRepository.findAll();
        }
        return listingRepository.findByStatus(status);
    }

    @GetMapping("/team/{teamId}")
    public List<Listing> getListingsByTeam(@PathVariable Long teamId, @RequestParam(required = false) ListingStatus status) {
        AuthContext.verifyTeamAccess(teamId);
        if (status == null) {
            return listingRepository.findByTeamId(teamId);
        }
        return listingRepository.findByTeamIdAndStatus(teamId, status);
    }

    @PostMapping
    public Listing createListing(@Valid @RequestBody ListingRequest request) {
        return listingService.createListing(request);
    }

    @PutMapping("/{id}")
    public Listing updateListing(@PathVariable Long id, @RequestBody ListingUpdateRequest request) {
        return listingService.updateListing(id, request);
    }

    @PostMapping("/{id}/remove")
    public void removeListing(@PathVariable Long id) {
        listingService.removeListing(id);
    }
}

