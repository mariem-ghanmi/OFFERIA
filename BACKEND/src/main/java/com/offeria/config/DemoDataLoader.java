package com.offeria.config;

import com.offeria.entity.Role;
import com.offeria.entity.User;
import com.offeria.enums.UserStatus;
import com.offeria.repository.RoleRepository;
import com.offeria.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;

/**
 * Données de démonstration, activées uniquement si offeria.demo-data=true (variable OFFERIA_DEMO_DATA=true).
 *
 * - Les 10 comptes de démonstration sont créés avec des mots de passe DÉTERMINISTES, lus depuis les variables
 *   OFFERIA_DEMO_ADMIN_PASSWORD (administrateur) et OFFERIA_DEMO_PASSWORD (autres comptes). Ils sont hachés avec le
 *   PasswordEncoder du projet (BCrypt) ; aucun mot de passe en clair n'est stocké en base.
 * - Le jeu de données (produits, services, avis, etc.) est inséré UNE SEULE FOIS, dans une transaction, depuis
 *   demo/demo-data.sql. Le marqueur d'idempotence est l'image demo-p01.jpg dans file_assets.
 * - Les images (demo/images/*.jpg) sont copiées dans le dossier d'envois (uploads/public) si elles manquent.
 * - Aucune donnée existante n'est supprimée.
 * Les mots de passe par défaut sont PUBLICS : usage local uniquement, jamais en production.
 */
@Component
public class DemoDataLoader implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);
    public static final String ADMIN_EMAIL = "admin@offeria.tn";
    private static final String MARKER = "demo-p01.jpg";

    private static final String[][] ACCOUNTS = {
            {"admin@offeria.tn", "Admin", "OFFERIA", "ADMIN"},
            {"client@offeria.tn", "Amira", "Ben Salah", "USER"},
            {"vendeur@offeria.tn", "Slim", "Gharbi", "USER"},
            {"prestataire@offeria.tn", "Nadia", "Mansouri", "USER"},
            {"pro@offeria.tn", "Karim", "Trabelsi", "USER"},
            {"tech@offeria.tn", "Mehdi", "Jlassi", "USER"},
            {"maison@offeria.tn", "Hichem", "Ouertani", "USER"},
            {"studio@offeria.tn", "Sonia", "Hamdi", "USER"},
            {"cours@offeria.tn", "Inès", "Khelifi", "USER"},
            {"sarra@offeria.tn", "Sarra", "Dhaouadi", "USER"},
    };

    @Value("${OFFERIA_DEMO_ADMIN_PASSWORD:Admin#Offeria2026}")
    private String adminPassword;
    @Value("${OFFERIA_DEMO_PASSWORD:Demo#Offeria2026}")
    private String demoPassword;

    private final AppProperties props;
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final JdbcTemplate jdbc;

    public DemoDataLoader(AppProperties props, UserRepository users, RoleRepository roles, PasswordEncoder encoder, JdbcTemplate jdbc) {
        this.props = props; this.users = users; this.roles = roles; this.encoder = encoder; this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (!props.demoData()) return;
        if (adminPassword == null || adminPassword.length() < 8 || demoPassword == null || demoPassword.length() < 8)
            throw new IllegalStateException("OFFERIA_DEMO_ADMIN_PASSWORD et OFFERIA_DEMO_PASSWORD doivent contenir au moins 8 caractères.");

        for (String[] a : ACCOUNTS) ensureAccount(a[0], a[1], a[2], "ADMIN".equals(a[3]) ? adminPassword : demoPassword, a[3]);

        copyImages();

        Integer done = jdbc.queryForObject("SELECT COUNT(*) FROM file_assets WHERE stored_name = ?", Integer.class, MARKER);
        if (done != null && done > 0) {
            log.info("Données de démonstration déjà présentes : aucun doublon créé.");
            return;
        }
        Resource sql = new ClassPathResource("demo/demo-data.sql");
        jdbc.execute((ConnectionCallback<Void>) c -> {
            ScriptUtils.executeSqlScript(c, new EncodedResource(sql, StandardCharsets.UTF_8));
            return null;
        });
        log.warn("DONNÉES DE DÉMO chargées (10 comptes, produits, services, images). Mots de passe documentés dans le README : NE PAS UTILISER EN PRODUCTION.");
    }

    /** Crée le compte s'il n'existe pas ; sinon resynchronise mot de passe, statut et rôle des comptes de démo uniquement. */
    private void ensureAccount(String email, String first, String last, String password, String roleName) {
        User u = users.findByEmailIgnoreCase(email).orElseGet(() -> {
            User n = new User();
            n.setEmail(email);
            n.setFirstName(first);
            n.setLastName(last);
            return n;
        });
        if (u.getPasswordHash() == null || !encoder.matches(password, u.getPasswordHash())) u.setPasswordHash(encoder.encode(password));
        u.setStatus(UserStatus.ACTIVE);
        u.setEmailVerified(true);
        u.setFailedLoginCount(0);
        u.setLockedUntil(null);
        Set<Role> rs = new HashSet<>();
        rs.add(roles.findByName("USER").orElseThrow());
        if ("ADMIN".equals(roleName)) rs.add(roles.findByName("ADMIN").orElseThrow());
        u.setRoles(rs);
        users.saveAndFlush(u);
    }

    private void copyImages() throws IOException {
        Path dir = Path.of(props.files().uploadDir()).toAbsolutePath().normalize().resolve("public");
        Files.createDirectories(dir);
        int copied = 0;
        for (Resource r : new PathMatchingResourcePatternResolver().getResources("classpath*:demo/images/demo-*.jpg")) {
            String name = r.getFilename();
            if (name == null) continue;
            Path target = dir.resolve(name).normalize();
            if (!target.startsWith(dir) || Files.exists(target)) continue;
            try (InputStream in = r.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                copied++;
            }
        }
        if (copied > 0) log.info("{} images de démonstration copiées dans {}", copied, dir);
    }
}
