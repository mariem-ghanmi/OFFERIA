package com.offeria.service;

import com.offeria.dto.PageResponse;
import com.offeria.entity.BaseEntity;
import com.offeria.exception.ApiException;
import com.offeria.security.AuthUser;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * CRUD générique sécurisé : autorisation par propriétaire (direct, via profil professionnel ou via parent),
 * filtres déclaratifs (egalité / intervalle / recherche texte), tri en liste blanche, statuts contrôlés.
 */
public abstract class CrudSupport<E extends BaseEntity, Q, P> {

    protected final EntityMeta meta;
    private final AdminAudit audit;
    private final List<CrudHook<E>> hooks;

    protected CrudSupport(EntityMeta meta, AdminAudit audit, List<CrudHook<E>> hooks) {
        this.meta = meta;
        this.audit = audit;
        this.hooks = hooks;
    }

    // ------------------------------------------------------------ à fournir par le code généré
    protected abstract JpaRepository<E, Long> repo();
    protected abstract JpaSpecificationExecutor<E> specRepo();
    protected abstract E newEntity();
    protected abstract void apply(E e, Q req, boolean creating);
    protected abstract P toResponse(E e, boolean full);
    protected abstract String ownerField();
    protected abstract Long ownedValue(Long userId);
    protected abstract Long ownerUserId(E e);
    protected abstract void assignOwner(E e, Long userId);
    protected abstract String statusOf(E e);
    protected abstract void applyStatus(E e, String value);
    protected abstract void countView(Long id);

    // ------------------------------------------------------------ API publique
    public P present(E e, AuthUser user) {
        return toResponse(e, isOwnerOrAdmin(e, user));
    }

    public P presentPublic(E e) { return toResponse(e, false); }

    @Transactional(readOnly = true)
    public PageResponse<P> list(Map<String, String> params, AuthUser user) {
        boolean admin = user != null && user.isAdmin();
        Specification<E> spec = filters(params);
        if (meta.publicRead()) {
            if (!(admin && "true".equals(params.get("all")))) spec = spec.and(publicVisibility());
        } else if (!admin) {
            requireUser(user);
            spec = spec.and(ownedBy(user.id()));
        }
        return page(spec, params, user);
    }

    @Transactional(readOnly = true)
    public PageResponse<P> mine(Map<String, String> params, AuthUser user) {
        requireUser(user);
        return page(filters(params).and(ownedBy(user.id())), params, user);
    }

    @Transactional
    public P get(Long id, AuthUser user) {
        E e = load(id);
        boolean owner = isOwnerOrAdmin(e, user);
        if (!owner) {
            if (!meta.publicRead() || !isPubliclyVisible(e)) throw ApiException.notFound(meta.name());
            countView(id);
        }
        return toResponse(e, owner);
    }

    @Transactional
    public P create(Q req, AuthUser user) {
        requireUser(user);
        boolean admin = user.isAdmin();
        if (meta.adminWrite() && !admin) throw ApiException.forbidden("Réservé aux administrateurs.");
        E e = newEntity();
        apply(e, req, true);
        if (meta.ownerMode() != EntityMeta.Owner.NONE) {
            assignOwner(e, user.id());
            if (meta.ownerMode() == EntityMeta.Owner.PARENT) {
                Long parentOwner = ownerUserId(e);
                if (parentOwner == null) throw ApiException.notFound("Élément parent");
                if (!parentOwner.equals(user.id()) && !admin) throw ApiException.forbidden("Vous n'êtes pas propriétaire de l'élément parent.");
            }
        }
        for (CrudHook<E> h : hooks) h.beforeCreate(e, user);
        e = repo().save(e);
        for (CrudHook<E> h : hooks) h.afterCreate(e, user);
        if (admin && meta.adminWrite()) audit.log(user.id(), "CREATE", meta.name(), e.getId(), null);
        return toResponse(e, true);
    }

