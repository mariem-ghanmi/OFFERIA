package com.offeria.controller;

import com.offeria.config.AppProperties;
import com.offeria.dto.auth.AuthDtos.*;
import com.offeria.exception.ApiException;
import com.offeria.security.AuthUser;
import com.offeria.service.AuthService;
import com.offeria.service.AuthService.AuthResult;
import com.offeria.service.ClientInfo;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;

/**
 * Le Refresh Token est un cookie HttpOnly + SameSite (+ Secure en production/HTTPS), jamais visible du JavaScript.
 * /refresh et /logout lisent ce cookie : ils exigent l'en-tête X-Requested-With (non envoyable par un formulaire
 * inter-sites sans préflight CORS) et une origine autorisée → protection CSRF.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification")
public class AuthController {
    static final String COOKIE = "offeria_rt";
    private final AuthService auth;
    private final AppProperties props;

    public AuthController(AuthService auth, AppProperties props) {
        this.auth = auth;
        this.props = props;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse register(@Valid @RequestBody RegisterRequest r, HttpServletRequest req) {
        auth.register(r, ClientInfo.of(req));
        return new MessageResponse("Si l'adresse est valide, un e-mail de confirmation vient d'être envoyé.");
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r, HttpServletRequest req, HttpServletResponse res) {
        AuthResult result = auth.login(r, ClientInfo.of(req));
        if (result.refreshToken() != null) setCookie(res, result.refreshToken(), false);
        return result.body();
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(HttpServletRequest req, HttpServletResponse res) {
        csrfCheck(req);
        AuthResult result = auth.refresh(readCookie(req), ClientInfo.of(req));
        setCookie(res, result.refreshToken(), false);
        return result.body();
    }

    @PostMapping("/logout")
    public MessageResponse logout(HttpServletRequest req, HttpServletResponse res, @AuthenticationPrincipal AuthUser user) {
        csrfCheck(req);
        auth.logout(readCookie(req), user == null ? null : user.sessionId(), ClientInfo.of(req));
        setCookie(res, "", true);
        return new MessageResponse("Déconnecté.");
    }

    @PostMapping("/logout-all")
    public MessageResponse logoutAll(HttpServletRequest req, HttpServletResponse res, @AuthenticationPrincipal AuthUser user) {
        if (user == null) throw ApiException.unauthorized("Authentification requise.");
        auth.logoutAll(user.id(), ClientInfo.of(req));
        setCookie(res, "", true);
        return new MessageResponse("Toutes les sessions ont été fermées.");
    }

    @PostMapping("/verify-email")
    public MessageResponse verify(@Valid @RequestBody TokenRequest r) {
        auth.verifyEmail(r.token());
        return new MessageResponse("Adresse e-mail confirmée.");
    }

    @PostMapping("/resend-verification")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse resend(@Valid @RequestBody EmailRequest r) {
        auth.resendVerification(r.email());
        return new MessageResponse("Si un compte correspond, un e-mail a été envoyé.");
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse forgot(@Valid @RequestBody EmailRequest r, HttpServletRequest req) {
        auth.forgotPassword(r.email(), ClientInfo.of(req));
        return new MessageResponse("Si un compte correspond, un e-mail de réinitialisation a été envoyé.");
    }

    @PostMapping("/reset-password")
    public MessageResponse reset(@Valid @RequestBody ResetPasswordRequest r, HttpServletRequest req) {
        auth.resetPassword(r, ClientInfo.of(req));
        return new MessageResponse("Mot de passe réinitialisé. Vous pouvez vous connecter.");
    }

    private void csrfCheck(HttpServletRequest req) {
        if (!"OFFERIA".equals(req.getHeader("X-Requested-With"))) throw ApiException.forbidden("En-tête de sécurité manquant.");
        String origin = req.getHeader("Origin");
        if (origin != null && !props.cors().allowedOrigins().contains(origin)) throw ApiException.forbidden("Origine non autorisée.");
    }

    private static String readCookie(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) if (COOKIE.equals(c.getName())) return c.getValue();
        return null;
    }

    private void setCookie(HttpServletResponse res, String value, boolean clear) {
        ResponseCookie c = ResponseCookie.from(COOKIE, value)
                .httpOnly(true)
                .secure(props.cookie().secure())
                .sameSite(props.cookie().sameSite())
                .path("/api/auth")
                .maxAge(clear ? Duration.ZERO : Duration.ofDays(props.jwt().refreshTtlDays()))
                .build();
        res.addHeader(HttpHeaders.SET_COOKIE, c.toString());
    }
}
