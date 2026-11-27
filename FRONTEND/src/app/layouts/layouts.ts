import { Component, HostListener, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { filter } from 'rxjs';
import { AuthService } from '../core/services/auth.service';
import { Api } from '../core/services/api.service';
import { IconComponent } from '../shared/icons';

@Component({
  selector: 'app-public-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, FormsModule, IconComponent],
  template: `
  <a class="skip" href="#contenu">Aller au contenu</a>
  <header class="topbar">
    <div class="wrap bar">
      <a routerLink="/" class="brand" aria-label="OFFERIA, accueil"><span class="logo">O</span><span class="brand-name">OFFERIA</span></a>
      <nav class="mainnav" [class.open]="menu()" aria-label="Navigation principale">
        <a routerLink="/products" routerLinkActive="on">Marketplace</a>
        <a routerLink="/services" routerLinkActive="on">Services</a>
        <a routerLink="/used" routerLinkActive="on">Occasions</a>
        <a routerLink="/donations" routerLinkActive="on">Dons</a>
        <a routerLink="/pros" routerLinkActive="on">Professionnels</a>
        <div class="dd desk-only">
          <button type="button" class="navlink" (click)="more.set(!more()); dd.set(false); $event.stopPropagation()" [attr.aria-expanded]="more()" aria-haspopup="menu">Plus <app-icon name="chevron" [size]="14" /></button>
          <div class="dd-menu left" *ngIf="more()" role="menu" (click)="more.set(false)">
            <a routerLink="/exchanges" role="menuitem"><app-icon name="exchange" [size]="16" /> Échanges</a>
            <a routerLink="/requests" role="menuitem"><app-icon name="chat" [size]="16" /> Je cherche…</a>
            <a routerLink="/offeria-pro" role="menuitem"><app-icon name="briefcase" [size]="16" /> OFFERIA PRO</a>
          </div>
        </div>
        <a class="mobile-only" routerLink="/exchanges" routerLinkActive="on">Échanges</a>
        <a class="mobile-only" routerLink="/requests" routerLinkActive="on">Je cherche…</a>
        <a class="mobile-only pro" routerLink="/offeria-pro" routerLinkActive="on">OFFERIA PRO</a>
        <div class="mobile-only drawer-acct">
          <ng-container *ngIf="auth.isAuth(); else gst">
            <a routerLink="/account">Mon espace</a>
            <a *ngIf="auth.isAdmin()" routerLink="/admin">Administration</a>
            <button type="button" class="lnk" (click)="auth.logout()">Déconnexion</button>
          </ng-container>
          <ng-template #gst><a routerLink="/login">Connexion</a><a routerLink="/register" class="btn">Inscription</a></ng-template>
        </div>
      </nav>
      <form class="search" (ngSubmit)="search()" role="search">
        <app-icon name="search" [size]="18" />
        <input name="q" [(ngModel)]="q" placeholder="Rechercher un produit, un service, un pro…" aria-label="Recherche">
      </form>
      <div class="acct">
        <ng-container *ngIf="auth.isAuth(); else guest">
          <a routerLink="/account/notifications" class="icon-btn" aria-label="Notifications"><app-icon name="bell" [size]="20" /><span class="badge" *ngIf="unread()>0">{{ unread() }}</span></a>
          <a routerLink="/account/messages" class="icon-btn" aria-label="Messagerie"><app-icon name="mail" [size]="20" /><span class="badge" *ngIf="unreadMsg()>0">{{ unreadMsg() }}</span></a>
          <div class="dd">
            <button type="button" class="user-btn" (click)="dd.set(!dd()); more.set(false); $event.stopPropagation()" [attr.aria-expanded]="dd()" aria-haspopup="menu">
              <span class="av">{{ (auth.user()?.firstName || '?').slice(0,1).toUpperCase() }}</span>
              <span class="user-name">{{ auth.user()?.firstName }}</span><app-icon name="chevron" [size]="16" />
            </button>
            <div class="dd-menu" *ngIf="dd()" role="menu" (click)="dd.set(false)">
              <a routerLink="/account" role="menuitem"><app-icon name="user" [size]="16" /> Mon espace</a>
              <a routerLink="/account/favorites" role="menuitem"><app-icon name="heart" [size]="16" /> Mes favoris</a>
              <a routerLink="/account/products/new" role="menuitem"><app-icon name="plus" [size]="16" /> Vendre un produit</a>
              <a routerLink="/pro" role="menuitem"><app-icon name="briefcase" [size]="16" /> Espace pro</a>
              <a *ngIf="auth.isAdmin()" routerLink="/admin" role="menuitem"><app-icon name="settings" [size]="16" /> Administration</a>
              <button type="button" role="menuitem" (click)="auth.logout()"><app-icon name="logout" [size]="16" /> Déconnexion</button>
            </div>
          </div>
        </ng-container>
        <ng-template #guest>
          <a routerLink="/login" class="btn ghost sm desk-only">Connexion</a>
          <a routerLink="/register" class="btn sm desk-only">Inscription</a>
        </ng-template>
        <button type="button" class="burger" (click)="menu.set(!menu()); $event.stopPropagation()" [attr.aria-expanded]="menu()" aria-label="Menu"><app-icon [name]="menu() ? 'close' : 'menu'" [size]="22" /></button>
      </div>
    </div>
  </header>
  <main id="contenu" class="wrap main"><router-outlet /></main>
  <footer class="footer">
    <div class="wrap footer-grid">
      <div class="f-brand">
        <a routerLink="/" class="brand light"><span class="logo">O</span><span class="brand-name">OFFERIA</span></a>
        <p>La marketplace tunisienne qui réunit produits neufs et d'occasion, services, échanges et dons, avec des professionnels vérifiés. Tous les montants sont en dinars (TND).</p>
      </div>
      <div><h4>Explorer</h4><a routerLink="/products">Marketplace</a><a routerLink="/used">Occasions</a><a routerLink="/services">Services</a><a routerLink="/pros">Professionnels</a></div>
      <div><h4>Communauté</h4><a routerLink="/requests">Je cherche…</a><a routerLink="/exchanges">Échanges</a><a routerLink="/donations">Dons</a><a routerLink="/search">Recherche globale</a></div>
      <div><h4>Mon compte</h4><a routerLink="/login">Connexion</a><a routerLink="/register">Inscription</a><a routerLink="/account/products/new">Vendre un produit</a><a routerLink="/account/requests/new">Publier une demande</a></div>
      <div><h4>OFFERIA PRO</h4><a routerLink="/offeria-pro">Présentation</a><a routerLink="/pro/profile">Créer mon profil pro</a><a routerLink="/pros">Annuaire des pros</a></div>
    </div>
    <div class="wrap footer-bottom"><span>© {{ year }} OFFERIA – marketplace tunisienne</span><span>Montants en TND</span></div>
  </footer>`
})
export class PublicLayoutComponent implements OnInit, OnDestroy {
  auth = inject(AuthService); private api = inject(Api); private router = inject(Router);
  q = ''; menu = signal(false); dd = signal(false); more = signal(false); unread = signal(0); unreadMsg = signal(0);
  year = new Date().getFullYear();
  private timer: any; private sub: any;
  ngOnInit() {
    this.poll(); this.timer = setInterval(() => this.poll(), 60000);
    this.sub = this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(() => { this.menu.set(false); this.dd.set(false); this.more.set(false); window.scrollTo?.({ top: 0 }); });
  }
  ngOnDestroy() { clearInterval(this.timer); this.sub?.unsubscribe(); }
  @HostListener('document:click') closeAll() { this.dd.set(false); this.more.set(false); if (this.menu()) this.menu.set(false); }
  @HostListener('document:keydown.escape') esc() { this.dd.set(false); this.more.set(false); this.menu.set(false); }
  poll() {
    if (!this.auth.isAuth()) { this.unread.set(0); this.unreadMsg.set(0); return; }
    this.api.get<{ count: number }>('notifications/unread-count').subscribe({ next: r => this.unread.set(r.count), error: () => {} });
    this.api.get<any>('me/dashboard').subscribe({ next: d => this.unreadMsg.set(d.unreadMessages ?? 0), error: () => {} });
  }
  search() { this.router.navigate(['/search'], { queryParams: { q: this.q || null } }); }
}

interface MenuItem { label: string; link: string; group?: string; }

@Component({
  selector: 'app-sidebar-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, IconComponent],
  template: `
  <header class="topbar slim">
    <div class="wrap bar">
      <a routerLink="/" class="brand" aria-label="OFFERIA, accueil"><span class="logo">O</span><span class="brand-name">OFFERIA</span></a>
      <span class="area-tag">{{ title }}</span>
      <div class="acct">
        <a routerLink="/" class="btn ghost sm"><app-icon name="home" [size]="16" /> <span class="desk-only">Retour au site</span></a>
        <button type="button" class="btn ghost sm" (click)="auth.logout()"><app-icon name="logout" [size]="16" /> <span class="desk-only">Déconnexion</span></button>
        <button type="button" class="burger" (click)="open.set(!open())" [attr.aria-expanded]="open()" aria-label="Menu de la section"><app-icon [name]="open() ? 'close' : 'menu'" [size]="22" /></button>
      </div>
    </div>
  </header>
  <div class="wrap side-wrap">
    <aside class="side" [class.open]="open()" (click)="open.set(false)" aria-label="Menu de la section">
      <ng-container *ngFor="let m of menu; let i = index">
        <div class="side-group" *ngIf="m.group && (i===0 || menu[i-1].group !== m.group)">{{ m.group }}</div>
        <a [routerLink]="m.link" routerLinkActive="on" [routerLinkActiveOptions]="{exact: m.link === base}">{{ m.label }}</a>
      </ng-container>
    </aside>
    <section class="side-main"><router-outlet /></section>
  </div>`
})
export class SidebarLayoutComponent {
  auth = inject(AuthService); private route = inject(ActivatedRoute);
  open = signal(false);
  title = this.route.snapshot.data['title'] ?? '';
  menu: MenuItem[] = this.route.snapshot.data['menu'] ?? [];
  base = this.route.snapshot.data['base'] ?? '';
}