    @Transactional
    public P update(Long id, Q req, AuthUser user) {
        requireUser(user);
        E e = load(id);
        authorizeWrite(e, user);
        apply(e, req, false);
        if (meta.ownerMode() == EntityMeta.Owner.PARENT) {
            Long parentOwner = ownerUserId(e);
            if (parentOwner == null || (!parentOwner.equals(user.id()) && !user.isAdmin()))
                throw ApiException.forbidden("Vous n'êtes pas propriétaire de l'élément parent.");
        }
        for (CrudHook<E> h : hooks) h.beforeUpdate(e, user);
        e = repo().save(e);
        auditIfAdminOnOthers(e, user, "UPDATE", null);
        return toResponse(e, true);
    }

    @Transactional
    public void delete(Long id, AuthUser user) {
        requireUser(user);
        E e = load(id);
        authorizeWrite(e, user);
        for (CrudHook<E> h : hooks) h.beforeDelete(e, user);
        auditIfAdminOnOthers(e, user, "DELETE", null);
        repo().delete(e);
    }

    @Transactional
    public P changeStatus(Long id, String value, AuthUser user) {
        requireUser(user);
        if (!meta.hasStatus()) throw ApiException.badRequest("Cette ressource n'a pas de statut.");
        E e = load(id);
        boolean admin = user.isAdmin();
        boolean owner = isOwner(e, user);
        if (!admin && !owner) throw ApiException.notFound(meta.name());
        if (meta.adminWrite() && !admin) throw ApiException.forbidden("Réservé aux administrateurs.");
        String old = statusOf(e);
        if (!admin) {
            if (!meta.ownerStatuses().contains(value)) throw ApiException.forbidden("Changement de statut non autorisé.");
            if ("SUSPENDED".equals(old)) throw ApiException.forbidden("Ce contenu est suspendu par la modération.");
        }
        try {
            applyStatus(e, value);
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Statut invalide.");
        }
        for (CrudHook<E> h : hooks) h.onStatusChange(e, old, value, user);
        e = repo().save(e);
        auditIfAdminOnOthers(e, user, "STATUS_" + value, "ancien statut : " + old);
        return toResponse(e, true);
    }

    // ------------------------------------------------------------ internes
    private E load(Long id) {
        return repo().findById(id).orElseThrow(() -> ApiException.notFound(meta.name()));
    }

    protected static void requireUser(AuthUser user) {
        if (user == null) throw ApiException.unauthorized("Authentification requise.");
    }

    private boolean isOwner(E e, AuthUser user) {
        if (user == null || meta.ownerMode() == EntityMeta.Owner.NONE) return false;
        Long o = ownerUserId(e);
        return o != null && o.equals(user.id());
    }

    private boolean isOwnerOrAdmin(E e, AuthUser user) {
        return user != null && (user.isAdmin() || isOwner(e, user));
    }

    private void authorizeWrite(E e, AuthUser user) {
        if (meta.adminWrite()) {
            if (!user.isAdmin()) throw ApiException.forbidden("Réservé aux administrateurs.");
            return;
        }
        if (!isOwnerOrAdmin(e, user)) throw ApiException.notFound(meta.name());
    }

    private void auditIfAdminOnOthers(E e, AuthUser user, String action, String detail) {
        if (user.isAdmin() && (meta.adminWrite() || !isOwner(e, user))) {
            audit.log(user.id(), action, meta.name(), e.getId(), detail);
        }
    }

    private boolean isPubliclyVisible(E e) {
        if (!meta.publicStatuses().isEmpty()) {
            String s = statusOf(e);
            if (s == null || !meta.publicStatuses().contains(s)) return false;
        }
        return publicActive(e);
    }

    /** Pour les entités à champ « actif » (profils), surchargé via le service généré si nécessaire. */
    protected boolean publicActive(E e) {
        if (meta.publicActiveField() == null) return true;
        try {
            Object v = e.getClass().getMethod("get" + Character.toUpperCase(meta.publicActiveField().charAt(0))
                    + meta.publicActiveField().substring(1)).invoke(e);
            return Boolean.TRUE.equals(v);
        } catch (ReflectiveOperationException ex) {
            return false;
        }
    }

