package com.offeria.security;

import java.util.Set;

/** Utilisateur authentifié (principal) construit à partir du JWT et revérifié en base à chaque requête. */
public record AuthUser(Long id, String email, Set<String> roles, Long sessionId) {
    public boolean isAdmin() { return roles.contains("ADMIN"); }
}
