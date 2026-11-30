package com.example.fuyuan.service;

import com.example.fuyuan.entity.AdminUser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthTokenService {
    public static final String PRINCIPAL_ATTRIBUTE = AuthTokenService.class.getName() + ".principal";
    private static final long TOKEN_TTL_HOURS = 8;

    private final Map<String, AuthPrincipal> tokens = new ConcurrentHashMap<>();

    public String issue(AdminUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String role = user.getRole() == null || user.getRole().isBlank() ? "ADMIN" : user.getRole();
        tokens.put(token, new AuthPrincipal(user.getId(), user.getUsername(), role,
                Instant.now().plus(TOKEN_TTL_HOURS, ChronoUnit.HOURS)));
        return token;
    }

    public AuthPrincipal authenticate(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        String token = authorization.substring(7).trim();
        AuthPrincipal principal = tokens.get(token);
        if (principal == null) {
            return null;
        }
        if (principal.expiresAt().isBefore(Instant.now())) {
            tokens.remove(token);
            return null;
        }
        return principal;
    }

    public record AuthPrincipal(Long id, String username, String role, Instant expiresAt) {
        public boolean isAdmin() {
            return "ADMIN".equals(role);
        }
    }
}
