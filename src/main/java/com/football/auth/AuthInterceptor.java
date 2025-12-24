package com.football.auth;

import com.football.entity.UserAccount;
import com.football.entity.UserRole;
import com.football.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final UserAccountRepository userAccountRepository;

    public AuthInterceptor(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        if (isPublicPath(request, path)) {
            return true;
        }

        String token = extractToken(request, path);
        if (token == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }
        Optional<UserAccount> userOpt = userAccountRepository.findBySessionToken(token);
        if (userOpt.isEmpty()) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        UserAccount user = userOpt.get();
        if (user.getSessionExpiresAt() != null && user.getSessionExpiresAt().isBefore(LocalDateTime.now())) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        AuthContext.set(user);

        if (handler instanceof HandlerMethod handlerMethod) {
            RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
            if (requireRole == null) {
                requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
            }
            if (requireRole != null && !hasRole(user.getRole(), requireRole.value())) {
                response.setStatus(HttpStatus.FORBIDDEN.value());
                return false;
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    private boolean hasRole(UserRole role, UserRole[] allowed) {
        return Arrays.stream(allowed).anyMatch(r -> r == role);
    }

    private String extractToken(HttpServletRequest request, String path) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring("Bearer ".length()).trim();
        }
        if ("/api/events/stream".equals(path)) {
            String token = request.getParameter("token");
            if (token != null && !token.isBlank()) {
                return token.trim();
            }
        }
        return null;
    }

    private boolean isPublicPath(HttpServletRequest request, String path) {
        if (path.startsWith("/api/auth")) {
            return true;
        }
        return "GET".equalsIgnoreCase(request.getMethod()) && "/api/teams".equals(path);
    }
}
