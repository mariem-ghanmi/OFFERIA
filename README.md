# OFFERIA — Marketplace tunisienne

OFFERIA réunit produits neufs et d'occasion, services, demandes « Je cherche… », échanges, dons, professionnels (profil public, portfolio, Avant/Après, QR), réservations, favoris, notifications, messagerie, fidélité et administration. Tous les montants sont en TND.

> **À lire avant tout : `DOCUMENTATION/RAPPORT_DE_LIVRAISON.md`.** Il liste honnêtement ce qui a été exécuté et ce qui ne l'a **pas** été. L'environnement de création n'avait pas d'accès à Internet : le Back-End n'a jamais été compilé avec Maven, ni le Front-End avec `ng build`. Les migrations SQL, elles, ont été exécutées sur un vrai PostgreSQL 16.

Ce guide s'adresse à un utilisateur **Windows débutant**. Les commandes se tapent dans **PowerShell** (menu Démarrer → tapez « PowerShell »). Dézippez d'abord l'archive (par exemple dans `C:\OFFERIA`) : ne lancez rien depuis l'intérieur du zip.

---

## 1. Architecture

```
Navigateur (Angular 18, http://localhost:4200)
   └─ API REST JSON ─ Spring Boot 3.3 / Java 21 (http://localhost:8081/api, JWT + cookie de rafraîchissement HttpOnly)
         └─ JPA/Hibernate + Flyway ─ PostgreSQL 16 (base `offeriadb`, utilisateur `offeria_user`)
```

```
OFFERIA/
  BACKEND/         Spring Boot (code, migrations Flyway dans src/main/resources/db/migration, .env.example)
  FRONTEND/        Angular (design system dans src/styles.css, composants partagés dans src/app/shared)
  DATABASE/        Copies des scripts SQL PostgreSQL (V1 schéma, V2 données de référence) + mysql-original/ (anciennes versions MySQL)
  DOCUMENTATION/   Architecture, modèle de données, contrat d'API, sécurité, migration PostgreSQL, design, dépendances, rapport
  SCRIPTS/         Scripts PowerShell (vérification, base, démarrage, sauvegarde, migration des données)
  README.md
```

## 2. Logiciels requis

| Logiciel | Version | Lien |
|---|---|---|
| JDK (Temurin) | 21 | https://adoptium.net |
| Apache Maven | 3.9+ | https://maven.apache.org/download.cgi |
| Node.js (avec npm) | LTS 18.19+ / 20 / 22 | https://nodejs.org |
| PostgreSQL | 14 à 17 (testé : 16) | https://www.postgresql.org/download/windows/ |

Internet n'est nécessaire qu'une fois, pour télécharger les dépendances Maven et npm. Pas de Docker, pas de cloud.

**Java** : installez le `.msi` Temurin 21 en cochant « Set JAVA_HOME » et « Add to PATH », puis `java -version`.
**Maven** : décompressez le zip dans `C:\maven`, ajoutez `C:\maven\apache-maven-3.9.x\bin` à la variable `Path`, puis `mvn -v`.
**Node.js** : installez la version LTS puis `node -v` et `npm -v`.

## 3. Installer PostgreSQL

