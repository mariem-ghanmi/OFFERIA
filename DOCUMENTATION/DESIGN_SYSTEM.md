# Design system OFFERIA

Fichier unique : `FRONTEND/src/styles.css` (variables CSS en tête). Aucune police, image ni bibliothèque distante ; icônes SVG intégrées (`src/app/shared/icons.ts`).

## Palette
| Rôle | Couleur |
|---|---|
| Midnight Navy (marque, titres, pied de page, éléments sélectionnés) | `#18293A` |
| Terracotta (actions principales, états actifs, badges importants) | `#E07A4B` |
| Blanc (barre de navigation, cartes, formulaires) | `#FFFFFF` |
| Gris clair (fond des pages, sections secondaires) | `#F8FAFC` |
| Appui : terracotta foncé / navy doux / bleu-gris pâle / bordure / texte secondaire / texte | `#B95735` / `#263C52` / `#EAF0F5` / `#E2E8F0` / `#64748B` / `#263445` |

Accessibilité : le texte des boutons terracotta est navy (contraste ≈ 5:1, le blanc sur `#E07A4B` n'atteint que ≈ 3:1) ; le texte terracotta sur fond clair utilise `#B95735` (≈ 4,7:1). Les états succès/erreur n'introduisent aucune couleur hors palette (teintes navy et terracotta). Focus visible sur tous les contrôles, `prefers-reduced-motion` respecté.

## Composants
Boutons (`.btn`, `.secondary`/`.ghost`, `.danger`, `.sm`, `.lg`), champs (`.fld`, états focus/erreur), barres de recherche (`.search`, `.hero-search`), cartes (`.card`, carte d'annonce `app-listing-card` : produit, service, demande, échange, don), navigation (barre blanche, menu « Plus », menu compte, tiroir mobile, menu latéral des espaces), menus déroulants (`.dd`), fenêtres (`.modal`), badges (`.badge-pill`, `.pill`), onglets (`.tabs`), filtres (`.filters-box`, repliable sur mobile), pagination, alertes, tableaux (`.tbl`, transformés en fiches sous 640 px), états vides (`app-empty`) et de chargement (`.spinner`, `app-skeleton-grid`).

## Responsive
Points de rupture : 1100 px (barre compacte + tiroir), 900 px (colonnes empilées, filtres repliables, menu latéral en tiroir), 640 px (grilles 2 colonnes, tableaux en fiches), 420 px (1 colonne).

## Page d'accueil
Hero scindé (texte, recherche, CTA / illustration SVG), catégories (icônes), à la une, derniers produits, services, demandes, échanges et dons, professionnels, bannière OFFERIA PRO, pied de page complet. Toutes les sections lisent l'API ; sans données, un état vide explique quoi faire. « À la une » n'apparaît que s'il y a au moins deux produits déjà consultés (aucune donnée inventée).
