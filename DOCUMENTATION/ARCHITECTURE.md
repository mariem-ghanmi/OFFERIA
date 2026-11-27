# Architecture OFFERIA

## Vue d'ensemble
Navigateur (Angular, http://localhost:4200) → API REST JSON (Spring Boot, http://localhost:8081/api) → PostgreSQL 16 (`offeriadb`, utilisateur `offeria_user`). Fichiers téléversés : disque local (`BACKEND/uploads`).

## Back-End (`BACKEND/src/main/java/com/offeria`)
| Package | Contenu |
|---|---|
| `entity`, `enums`, `repository` | **Générés** par `DOCUMENTATION/generateur` à partir de `spec.py` (60 entités). Clés étrangères en colonnes `Long` (pas de relations JPA : lecture simple, pas de chargements implicites). |
| `service/gen`, `controller/gen`, `dto/gen` | CRUD générés (24 ressources : catégories, produits, services, demandes, profils pro, portfolio, stock…), tous basés sur `CrudSupport`. |
| `service` | Règles métier écrites à la main : `AuthService`, `TwoFactorService`, `SessionService`, `ReservationService`, `InventoryService`, `SaleService`, `OfferService`, `ReviewService`, `LoyaltyService`, `QuoteService`, `CircularService`, `MessagingService`, `ModerationService`, `ReportService`, `PrivacyService`, `FileStorageService`, `ScheduledJobs`… |
| `service/hook` | Règles branchées sur le CRUD générique (profil pro unique + slug + QR automatique, publication = e-mail vérifié, ligne de stock, alerte de rafale de publication). |
| `controller` | Routes spécifiques (auth, compte, réservations, offres, avis, messagerie, notifications, favoris, signalements, vérifications, QR/profil public, recherche pro, stock/ventes/compta, fidélité, paiement démo, confidentialité, statistiques, administration). |
| `security`, `config` | JWT, filtres (limitation de débit, en-têtes), CORS, chargement des données de démonstration. |
| `db/migration` | `V1__schema.sql` (schéma complet) et `V2__reference_data.sql` (rôles, gouvernorats, villes, catégories, niveaux, paramètres, récompenses). |

### CRUD générique (`CrudSupport`)
Un seul code commun applique : propriété des ressources (modes NONE / DIRECT / PROFILE / PARENT), filtres déclarés (égalité, intervalles `champMin/champMax`, recherche `q`), tri en liste blanche, statuts publics vs propriétaire, changement de statut par PATCH, champs « création seule », accès administrateur (`?all=true`) journalisé, points d'extension (`CrudHook`).

### Concurrence et intégrité
- Réservations : verrou pessimiste sur le profil pro ; seules les réservations CONFIRMED bloquent un créneau.
- Stock : verrou pessimiste + `@Version` ; refus d'un stock négatif ; mouvement idempotent par `refCode`.
- Fidélité : unicité `(source, type)` en base, plafond quotidien, verrou sur le compte.
- Avis : unicité `(auteur, type d'opération, opération)` ; avis lié à une opération terminée.

## Front-End (`FRONTEND/src/app`)
Composants standalone, routes à chargement différé, gardes (connexion, rôle admin), intercepteurs (jeton, rafraîchissement, erreurs), pages CRUD pilotées par `core/models/entity-meta.ts` (généré) et mises en page public / compte / pro / admin. Le jeton d'accès reste en mémoire ; le rafraîchissement passe par un cookie HttpOnly.

## Générateur
`DOCUMENTATION/generateur/` : `python generate.py <dossier OFFERIA>` régénère les fichiers marqués « GÉNÉRÉ » sans rien supprimer. Les fichiers écrits à la main ne sont jamais touchés. Utile uniquement pour faire évoluer le modèle ; non nécessaire pour exécuter l'application.
