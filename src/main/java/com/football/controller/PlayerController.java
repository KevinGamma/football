package com.football.controller;

import com.football.auth.RequireRole;
import com.football.entity.Player;
import com.football.entity.PlayerStatus;
import com.football.entity.UserRole;
import com.football.repository.PlayerRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/players")
public class PlayerController {
    private final PlayerRepository playerRepository;

    public PlayerController(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @GetMapping
    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    @PostMapping
    @RequireRole(UserRole.ADMIN)
    public Player createPlayer(@RequestBody Player player) {
        return playerRepository.save(player);
    }

    @PutMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    public Player updatePlayer(@PathVariable Long id, @RequestBody Player payload) {
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Player not found"));
        if (payload.getName() != null) {
            player.setName(payload.getName());
        }
        if (payload.getAge() != null) {
            player.setAge(payload.getAge());
        }
        if (payload.getPosition() != null) {
            player.setPosition(payload.getPosition());
        }
        if (payload.getAbility() != null) {
            player.setAbility(payload.getAbility());
        }
        if (payload.getPotential() != null) {
            player.setPotential(payload.getPotential());
        }
        if (payload.getDescription() != null) {
            player.setDescription(payload.getDescription());
        }
        if (payload.getImageUrl() != null) {
            player.setImageUrl(payload.getImageUrl());
        }
        if (payload.getStatus() != null) {
            player.setStatus(payload.getStatus());
        }
        return playerRepository.save(player);
    }

    @PostMapping("/{id}/status")
    @RequireRole(UserRole.ADMIN)
    public Player updateStatus(@PathVariable Long id, @RequestParam PlayerStatus status) {
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Player not found"));
        player.setStatus(status);
        return playerRepository.save(player);
    }

    @PostMapping("/{id}/image")
    @RequireRole(UserRole.ADMIN)
    public Player uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Player not found"));

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        // Save to both source and target to ensure persistence and immediate availability
        String uploadDir = "src/main/resources/static/uploads/";
        String targetDir = "target/classes/static/uploads/";

        Path uploadPath = Paths.get(uploadDir);
        Path targetPath = Paths.get(targetDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        if (!Files.exists(targetPath)) {
            Files.createDirectories(targetPath);
        }

        try (var inputStream = file.getInputStream()) {
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            Files.copy(filePath, targetPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        }

        String imageUrl = "/uploads/" + fileName;
        player.setImageUrl(imageUrl);
        return playerRepository.save(player);
    }

    @DeleteMapping("/{id}")
    @RequireRole(UserRole.ADMIN)
    public void deletePlayer(@PathVariable Long id) {
        playerRepository.deleteById(id);
    }
}
