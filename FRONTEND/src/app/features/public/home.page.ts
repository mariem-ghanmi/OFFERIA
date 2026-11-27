import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { EmptyComponent, StarsComponent } from '../../shared/ui';
import { IconComponent, categoryIcon } from '../../shared/icons';
import { ListingCardComponent, RequestRowComponent, SkeletonGridComponent } from '../../shared/cards';

/** Page d'accueil : toutes les sections lisent l'API ; aucune donnée fictive. Une section vide affiche un état vide utile. */
@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, EmptyComponent, StarsComponent, IconComponent, ListingCardComponent, RequestRowComponent, SkeletonGridComponent],
  template: `
  <!-- 1. HERO -->
  <section class="hero">
    <div class="hero-text">
      <span class="eyebrow"><app-icon name="flagtn" [size]="15" /> La marketplace tunisienne</span>
      <h1>Achetez, vendez et trouvez le bon professionnel, <em>près de chez vous</em></h1>
      <p class="lead">Produits neufs et d'occasion, services, échanges et dons : tout au même endroit, en dinars tunisiens, avec des professionnels vérifiés.</p>
      <form class="hero-search" (ngSubmit)="go()" role="search">
        <app-icon name="search" [size]="20" />
        <input name="q" [(ngModel)]="q" placeholder="Un peintre à Sfax, un vélo, une cuisinière…" aria-label="Je cherche">
        <button class="btn" type="submit">Rechercher</button>
      </form>
      <div class="hero-cta">
        <a class="btn lg" routerLink="/products">Explorer la marketplace <app-icon name="arrow" [size]="18" /></a>
        <a class="btn secondary lg" [routerLink]="auth.isAuth() ? '/account/products/new' : '/register'">Vendre un produit</a>
      </div>
      <ul class="hero-trust">
        <li><app-icon name="shield" [size]="18" /> Professionnels vérifiés</li>
        <li><app-icon name="tag" [size]="18" /> Prix affichés en TND</li>
        <li><app-icon name="gift" [size]="18" /> Dons et échanges</li>
      </ul>
    </div>
    <div class="hero-visual" aria-hidden="true">
      <svg viewBox="0 0 520 440" xmlns="http://www.w3.org/2000/svg" role="img">
        <rect x="0" y="0" width="520" height="440" rx="28" fill="#EAF0F5"/>
        <circle cx="426" cy="84" r="80" fill="#18293A"/>
        <circle cx="426" cy="84" r="50" fill="none" stroke="#263C52" stroke-width="12"/>
        <circle cx="60" cy="392" r="70" fill="#E07A4B" opacity=".16"/>
        <g fill="#C9D6E2"><circle cx="40" cy="60" r="3"/><circle cx="64" cy="60" r="3"/><circle cx="88" cy="60" r="3"/><circle cx="40" cy="84" r="3"/><circle cx="64" cy="84" r="3"/><circle cx="88" cy="84" r="3"/><circle cx="40" cy="108" r="3"/><circle cx="64" cy="108" r="3"/><circle cx="88" cy="108" r="3"/></g>
        <!-- carte produit -->
        <g transform="translate(92 96)">
          <rect width="214" height="262" rx="18" fill="#000" opacity=".06" transform="translate(0 8)"/>
          <rect width="214" height="262" rx="18" fill="#fff"/>
          <rect x="12" y="12" width="190" height="130" rx="12" fill="#EAF0F5"/>
          <rect x="62" y="44" width="90" height="58" rx="6" fill="#18293A"/>
          <rect x="70" y="52" width="74" height="42" rx="3" fill="#263C52"/>
          <rect x="46" y="104" width="122" height="9" rx="4.5" fill="#18293A"/>
          <circle cx="107" cy="73" r="9" fill="#E07A4B"/>
          <rect x="24" y="26" width="52" height="20" rx="10" fill="#E07A4B"/>
          <rect x="34" y="34" width="32" height="5" rx="2.5" fill="#fff"/>
          <circle cx="182" cy="30" r="13" fill="#fff"/>
          <path d="M182 38s-7-4.4-7-9.4a3.8 3.8 0 0 1 7-2 3.8 3.8 0 0 1 7 2c0 5-7 9.4-7 9.4z" fill="none" stroke="#E07A4B" stroke-width="1.8" stroke-linejoin="round"/>
          <rect x="14" y="162" width="150" height="11" rx="5.5" fill="#18293A"/>
          <rect x="14" y="184" width="100" height="8" rx="4" fill="#C9D6E2"/>
          <rect x="14" y="206" width="70" height="22" rx="8" fill="#FBE9E0"/>
          <rect x="24" y="213" width="50" height="8" rx="4" fill="#E07A4B"/>
          <rect x="132" y="206" width="68" height="22" rx="8" fill="#EAF0F5"/>
          <rect x="142" y="213" width="48" height="8" rx="4" fill="#64748B"/>
        </g>
        <!-- carte service -->
        <g transform="translate(262 214)">
          <rect width="200" height="150" rx="18" fill="#000" opacity=".07" transform="translate(0 8)"/>
          <rect width="200" height="150" rx="18" fill="#fff"/>
          <circle cx="42" cy="42" r="24" fill="#18293A"/>
          <circle cx="42" cy="35" r="8" fill="#fff"/>
          <path d="M27 58c2-9 10-12 15-12s13 3 15 12z" fill="#fff"/>
          <circle cx="62" cy="62" r="10" fill="#E07A4B"/>
          <path d="m57.5 62 3 3 5-6" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>
          <rect x="82" y="26" width="96" height="10" rx="5" fill="#18293A"/>
          <rect x="82" y="46" width="64" height="8" rx="4" fill="#C9D6E2"/>
          <g fill="#E07A4B"><path d="m24 98 3.2 6.5 7.2 1-5.2 5 1.2 7.2L24 114.400l-6.400 3.300 1.200-7.200-5.200-5 7.200-1z"/><path d="m52 98 3.200 6.500 7.200 1-5.200 5 1.200 7.200L52 114.400l-6.400 3.300 1.200-7.200-5.200-5 7.200-1z"/><path d="m80 98 3.200 6.500 7.200 1-5.200 5 1.200 7.200L80 114.400l-6.400 3.300 1.200-7.200-5.200-5 7.200-1z"/></g>
          <rect x="116" y="104" width="68" height="24" rx="12" fill="#18293A"/>
          <rect x="128" y="113" width="44" height="6" rx="3" fill="#fff"/>
        </g>
        <!-- pastilles -->
        <g transform="translate(36 318)">
          <rect width="124" height="44" rx="22" fill="#fff"/><circle cx="24" cy="22" r="14" fill="#FBE9E0"/>
          <path d="M17 20h14v10H17zM24 20v10M17 24h14" fill="none" stroke="#E07A4B" stroke-width="1.8" stroke-linejoin="round"/><path d="M24 20c-3 0-4-1-4-2.600a1.700 1.700 0 0 1 3-1c1 1.600 1 3.600 1 3.600zM24 20c3 0 4-1 4-2.600a1.700 1.700 0 0 0-3-1c-1 1.600-1 3.600-1 3.600z" fill="none" stroke="#E07A4B" stroke-width="1.600"/>
          <rect x="46" y="14" width="64" height="8" rx="4" fill="#18293A"/><rect x="46" y="27" width="44" height="6" rx="3" fill="#C9D6E2"/>
        </g>
        <g transform="translate(330 60)">
          <rect width="120" height="44" rx="22" fill="#fff"/><circle cx="24" cy="22" r="14" fill="#EAF0F5"/>
          <path d="M17 18h12l-3-3M31 26H19l3 3" fill="none" stroke="#18293A" stroke-width="1.800" stroke-linecap="round" stroke-linejoin="round"/>
          <rect x="46" y="14" width="60" height="8" rx="4" fill="#18293A"/><rect x="46" y="27" width="40" height="6" rx="3" fill="#C9D6E2"/>
        </g>
      </svg>
    </div>
  </section>

  <!-- 2. CATÉGORIES -->
  <section class="sec">
    <div class="sec-head"><div><h2>Parcourir par catégorie</h2><p class="sec-sub">Trouvez rapidement ce qu'il vous faut.</p></div><a class="more-link" routerLink="/products">Tout le catalogue <app-icon name="arrow" [size]="16" /></a></div>
    <div class="cat-grid" *ngIf="categories().length">
      <a class="cat-card" *ngFor="let c of categories()" [routerLink]="c['kind']==='SERVICE' ? '/services' : '/products'" [queryParams]="{categoryId: c['id']}">
        <span class="cat-ico"><app-icon [name]="icon(c)" [size]="26" /></span>
        <span class="cat-name">{{ c['name'] }}</span>
        <span class="cat-kind">{{ c['kind']==='SERVICE' ? 'Services' : c['kind']==='BOTH' ? 'Produits et services' : 'Produits' }}</span>
      </a>
    </div>
    <div class="cat-grid" *ngIf="!categories().length && loadingCats()"><div class="cat-card sk" *ngFor="let i of [1,2,3,4,5,6]"></div></div>
    <app-empty *ngIf="!categories().length && !loadingCats()" icon="grid" title="Les catégories arrivent bientôt" text="Aucune catégorie n'est encore publiée. Vous pouvez déjà consulter le catalogue complet." ><a class="btn sm" routerLink="/products">Voir le catalogue</a></app-empty>
  </section>

  <!-- 3. PRODUITS À LA UNE -->
  <section class="sec" *ngIf="featured().length">
    <div class="sec-head"><div><h2>À la une</h2><p class="sec-sub">Les annonces les plus consultées.</p></div><a class="more-link" routerLink="/products">Voir tout <app-icon name="arrow" [size]="16" /></a></div>
    <div class="grid cards"><app-listing-card *ngFor="let p of featured()" kind="product" [row]="p" [link]="['/products', p['id']]" /></div>
  </section>

  <!-- 4. DERNIERS PRODUITS -->
  <section class="sec">
    <div class="sec-head"><div><h2>Derniers produits</h2><p class="sec-sub">Neufs et d'occasion, publiés récemment.</p></div><a class="more-link" routerLink="/products">Voir tout <app-icon name="arrow" [size]="16" /></a></div>
    <app-skeleton-grid *ngIf="loadingProducts()" [count]="4" />
    <div class="grid cards" *ngIf="!loadingProducts() && latest().length"><app-listing-card *ngFor="let p of latest()" kind="product" [row]="p" [link]="['/products', p['id']]" /></div>
    <app-empty *ngIf="!loadingProducts() && !latest().length && !featured().length" icon="box" title="Aucun produit publié pour l'instant" text="Soyez le premier à publier une annonce et touchez des milliers d'acheteurs en Tunisie.">
      <a class="btn sm" [routerLink]="auth.isAuth() ? '/account/products/new' : '/register'">Publier un produit</a>
    </app-empty>
  </section>

  <!-- 5. SERVICES -->
  <section class="sec band">
    <div class="wrap-in">
      <div class="sec-head"><div><h2>Services</h2><p class="sec-sub">Des prestations proposées par des particuliers et des professionnels.</p></div><a class="more-link" routerLink="/services">Tous les services <app-icon name="arrow" [size]="16" /></a></div>
      <app-skeleton-grid *ngIf="loadingServices()" [count]="4" />
      <div class="grid cards" *ngIf="!loadingServices() && services().length"><app-listing-card *ngFor="let s of services()" kind="service" [row]="s" [link]="['/services', s['id']]" /></div>
      <app-empty *ngIf="!loadingServices() && !services().length" icon="wrench" title="Aucun service publié pour l'instant" text="Vous êtes artisan, coiffeur, formateur… ? Présentez votre savoir-faire et recevez des demandes.">
        <a class="btn sm" [routerLink]="auth.isAuth() ? '/account/services/new' : '/register'">Proposer un service</a>
      </app-empty>
    </div>
  </section>

  <!-- 6. DEMANDES -->
  <section class="sec">
    <div class="sec-head"><div><h2>Demandes et opportunités</h2><p class="sec-sub">Ils cherchent : répondez avec une offre.</p></div><a class="more-link" routerLink="/requests">Toutes les demandes <app-icon name="arrow" [size]="16" /></a></div>
    <div class="opp-list" *ngIf="requests().length"><app-request-row *ngFor="let r of requests()" [row]="r" /></div>
    <app-empty *ngIf="!loadingRequests() && !requests().length" icon="chat" title="Aucune demande ouverte" text="Besoin d'un produit ou d'un professionnel ? Publiez une demande « Je cherche… » : les vendeurs et pros vous répondent.">
      <a class="btn sm" [routerLink]="auth.isAuth() ? '/account/requests/new' : '/register'">Publier une demande</a>
    </app-empty>
  </section>

  <!-- 7. ÉCHANGES ET DONS -->
  <section class="sec">
    <div class="sec-head"><div><h2>Échanges et dons</h2><p class="sec-sub">Donnez une seconde vie aux objets, sans dépenser un dinar.</p></div></div>
    <div class="two-cols">
      <div class="col-box">
        <div class="col-head"><h3><app-icon name="exchange" [size]="20" /> Échanges</h3><a class="more-link" routerLink="/exchanges">Voir <app-icon name="arrow" [size]="15" /></a></div>
        <div class="stack" *ngIf="exchanges().length"><app-listing-card *ngFor="let e of exchanges()" kind="exchange" [horizontal]="true" [row]="e" [link]="['/exchanges', e['id']]" /></div>
        <app-empty *ngIf="!loadingEx() && !exchanges().length" icon="exchange" text="Aucune offre d'échange pour le moment."><a class="btn sm secondary" [routerLink]="auth.isAuth() ? '/account/exchanges/new' : '/register'">Proposer un échange</a></app-empty>
      </div>
      <div class="col-box">
        <div class="col-head"><h3><app-icon name="gift" [size]="20" /> Dons</h3><a class="more-link" routerLink="/donations">Voir <app-icon name="arrow" [size]="15" /></a></div>
        <div class="stack" *ngIf="donations().length"><app-listing-card *ngFor="let d of donations()" kind="donation" [horizontal]="true" [row]="d" [link]="['/donations', d['id']]" /></div>
        <app-empty *ngIf="!loadingDon() && !donations().length" icon="gift" text="Aucun don disponible pour le moment."><a class="btn sm secondary" [routerLink]="auth.isAuth() ? '/account/donations/new' : '/register'">Faire un don</a></app-empty>
      </div>
    </div>
  </section>

  <!-- 8. PROFESSIONNELS -->
  <section class="sec">
    <div class="sec-head"><div><h2>Professionnels</h2><p class="sec-sub">Des profils avec portfolio, avis et réservation.</p></div><a class="more-link" routerLink="/pros">Annuaire complet <app-icon name="arrow" [size]="16" /></a></div>
    <div class="grid cards pros" *ngIf="pros().length">
      <a class="card pro-card" *ngFor="let p of pros()" [routerLink]="['/pros', p['slug']]">
        <span class="pro-av">{{ initials(p) }}</span>
        <span class="pro-body">
          <strong>{{ p['displayName'] }}</strong>
          <span class="badge-pill ok" *ngIf="p['verified']"><app-icon name="shield" [size]="12" /> Vérifié</span>
          <span class="muted sm clamp" *ngIf="p['headline']">{{ p['headline'] }}</span>
          <span class="lc-meta"><span *ngIf="p['serviceZone']"><app-icon name="pin" [size]="14" /> {{ p['serviceZone'] }}</span></span>
          <app-stars *ngIf="p['ratingCount'] > 0" [value]="p['ratingAvg']" [count]="p['ratingCount']" />
        </span>
      </a>
    </div>
    <app-empty *ngIf="!loadingPros() && !pros().length" icon="briefcase" title="Aucun profil professionnel publié" text="L'annuaire se remplit au fur et à mesure des inscriptions. Créez le vôtre pour être parmi les premiers.">
      <a class="btn sm" routerLink="/offeria-pro">Découvrir OFFERIA PRO</a>
    </app-empty>
  </section>

  <!-- 9. BANNIÈRE OFFERIA PRO -->
  <section class="pro-banner">
    <div>
      <span class="eyebrow on-dark"><app-icon name="briefcase" [size]="15" /> OFFERIA PRO</span>
      <h2>Développez votre activité avec un profil professionnel</h2>
      <p>Vitrine publique, portfolio avant/après, réservations, devis, stock, ventes et QR Code personnel : tout pour présenter et gérer votre savoir-faire.</p>
      <div class="hero-cta"><a class="btn lg" routerLink="/offeria-pro">Découvrir OFFERIA PRO</a><a class="btn ghost-light lg" [routerLink]="auth.isAuth() ? '/pro/profile' : '/register'">Créer mon profil pro</a></div>
    </div>
    <ul class="pb-points">
      <li><app-icon name="shield" [size]="20" /> Badge de vérification</li>
      <li><app-icon name="calendar" [size]="20" /> Réservations en ligne</li>
      <li><app-icon name="qr" [size]="20" /> QR Code personnel</li>
      <li><app-icon name="chart" [size]="20" /> Statistiques et comptabilité</li>
    </ul>
  </section>`
})
export class HomePage implements OnInit {
  private api = inject(Api); private router = inject(Router); auth = inject(AuthService);
  q = '';
  categories = signal<Row[]>([]); featured = signal<Row[]>([]); latest = signal<Row[]>([]); services = signal<Row[]>([]);
  requests = signal<Row[]>([]); exchanges = signal<Row[]>([]); donations = signal<Row[]>([]); pros = signal<Row[]>([]);
  loadingCats = signal(true); loadingProducts = signal(true); loadingServices = signal(true); loadingRequests = signal(true);
  loadingEx = signal(true); loadingDon = signal(true); loadingPros = signal(true);

