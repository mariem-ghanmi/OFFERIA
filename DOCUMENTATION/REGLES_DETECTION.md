# Règles de détection d'activités suspectes

Principe : **aucun blocage automatique**. Chaque règle crée une alerte (`suspicious_activities`, statut OPEN) et notifie les administrateurs, qui décident (Confirmer / Écarter) dans *Administration → Activités suspectes*. Une même règle n'est pas répétée pour le même utilisateur tant qu'une alerte récente reste ouverte.

| Code | Déclencheur | Seuil (paramètre) | Score |
|---|---|---|---|
| `LOGIN_FAILURES` | échecs de connexion consécutifs sur un compte | 5 (`security.max-failed-logins`) | 3 |
| `IP_LOGIN_FAILURES` | échecs de connexion depuis une même IP en 15 min | 20 (`security.ip-failure-threshold`) | 2 |
| `REFRESH_TOKEN_REUSE` | réutilisation d'un Refresh Token déjà consommé (hors tolérance de 10 s) | — | 3 |
| `MANY_ACTIVE_SESSIONS` | trop de sessions actives simultanées | 10 (`security.max-active-sessions`) | 1 |
| `LISTING_BURST` | annonces créées en 1 heure | 10 (`security.listing-burst`) | 2 |
| `MULTIPLE_REPORTS` | signalements de personnes distinctes sur un même contenu en 7 jours | 3 (`security.reports-threshold`) | 2 |

Les seuils se modifient dans *Administration → Paramètres*. Les connexions depuis un nouvel appareil ou un contexte inhabituel génèrent une notification à l'utilisateur et un événement de sécurité (sans alerte admin).

Limites : règles simples à seuils fixes, sans apprentissage ; faux positifs possibles (d'où la décision humaine).
