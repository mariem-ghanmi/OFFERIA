import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { IconComponent } from '../../shared/icons';

@Component({
  standalone: true, imports: [RouterLink, IconComponent],
  template: `
  <section class="page-hero">
    <span class="eyebrow on-dark"><app-icon name="briefcase" [size]="15" /> OFFERIA PRO</span>
    <h1>Votre savoir-faire mérite une vitrine professionnelle</h1>
    <p>Un profil public, un portfolio, des réservations et un QR Code personnel pour présenter votre activité et gérer vos clients depuis un seul espace.</p>
    <div class="hero-cta">
      <a class="btn lg" [routerLink]="auth.isAuth() ? '/pro/profile' : '/register'">Créer mon profil pro</a>
      <a class="btn ghost-light lg" routerLink="/pros">Voir des professionnels</a>
    </div>
  </section>
  <div class="grid cards pro-features">
    <div class="card feature"><span class="cat-ico"><app-icon name="user" [size]="26" /></span><h3>Profil public</h3><p>Présentation, compétences, zone d'intervention et badge de vérification attribué par l'équipe OFFERIA après contrôle.</p></div>
    <div class="card feature"><span class="cat-ico"><app-icon name="image" [size]="26" /></span><h3>Portfolio et Avant/Après</h3><p>Publiez vos réalisations avec plusieurs photos et comparez l'état initial et le résultat.</p></div>
    <div class="card feature"><span class="cat-ico"><app-icon name="calendar" [size]="26" /></span><h3>Réservations</h3><p>Définissez vos disponibilités ; les chevauchements sont refusés côté serveur.</p></div>
    <div class="card feature"><span class="cat-ico"><app-icon name="box" [size]="26" /></span><h3>Stock, ventes, dépenses</h3><p>Mini-comptabilité et gestion du stock avec alertes (estimations non certifiées).</p></div>
    <div class="card feature"><span class="cat-ico"><app-icon name="qr" [size]="26" /></span><h3>QR Code personnel</h3><p>Un QR Code qui renvoie uniquement vers votre profil public OFFERIA, à télécharger, imprimer ou partager.</p></div>
    <div class="card feature"><span class="cat-ico"><app-icon name="star" [size]="26" /></span><h3>Avis vérifiés</h3><p>Seules les opérations réellement terminées peuvent donner lieu à un avis.</p></div>
  </div>`
})
export class ProLandingPage { auth = inject(AuthService); }
