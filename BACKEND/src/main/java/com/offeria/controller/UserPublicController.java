package com.offeria.controller;

import com.offeria.dto.auth.AuthDtos.PublicUser;
import com.offeria.exception.ApiException;
import com.offeria.security.AuthUser;
import com.offeria.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Utilisateurs (cartes publiques)")
public class UserPublicController {
    private final UserService users;

    public UserPublicController(UserService users) { this.users = users; }

    /** GET /api/users/public?ids=1,2,3 — noms d'affichage respectant la confidentialité (max 50). */
    @GetMapping("/public")
    public List<PublicUser> cards(@RequestParam String ids, @AuthenticationPrincipal AuthUser u) {
        List<Long> list = new ArrayList<>();
        try {
            for (String s : ids.split(",")) if (!s.isBlank()) list.add(Long.valueOf(s.trim()));
        } catch (NumberFormatException e) {
            throw ApiException.badRequest("Liste d'identifiants invalide.");
        }
        if (list.size() > 50) throw ApiException.badRequest("50 identifiants maximum.");
        return users.publicCards(list, u != null);
    }
}