    private Specification<E> publicVisibility() {
        return (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (!meta.publicStatuses().isEmpty()) {
                Class<?> st = root.get("status").getJavaType();
                List<Predicate> any = new ArrayList<>();
                for (String s : meta.publicStatuses()) any.add(cb.equal(root.get("status"), convert(st, s)));
                ps.add(cb.or(any.toArray(new Predicate[0])));
            }
            if (meta.publicActiveField() != null) ps.add(cb.isTrue(root.get(meta.publicActiveField())));
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    private Specification<E> ownedBy(Long userId) {
        return (root, cq, cb) -> {
            String f = ownerField();
            if (f == null) return cb.disjunction();
            Long v = ownedValue(userId);
            return v == null ? cb.disjunction() : cb.equal(root.get(f), v);
        };
    }

    private PageResponse<P> page(Specification<E> spec, Map<String, String> params, AuthUser user) {
        Pageable pageable = pageable(params);
        Page<E> page = specRepo().findAll(spec, pageable);
        boolean admin = user != null && user.isAdmin();
        return PageResponse.of(page, e -> toResponse(e, admin || isOwner(e, user)));
    }

    private Pageable pageable(Map<String, String> params) {
        int page = Math.max(0, parseInt(params.get("page"), 0));
        int size = Math.min(meta.maxPage(), Math.max(1, parseInt(params.get("size"), 20)));
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        String s = params.get("sort");
        if (s != null && !s.isBlank()) {
            String[] parts = s.split(",");
            String field = parts[0].trim();
            if (!meta.sortable().contains(field)) throw ApiException.badRequest("Tri non supporté.");
            Sort.Direction dir = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim()) ? Sort.Direction.ASC : Sort.Direction.DESC;
            sort = Sort.by(dir, field).and(Sort.by(Sort.Direction.DESC, "id"));
        }
        return PageRequest.of(page, size, sort);
    }

    private static int parseInt(String v, int def) {
        if (v == null || v.isBlank()) return def;
        try { return Integer.parseInt(v.trim()); } catch (NumberFormatException e) { throw ApiException.badRequest("Paramètre numérique invalide."); }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Specification<E> filters(Map<String, String> p) {
        return (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            for (String f : meta.eq()) {
                String v = p.get(f);
                if (v != null && !v.isBlank()) ps.add(cb.equal(root.get(f), convert(root.get(f).getJavaType(), v)));
            }
            for (String f : meta.range()) {
                String min = p.get(f + "Min");
                String max = p.get(f + "Max");
                Class<?> t = root.get(f).getJavaType();
                if (min != null && !min.isBlank()) ps.add(cb.greaterThanOrEqualTo(root.<Comparable>get(f), (Comparable) convert(t, min)));
                if (max != null && !max.isBlank()) ps.add(cb.lessThanOrEqualTo(root.<Comparable>get(f), (Comparable) convert(t, max)));
            }
            String q = p.get("q");
            if (q != null && !q.isBlank() && !meta.like().isEmpty()) {
                String pat = "%" + q.trim().toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                List<Predicate> ors = new ArrayList<>();
                for (String f : meta.like()) {
                    Expression<String> ex = root.get(f);
                    ors.add(cb.like(cb.lower(ex), pat, '\\'));
                }
                ps.add(cb.or(ors.toArray(new Predicate[0])));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object convert(Class<?> t, String v) {
        try {
            v = v.trim();
            if (t == String.class) return v;
            if (t == Long.class || t == long.class) return Long.valueOf(v);
            if (t == Integer.class || t == int.class) return Integer.valueOf(v);
            if (t == BigDecimal.class) return new BigDecimal(v);
            if (t == Boolean.class || t == boolean.class) return Boolean.valueOf(v);
            if (t == LocalDate.class) return LocalDate.parse(v);
            if (t == LocalDateTime.class) return LocalDateTime.parse(v);
            if (t.isEnum()) return Enum.valueOf((Class<Enum>) t, v);
        } catch (RuntimeException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Valeur de filtre invalide.");
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Filtre non supporté.");
    }
}
