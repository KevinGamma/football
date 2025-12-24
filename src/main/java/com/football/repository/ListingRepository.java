package com.football.repository;

import com.football.entity.Listing;
import com.football.entity.ListingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    List<Listing> findByStatus(ListingStatus status);
    List<Listing> findByPlayerIdAndStatus(Long playerId, ListingStatus status);
    List<Listing> findByTeamId(Long teamId);
    List<Listing> findByTeamIdAndStatus(Long teamId, ListingStatus status);
}

