# Dépendances et licences

Toutes sont téléchargées depuis les dépôts officiels (Maven Central, npm). Aucune n'est vendue ni sous licence propriétaire. **Vérification des licences faite de mémoire, sans accès réseau : à recontrôler avant toute diffusion commerciale.**

## Back-End (Maven)
| Bibliothèque | Version | Licence |
|---|---|---|
| Spring Boot (web, data-jpa, security, validation, actuator, mail) | 3.3.5 | Apache 2.0 |
| Hibernate ORM (via data-jpa) | 6.5.x | LGPL 2.1 |
| Flyway Community (core + flyway-database-postgresql) | 10.x (géré par Boot) | Apache 2.0 |
| PostgreSQL JDBC Driver (`org.postgresql:postgresql`) | géré par Boot | BSD-2-Clause |
| jjwt | 0.12.6 | Apache 2.0 |
| springdoc-openapi | 2.6.0 | Apache 2.0 |
| ZXing (core, javase) | 3.5.3 | Apache 2.0 |
| JUnit 5 / Spring Test (tests) | géré par Boot | EPL 2.0 / Apache 2.0 |

## Front-End (npm)
Angular 18 (MIT), RxJS (Apache 2.0), zone.js (MIT), tslib (0BSD), TypeScript (Apache 2.0). Aucune police ni ressource distante : tout est local.

## Outils externes (installés par l'utilisateur)
JDK 21 Temurin (GPLv2 + Classpath Exception), Apache Maven (Apache 2.0), Node.js (MIT), PostgreSQL 14–17 (licence PostgreSQL, de type BSD). XAMPP/MySQL n'est requis que pour migrer d'anciennes données (voir MIGRATION_POSTGRESQL.md).
