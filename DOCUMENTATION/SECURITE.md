# Sécurité — ce qui est implémenté, et ce qui ne l'est pas

## Implémenté (code présent ; **non exécuté** faute d'environnement, voir rapport)
- **Mots de passe** : BCrypt (coût 11), politique (10+ caractères, minuscule, majuscule, chiffre, spécial, pas l'e-mail). Messages d'erreur génériques à la connexion.
- **Verrouillage** : 5 échecs → compte verrouillé 15 min (paramétrable en base).
- **Jetons** : accès JWT 15 min, revalidé à chaque requête contre la session et l'utilisateur en base (une session révoquée ou un compte suspendu est refusé immédiatement). Rafraîchissement : jeton opaque aléatoire, stocké **haché (SHA-256)**, cookie `offeria_rt` HttpOnly + SameSite=Strict (chemin `/api/auth`), rotation à chaque usage, détection de réutilisation (tolérance 10 s pour les onglets simultanés).
- **CSRF** : API par jeton Bearer (CSRF désactivé) ; les routes à cookie exigent l'en-tête `X-Requested-With: OFFERIA` et un contrôle `Origin`.
- **2FA TOTP** : secret chiffré AES-GCM en base, codes de secours hachés (BCrypt) et à usage unique. Algorithme vérifié contre les vecteurs RFC 6238.
- **Sessions** : liste, révocation d'une session ou de toutes les autres, notification de nouvel appareil / connexion inhabituelle.
- **Limitation de débit** : 240 requêtes/min en général, 12/min sur `/api/auth` (en mémoire, par IP ; adapté à une seule instance).
- **En-têtes** : CSP, X-Content-Type-Options, X-Frame-Options/frame-ancestors, Referrer-Policy… ; CORS limité aux origines configurées.
- **Accès** : routes `/api/admin/**` réservées au rôle ADMIN ; propriété vérifiée côté serveur pour chaque ressource ; conversations visibles uniquement par leurs deux participants ; blocage d'utilisateurs ; actions admin journalisées.
- **Fichiers** : types autorisés (JPEG/PNG ; PDF privé seulement), taille ≤ 5 Mo, nom stocké aléatoire, contrôle de dimensions (anti-« decompression bomb »), documents privés non servis publiquement.
- **RGPD** : consentements, export JSON des données, demande de suppression avec délai de grâce puis anonymisation.
- **Journalisation** : événements de sécurité en base ; pas de mots de passe, jetons ni secrets dans les réponses ou les logs.

## Non fourni (limites assumées)
- **Aucun antivirus** : les fichiers ne sont pas analysés contre les logiciels malveillants (seuls type, taille et dimensions sont vérifiés).
- **Aucun fournisseur SMS** : la vérification par téléphone répond `503 SMS_NOT_CONFIGURED`. Aucune simulation de SMS.
- **Aucun paiement réel** : `DemoPaymentProvider` enregistre des paiements marqués « démo ». Aucune banque/passerelle n'est connectée.
- **Aucune « IA »** : la recherche est du SQL classique (mots-clés, filtres, compétences).
- **Limiteur de débit en mémoire** : pas partagé entre plusieurs instances.
- **Secrets de développement** dans `application-local.properties` : à remplacer par des variables d'environnement pour tout usage réel, avec HTTPS.
- Pas de test d'intrusion ni d'audit externe.

## Actuator et secrets (audit du 24 novembre 2026)
- `/actuator/health` et `/actuator/health/**` : publics, statut seul. Tout autre endpoint `/actuator/**` et les détails du Health : rôle ADMIN. Règle explicite avant `anyRequest().denyAll()` : un chemin Actuator non déclaré renvoyait sinon **401** (refus d'un anonyme).
- Aucun secret dans le code livré : `OFFERIA_JWT_SECRET` et `OFFERIA_CRYPTO_KEY` sont obligatoires (l'application refuse de démarrer sans) ; les scripts les génèrent aléatoirement dans `SCRIPTS/.secrets-local.json` (exclu du dépôt).
- Spring Security n'est pas désactivé ; les règles d'autorisation existantes sont inchangées.
