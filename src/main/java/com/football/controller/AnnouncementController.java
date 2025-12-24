package com.football.controller;

import com.football.auth.RequireRole;
import com.football.entity.Announcement;
import com.football.entity.UserRole;
import com.football.repository.AnnouncementRepository;
import com.football.service.SseService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {
    private final AnnouncementRepository announcementRepository;
    private final SseService sseService;

    public AnnouncementController(AnnouncementRepository announcementRepository, SseService sseService) {
        this.announcementRepository = announcementRepository;
        this.sseService = sseService;
    }

    @GetMapping
    public List<Announcement> getAnnouncements(@RequestParam(defaultValue = "6") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return announcementRepository
                .findAll(PageRequest.of(0, safeLimit, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent();
    }

    @PostMapping
    @RequireRole(UserRole.ADMIN)
    public Announcement createAnnouncement(@RequestBody Announcement announcement) {
        Announcement saved = announcementRepository.save(announcement);
        sseService.broadcast("announcement_created", saved);
        return saved;
    }
}
