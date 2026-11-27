package com.offeria.service;

import jakarta.servlet.http.HttpServletRequest;

/** Adresse IP (directe, non basée sur des en-têtes falsifiables) et navigateur de la requête. */
public record ClientInfo(String ip, String userAgent) {
    public static ClientInfo of(HttpServletRequest req) {
        return new ClientInfo(req.getRemoteAddr(), req.getHeader("User-Agent"));
    }
}
