package com.football.service;

import com.football.auth.AuthContext;
import com.football.dto.AuthLoginRequest;
import com.football.dto.AuthRegisterRequest;
import com.football.dto.AuthResponse;
import com.football.dto.AuthUserResponse;
import com.football.entity.Team;
import com.football.entity.UserAccount;
import com.football.entity.UserRole;
import com.football.repository.TeamRepository;
import com.football.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    private final UserAccountRepository userAccountRepository;
    private final TeamRepository teamRepository;
    private final PasswordEncoder passwordEncoder;
    private final int tokenDays;

    public AuthService(UserAccountRepository userAccountRepository,
                       TeamRepository teamRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.auth.token-days:7}") int tokenDays) {
        this.userAccountRepository = userAccountRepository;
        this.teamRepository = teamRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenDays = tokenDays;
    }

    public AuthResponse register(AuthRegisterRequest request) {
        if (userAccountRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "USERNAME_EXISTS");
        }
        Team team = teamRepository.findById(request.getTeamId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "TEAM_NOT_FOUND"));
        if (userAccountRepository.existsByTeamId(team.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "TEAM_ALREADY_BOUND");
        }

        UserAccount user = new UserAccount();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);
        user.setTeam(team);
        user.setCreatedAt(LocalDateTime.now());
        userAccountRepository.save(user);

        return issueToken(user);
    }

    public AuthResponse login(AuthLoginRequest request) {
        UserAccount user = userAccountRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }
        return issueToken(user);
    }

    public void logout() {
        UserAccount user = AuthContext.requireUser();
        user.setSessionToken(null);
        user.setSessionExpiresAt(null);
        userAccountRepository.save(user);
    }

    public AuthUserResponse me() {
        return toUserResponse(AuthContext.requireUser());
    }

    private AuthResponse issueToken(UserAccount user) {
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(tokenDays);
        user.setSessionToken(UUID.randomUUID().toString().replace("-", ""));
        user.setSessionExpiresAt(expiresAt);
        userAccountRepository.save(user);

        AuthResponse response = new AuthResponse();
        response.setToken(user.getSessionToken());
        response.setExpiresAt(expiresAt);
        response.setUser(toUserResponse(user));
        return response;
    }

    private AuthUserResponse toUserResponse(UserAccount user) {
        AuthUserResponse response = new AuthUserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        if (user.getTeam() != null) {
            response.setTeamId(user.getTeam().getId());
            response.setTeamName(user.getTeam().getTeamName());
        }
        return response;
    }
}