1. Lancez l'installeur EDB (lien ci-dessus) avec les options par défaut (serveur PostgreSQL, pgAdmin, Command Line Tools).
2. À l'étape « Password », choisissez le mot de passe du super-utilisateur **`postgres`** et **notez-le**. Gardez le port **5432**.
3. Vérifiez que le service tourne (Win+R → `services.msc` → « postgresql-x64-16 » : *En cours d'exécution*).

## 4. Créer la base de données

```powershell
cd C:\OFFERIA\SCRIPTS
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\00-verifier-prerequis.ps1
.\01-creer-base.ps1
```

- `Set-ExecutionPolicy -Scope Process` autorise les scripts **dans cette fenêtre seulement**.
- `00-verifier-prerequis.ps1` contrôle Java, Maven, Node, PostgreSQL et les ports.
- `01-creer-base.ps1` demande le mot de passe de `postgres`, puis **un nouveau mot de passe pour `offeria_user`** (il n'est écrit dans aucun fichier du projet), et crée la base **`offeriadb`** (UTF-8). Il peut être relancé sans danger.

Équivalent manuel (SQL, dans `psql` ou pgAdmin, en tant que `postgres`) :

```sql
CREATE ROLE offeria_user WITH LOGIN PASSWORD 'choisissez-un-mot-de-passe';
CREATE DATABASE offeriadb OWNER offeria_user ENCODING 'UTF8' TEMPLATE template0;
\c offeriadb
GRANT ALL ON SCHEMA public TO offeria_user;
```

## 5. Configuration (variables d'environnement)

Aucun mot de passe n'est écrit dans le code. Le Back-End lit :

| Variable | Rôle | Défaut local |
|---|---|---|
| `OFFERIA_DB_URL` | URL JDBC | `jdbc:postgresql://localhost:5432/offeriadb` |
| `OFFERIA_DB_USER` | utilisateur SQL | `offeria_user` |
| `OFFERIA_DB_PASSWORD` | mot de passe SQL | **aucun : obligatoire** |
| `OFFERIA_JWT_SECRET`, `OFFERIA_CRYPTO_KEY` | secrets (≥ 32 caractères / 32 octets en Base64) | **aucun : obligatoires** (générés par les scripts, voir ci-dessous) |
| `OFFERIA_PORT` | port du Back-End | `8081` |
| `OFFERIA_HEALTH_MAIL` | `true` seulement si un SMTP est configuré (contrôle e-mail du Health) | `false` |
| `OFFERIA_DEMO_DATA` | `true` charge les 10 comptes et tout le contenu de démonstration (39 produits, 26 services, images…) | `true` en local |
| `OFFERIA_DEMO_ADMIN_PASSWORD` | mot de passe du compte administrateur de démo | `Admin#Offeria2026` |
| `OFFERIA_DEMO_PASSWORD` | mot de passe des 9 autres comptes de démo | `Demo#Offeria2026` |
| `OFFERIA_ALLOWED_ORIGINS`, `OFFERIA_FRONTEND_URL`, `OFFERIA_COOKIE_SECURE`, `OFFERIA_UPLOAD_DIR` | CORS, liens, cookies, fichiers | voir `BACKEND/.env.example` |

`BACKEND/.env.example` liste tout, sans identifiant réel. Les scripts PowerShell définissent ces variables pour vous (`$env:OFFERIA_DB_PASSWORD` est demandé en saisie masquée si absent). **Pour un usage réel** : vos propres secrets, `OFFERIA_DEMO_DATA=false`, `OFFERIA_COOKIE_SECURE=true` (HTTPS).

## 6. Installer et démarrer le Back-End

```powershell
.\02-installer-dependances.ps1     # télécharge Maven + npm (plusieurs minutes la première fois)
.\03-demarrer-backend.ps1          # demande le mot de passe de offeria_user, puis lance Spring Boot
```

Laissez la fenêtre ouverte et attendez **« Started OfferiaApplication »**. Au premier lancement, **Flyway crée les tables** (63 tables) et charge les données de référence (24 gouvernorats, villes, catégories, niveaux de fidélité…). API : http://localhost:8081 — Swagger : http://localhost:8081/swagger-ui.html.

**Lancement manuel du Back-End (sans les scripts)**, dans PowerShell, à partir du dossier sans accent où se trouve le projet :

```powershell
cd C:\OFFERIA\BACKEND
$env:OFFERIA_DB_PASSWORD = "mot-de-passe-de-offeria_user"
$env:OFFERIA_JWT_SECRET  = [Convert]::ToBase64String((1..48 | % { Get-Random -Max 256 }) -as [byte[]])
$env:OFFERIA_CRYPTO_KEY  = [Convert]::ToBase64String((1..32 | % { Get-Random -Max 256 }) -as [byte[]])
mvn spring-boot:run
```
Pour garder les mêmes secrets d'un lancement à l'autre, utilisez plutôt `SCRIPTS\03-demarrer-backend.ps1`, qui les génère une fois dans `SCRIPTS\.secrets-local.json` (ne partagez pas ce fichier). Changer la clé de chiffrement rend illisibles les secrets 2FA déjà enregistrés.

**Santé et supervision**

- `GET http://localhost:8081/actuator/health` est public et ne renvoie que `{"status":"UP"}` (ou `DOWN`).
- Les détails (base de données, espace disque) et `/actuator/info` exigent un jeton d'**administrateur** (`Authorization: Bearer ...`).
- Le contrôle de santé e-mail est désactivé par défaut : sans serveur SMTP, il ferait passer tout le Health à `DOWN`.
- `SCRIPTS\verifier-sante.ps1` (Back-End démarré) teste la santé, une route publique, une route privée avec et sans jeton, et la connexion JWT.

## 7. Installer et démarrer le Front-End

Dans une **seconde** fenêtre PowerShell :

```powershell
cd C:\OFFERIA\SCRIPTS
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\04-demarrer-frontend.ps1
```

Ouvrez **http://localhost:4200**. (`.\demarrer-tout.ps1` ouvre les deux fenêtres.) `FRONTEND\src\environments\environment.ts` pointe déjà vers `http://localhost:8081/api`.

### Comptes de démonstration (usage local uniquement)

Avec `OFFERIA_DEMO_DATA=true` (valeur par défaut des scripts), le Back-End crée **au premier démarrage** les comptes ci-dessous, avec des mots de passe **fixes et connus**, puis charge tout le contenu de démonstration. Les mots de passe sont lus dans les variables d'environnement **avant** la création des comptes et sont stockés **hachés (BCrypt)**, jamais en clair.

| Compte | E-mail | Mot de passe | Rôle technique | Ce qu'il permet |
|---|---|---|---|---|
| **Administrateur** | `admin@offeria.tn` | `Admin#Offeria2026` | `ADMIN` (+ `USER`) | Tableau de bord Admin : utilisateurs, annonces, catégories, signalements, vérifications, statistiques ; toutes les fonctions d'un membre |
| **Client** | `client@offeria.tn` | `Demo#Offeria2026` | `USER` | Favoris, messages, réservations, avis, demandes « Je cherche… », dons, fidélité |
| **Vendeur** | `vendeur@offeria.tn` | `Demo#Offeria2026` | `USER` | Publier et gérer des produits, répondre aux demandes, messagerie |
| **Prestataire de services** | `prestataire@offeria.tn` | `Demo#Offeria2026` | `USER` | Publier des services, envoyer des offres, recevoir des réservations |
| **Professionnel** | `pro@offeria.tn` | `Demo#Offeria2026` | `USER` + badge professionnel vérifié | Espace pro : profil public, QR code, réservations, ventes, dépenses, stock, avis, statistiques |

Autres comptes de démonstration (même mot de passe `Demo#Offeria2026`) : `tech@offeria.tn` (boutique informatique pro, Sfax), `maison@offeria.tn` (meubles et électroménager), `studio@offeria.tn` (photographe pro), `cours@offeria.tn` (enseignante pro), `sarra@offeria.tn` (mode et services).

> Le projet ne distingue techniquement que deux rôles, `USER` et `ADMIN`. « Client », « vendeur », « prestataire » et « professionnel » se différencient par l'activité du compte (annonces publiées, profil professionnel vérifié), comme dans l'application existante.

**Choisir vos propres mots de passe** (avant le premier démarrage, dans la fenêtre PowerShell du Back-End) :

```powershell
$env:OFFERIA_DEMO_ADMIN_PASSWORD = 'MonMotDePasseAdmin#2026'
$env:OFFERIA_DEMO_PASSWORD       = 'MonMotDePasseDemo#2026'
.\03-demarrer-backend.ps1
```
(8 caractères minimum.) Si les comptes de démo existent déjà, leur mot de passe est **resynchronisé** avec ces variables à chaque démarrage : c'est ce qui permet de se reconnecter même si une ancienne base contenait d'autres identifiants.

**Contenu chargé** : 39 produits (neufs et occasion, TND, galerie photo), 26 services, 11 demandes « Je cherche… » et 7 offres, 6 dons, 5 échanges, 4 profils professionnels (projets, avant/après, disponibilités, QR), ventes, dépenses et mouvements de stock, 13 réservations, 16 avis notés, favoris, 6 conversations, notifications, points de fidélité, signalements et vérifications pour l'espace Admin. Les 100+ illustrations sont dans `BACKEND\src\main\resources\demo\images` et sont copiées dans `uploads\public` au démarrage.

### Photos de démonstration : illustrations, pas photographies

**Important :** l'environnement où ce projet a été préparé n'avait **aucun accès Internet** ; il a donc été impossible de télécharger de vraies photographies. Les 102 images fournies sont des **illustrations originales locales** (JPEG, une par annonce, sans lien externe), pas des photos réelles. Pour obtenir de vraies photos :

1. Ouvrez `DOCUMENTATION\PHOTOS_DEMO_CORRESPONDANCE.csv` (fichier → contenu → mot-clé de recherche).
2. Téléchargez des photos libres de droits (Unsplash, Pexels, Wikimedia Commons…) et nommez-les comme dans la colonne `fichier` (ex. `demo-p01.jpg`) dans un dossier, par exemple `C:\MesPhotos`.
3. Lancez : `.\remplacer-photos-demo.ps1 -Dossier "C:\MesPhotos"` (depuis le dossier `SCRIPTS`). Les images sont converties en JPEG et remplacent les illustrations, sans toucher à la base ; vous pouvez ne remplacer qu'une partie des images.

**Relances** : le chargement n'a lieu qu'une fois (repère : image `demo-p01.jpg`) ; redémarrer le Back-End ne crée aucun doublon et ne supprime jamais de données. **Ne jamais activer en production** (`OFFERIA_DEMO_DATA=false`).

## 8. Migration des données MySQL → PostgreSQL

Pour **un projet neuf**, rien à faire : Flyway crée tout. Si vous avez déjà des données dans l'ancienne base MySQL/MariaDB (XAMPP) :

1. **Sauvegardez MySQL** (le script ne la modifie jamais, mais prenez une copie) : `C:\xampp\mysql\bin\mysqldump.exe -u root -p --default-character-set=utf8mb4 offeriadb > sauvegarde_mysql.sql`
2. Créez la base PostgreSQL (§4), **démarrez le Back-End une fois** (il crée les tables), puis arrêtez-le (Ctrl+C).
3. Démarrez MySQL dans XAMPP et lancez :
   ```powershell
   .\migrer-donnees-mysql-vers-postgresql.ps1
   ```
   Le script exporte chaque table MySQL, la charge dans PostgreSQL (clés étrangères suspendues pendant le chargement), recale les compteurs d'identifiants et **compare le nombre de lignes de chaque table** : tout écart est signalé.
4. Redémarrez le Back-End et vérifiez le contenu dans l'application.

Détails, limites et méthode de vérification : `DOCUMENTATION/MIGRATION_POSTGRESQL.md`. Les anciens scripts MySQL sont conservés dans `DATABASE/mysql-original/`.

## 9. Tests

- **Tests unitaires Java** (JUnit : TOTP, AES-GCM, politique de mot de passe, numéros tunisiens) : `cd BACKEND` puis `mvn test`.
- **Build du Front-End** : `cd FRONTEND` puis `npm run build` (doit se terminer sans erreur).
- **Vérification de la base** (PostgreSQL démarré) : `psql -h localhost -U offeria_user -d offeriadb -c "\dt"` doit lister 63 tables + `flyway_schema_history` ; `SELECT version, success FROM flyway_schema_history;` doit montrer V1 et V2 avec `success = t`.
- **Parcours manuel** : connectez-vous avec les comptes de démonstration, publiez un produit, ajoutez-le en favori, envoyez un message, ouvrez l'espace admin.

Les contrôles réellement effectués avant livraison sont dans `DOCUMENTATION/RAPPORT_DE_LIVRAISON.md`.

## 10. Dépannage

| Message / symptôme | Solution |
|---|---|
| « l'exécution de scripts est désactivée » | `Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass` puis relancez. |
| `java`, `mvn`, `node` ou `psql` « n'est pas reconnu » | Rouvrez PowerShell après l'installation ; vérifiez le `Path`. Pour PostgreSQL, les scripts cherchent `C:\Program Files\PostgreSQL\<version>\bin` (sinon définissez `$env:PG_BIN`). |
| `password authentication failed for user "offeria_user"` | Mot de passe différent de celui de l'étape 01 : relancez `01-creer-base.ps1` (il remet le mot de passe) puis le Back-End. |
| `Connection refused` / `Connection to localhost:5432 refused` | Service PostgreSQL arrêté : `services.msc` → postgresql → Démarrer. |
| `FATAL: database "offeriadb" does not exist` | Lancez `01-creer-base.ps1`. |
| `permission denied for schema public` | Relancez `01-creer-base.ps1` (il accorde les droits sur le schéma `public`, requis par PostgreSQL 15+). |
| `/actuator/health` renvoie `DOWN` | Cause la plus probable : contrôle SMTP du starter e-mail (désactivé par défaut depuis cette version). Si vous l'activez (`OFFERIA_HEALTH_MAIL=true`), configurez un SMTP. Sinon, connectez-vous en admin et lisez `/actuator/health` avec le jeton pour voir le composant en échec. |
| `/actuator/health` renvoie 401 | Vous interrogez peut-être **un autre programme** : Oracle XE (`TNSLSNR`) occupe souvent le port 8080 et répond 401. OFFERIA utilise maintenant **8081**. Vérifiez : `Get-NetTCPConnection -LocalPort 8081 -State Listen`. |
| `ClassNotFoundException: com.offeria.OfferiaApplication` | Chemin du projet contenant un accent ou un espace (ex. `ProjetIntegré`) : copiez le projet dans `C:\OFFERIA`. |
| `OFFERIA_JWT_SECRET doit contenir au moins 32 caractères` | Les secrets sont obligatoires : utilisez `03-demarrer-backend.ps1` ou le lancement manuel ci-dessus. |
| Port 5432 / 8081 / 4200 déjà utilisé | Fermez l'application ou l'ancienne fenêtre OFFERIA qui occupe le port. |
| `COMPILATION ERROR` Maven | Notez fichier et ligne : le code n'a pas pu être compilé par l'auteur (voir le rapport). |
| Flyway : « Validate failed » / « checksum » | Ne modifiez jamais une migration déjà appliquée. En développement : supprimez et recréez la base (`DROP DATABASE offeriadb;` puis `01-creer-base.ps1`). |
| Page blanche / erreur CORS | Back-End arrêté, ou URL différente de `http://localhost:4200`. |
| « Trop de requêtes » (429) | Attendez une minute (limitation de débit). |
| `npm install` échoue | Vérifiez Internet et la version de Node (18.19+). |

## 11. Sauvegarde et restauration

```powershell
.\sauvegarder-base.ps1                                   # pg_dump → SAUVEGARDES\offeriadb_AAAAMMJJ_HHMMSS.sql
.\restaurer-base.ps1 -Fichier "..\SAUVEGARDES\offeriadb_20261122_120000.sql"   # arrêtez d'abord le Back-End
.\sauvegarder-fichiers.ps1                               # archive BACKEND\uploads
```

## 12. Interface

Identité : Midnight Navy `#18293A`, Terracotta `#E07A4B`, blanc, gris clair `#F8FAFC`. Barre de navigation blanche compacte, page d'accueil en 9 sections alimentées par l'API (états vides utiles, aucune donnée fictive), cartes d'annonces uniques, tableaux de bord, tables adaptatives et navigation mobile. Voir `DOCUMENTATION/DESIGN_SYSTEM.md`.

Documentation technique : `ARCHITECTURE.md`, `MODELE_DE_DONNEES.md`, `CONTRAT_API.md`, `SECURITE.md`, `REGLES_DETECTION.md`, `DEPENDANCES.md`, `MIGRATION_POSTGRESQL.md`, `DESIGN_SYSTEM.md`, `RAPPORT_DE_LIVRAISON.md`.
