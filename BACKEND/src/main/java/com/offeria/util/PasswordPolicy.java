package com.offeria.util;

import java.util.Optional;

public final class PasswordPolicy {
    private PasswordPolicy() {}

    /** @return un message d'erreur en français, ou vide si le mot de passe respecte la politique. */
    public static Optional<String> check(String pwd, String email) {
        if (pwd == null || pwd.length() < 10) return Optional.of("Le mot de passe doit contenir au moins 10 caractères.");
        if (pwd.length() > 100) return Optional.of("Le mot de passe est trop long (100 caractères maximum).");
        if (!pwd.matches(".*[a-z].*")) return Optional.of("Le mot de passe doit contenir une minuscule.");
        if (!pwd.matches(".*[A-Z].*")) return Optional.of("Le mot de passe doit contenir une majuscule.");
        if (!pwd.matches(".*\\d.*")) return Optional.of("Le mot de passe doit contenir un chiffre.");
        if (!pwd.matches(".*[^A-Za-z0-9].*")) return Optional.of("Le mot de passe doit contenir un caractère spécial.");
        if (email != null && !email.isBlank()) {
            String local = email.split("@")[0].toLowerCase();
            if (local.length() >= 4 && pwd.toLowerCase().contains(local)) return Optional.of("Le mot de passe ne doit pas contenir votre adresse e-mail.");
        }
        return Optional.empty();
    }
}