  ngOnInit() {
    this.api.page('categories', { size: 12, active: true }).subscribe({ next: p => { this.categories.set(p.content); this.loadingCats.set(false); }, error: () => this.loadingCats.set(false) });
    this.api.page('products', { size: 12, sort: 'createdAt,desc' }).subscribe({
      next: p => {
        const all = p.content;
        const top = [...all].filter(x => (x['viewCount'] ?? 0) > 0).sort((a, b) => (b['viewCount'] ?? 0) - (a['viewCount'] ?? 0)).slice(0, 4);
        const ids = new Set(top.map(x => x['id']));
        this.featured.set(top.length >= 2 ? top : []);
        const used = top.length >= 2 ? ids : new Set<any>();
        this.latest.set(all.filter(x => !used.has(x['id'])).slice(0, 4));
        this.loadingProducts.set(false);
      },
      error: () => this.loadingProducts.set(false)
    });
    this.api.page('services', { size: 4, sort: 'createdAt,desc' }).subscribe({ next: p => { this.services.set(p.content); this.loadingServices.set(false); }, error: () => this.loadingServices.set(false) });
    this.api.page('requests', { size: 4, sort: 'createdAt,desc' }).subscribe({ next: p => { this.requests.set(p.content); this.loadingRequests.set(false); }, error: () => this.loadingRequests.set(false) });
    this.api.page('exchanges', { size: 3, sort: 'createdAt,desc' }).subscribe({ next: p => { this.exchanges.set(p.content); this.loadingEx.set(false); }, error: () => this.loadingEx.set(false) });
    this.api.page('donations', { size: 3, sort: 'createdAt,desc' }).subscribe({ next: p => { this.donations.set(p.content); this.loadingDon.set(false); }, error: () => this.loadingDon.set(false) });
    this.api.page('pro/search', { size: 4 }).subscribe({ next: p => { this.pros.set(p.content); this.loadingPros.set(false); }, error: () => this.loadingPros.set(false) });
  }
  icon(c: Row) { return categoryIcon(c as any); }
  initials(p: Row) { return String(p['displayName'] ?? '?').slice(0, 2).toUpperCase(); }
  go() { this.router.navigate(['/search'], { queryParams: { q: this.q || null } }); }
}
