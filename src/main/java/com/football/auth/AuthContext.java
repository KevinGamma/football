package com.football.auth;

import com.football.entity.UserAccount;
import com.football.entity.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class AuthContext {
    private static final ThreadLocal<UserAccount> CURRENT = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(UserAccount user) {
        CURRENT.set(user);
    }

    public static UserAccount get() {
        return CURRENT.get();
    }

    public static UserAccount requireUser() {
        UserAccount user = CURRENT.get();
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
        }
        return user;
    }

    public static void requireAdmin() {
        UserAccount user = requireUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ADMIN_ONLY");
        }
    }

    public static void verifyTeamAccess(Long teamId) {
        UserAccount user = requireUser();
        if (user.getRole() == UserRole.USER) {
            if (user.getTeam() == null || !user.getTeam().getId().equals(teamId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "TEAM_MISMATCH");
            }
        }
    }

    public static Long requireTeamId() {
        UserAccount user = requireUser();
        if (user.getRole() != UserRole.USER || user.getTeam() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "TEAM_REQUIRED");
        }
        return user.getTeam().getId();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
