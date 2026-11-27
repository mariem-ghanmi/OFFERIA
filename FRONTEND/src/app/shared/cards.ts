import { Component, Input, OnChanges, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Row } from '../core/models/api';
import { RefCache } from '../core/services/ref-cache.service';
import { FavoriteButtonComponent, LabelPipe, StarsComponent, ThumbComponent, TndPipe } from './ui';
import { IconComponent, categoryIcon } from './icons';

export type CardKind = 'product' | 'service' | 'request' | 'exchange' | 'donation' | 'pro';

/**
 * Carte d'annonce unique pour tout le site (accueil, catalogues, recherche).
 * Elle n'affiche que les champs réellement renvoyés par l'API ; aucun contenu n'est inventé.
 */
@Component({
  selector: 'app-listing-card', standalone: true,
  imports: [CommonModule, RouterLink, ThumbComponent, FavoriteButtonComponent, StarsComponent, IconComponent, TndPipe, LabelPipe],
  template: `
  <article class="card item lc" [ngClass]="['lc-' + kind, horizontal ? 'lc-h' : '']">
    <div class="lc-media">
      <app-thumb *ngIf="imgEntity()" [entity]="imgEntity()" [parentId]="imgId()" [height]="horizontal ? 0 : 176" />
      <div class="lc-initials" *ngIf="!imgEntity()"><span>{{ initials() }}</span></div>
      <div class="lc-badges">
        <span class="badge-pill navy" *ngIf="row['itemCondition']">{{ row['itemCondition'] | lbl }}</span>
        <span class="badge-pill terra" *ngIf="row['urgent']">Urgent</span>
        <span class="badge-pill ok" *ngIf="row['verified']"><app-icon name="shield" [size]="12" /> Vérifié</span>
        <span class="badge-pill navy" *ngIf="kind==='donation'"><app-icon name="gift" [size]="12" /> Don gratuit</span>
        <span class="badge-pill navy" *ngIf="kind==='exchange'"><app-icon name="exchange" [size]="12" /> Échange</span>
      </div>
      <app-fav class="lc-fav" *ngIf="favType()" [compact]="true" [type]="favType()!" [targetId]="row['id']" />
    </div>
    <div class="item-body">
      <div class="lc-cat" *ngIf="category()"><app-icon [name]="catIcon()" [size]="14" /> {{ category() }}</div>
      <h3 class="lc-title"><a class="lc-link" [routerLink]="link">{{ title() }}</a></h3>
      <div class="price" *ngIf="row['price'] != null">{{ row['price'] | tnd }}</div>
      <div class="price" *ngIf="row['price'] == null && row['budgetMax'] != null">Budget jusqu'à {{ row['budgetMax'] | tnd }}</div>
      <div class="price quote" *ngIf="row['price'] == null && row['budgetMax'] == null && row['priceType'] === 'QUOTE'">Sur devis</div>
      <p class="lc-sub" *ngIf="sub()">{{ sub() }}</p>
      <div class="lc-meta">
        <span *ngIf="city() || row['serviceZone']"><app-icon name="pin" [size]="14" /> {{ city() || row['serviceZone'] }}</span>
        <span *ngIf="row['experienceYears']"><app-icon name="briefcase" [size]="14" /> {{ row['experienceYears'] }} an(s)</span>
        <span *ngIf="row['availableUntil']"><app-icon name="clock" [size]="14" /> jusqu'au {{ row['availableUntil'] | date:'dd/MM/yyyy' }}</span>
        <span *ngIf="row['priceType'] && row['priceType'] !== 'QUOTE'" class="lc-chip">{{ row['priceType'] | lbl }}</span>
        <span *ngIf="row['needType']" class="lc-chip">{{ row['needType'] | lbl }}</span>
      </div>
      <app-stars *ngIf="row['ratingCount'] > 0" [value]="row['ratingAvg']" [count]="row['ratingCount']" />
    </div>
  </article>`
})
export class ListingCardComponent implements OnChanges {
  private refs = inject(RefCache);
  private _row = signal<Row>({}); private _kind = signal<CardKind>('product');
  @Input() set row(v: Row) { this._row.set(v ?? {}); } get row(): Row { return this._row(); }
  @Input() set kind(v: CardKind) { this._kind.set(v); } get kind(): CardKind { return this._kind(); }
  @Input() link: string | any[] = '/';
  @Input() horizontal = false;
  private cities = signal<Map<number, string>>(new Map());
  private cats = signal<Map<number, Row>>(new Map());
  private started = false;

  title = computed(() => String(this.row['title'] || this.row['displayName'] || this.row['name'] || ''));
  initials = computed(() => this.title().slice(0, 2).toUpperCase());
  imgEntity = computed<string | null>(() => ({ product: 'Product', service: 'ServiceListing', request: 'SearchRequest', donation: 'Donation', exchange: 'Product' } as Record<string, string>)[this.kind] ?? null);
  imgId = computed<number | null>(() => (this.kind === 'exchange' ? this.row['offeredProductId'] : this.row['id']) ?? null);
  favType = computed<'PRODUCT' | 'SERVICE' | 'PROFILE' | null>(() => (this.kind === 'product' ? 'PRODUCT' : this.kind === 'service' ? 'SERVICE' : this.kind === 'pro' ? 'PROFILE' : null));
  city = computed(() => { const id = this.row['cityId']; return id ? (this.cities().get(id) ?? '') : ''; });
  private catRow = computed(() => { const id = this.row['categoryId'] ?? this.row['wantedCategoryId']; return id ? this.cats().get(id) : undefined; });
  category = computed(() => String(this.catRow()?.['name'] ?? ''));
  catIcon = computed(() => categoryIcon(this.catRow() as any));
  sub = computed(() => {
    const r = this.row;
    const t = r['headline'] || (this.kind === 'exchange' && r['wantedDescription'] ? 'Recherché : ' + r['wantedDescription'] : '') || (this.kind === 'request' || this.kind === 'donation' ? r['description'] : '') || '';
    const s = String(t);
    return s.length > 96 ? s.slice(0, 93) + '…' : s;
  });

  ngOnChanges() {
    if (this.started) return;
    this.started = true;
    this.refs.options('cities').subscribe({ next: o => this.cities.set(new Map(o.map(x => [x.id, x.label]))), error: () => {} });
    this.refs.options('categories').subscribe({ next: o => this.cats.set(new Map(o.map(x => [x.id, x.raw]))), error: () => {} });
  }
}

/** Grille de cartes « squelette » affichée pendant le chargement. */
@Component({
  selector: 'app-skeleton-grid', standalone: true, imports: [CommonModule],
  template: `<div class="grid cards" aria-busy="true"><div class="card item sk" *ngFor="let i of items"><div class="sk-media"></div><div class="item-body"><div class="sk-line w70"></div><div class="sk-line w40"></div><div class="sk-line w55"></div></div></div></div>`
})
export class SkeletonGridComponent { @Input() count = 4; get items() { return Array.from({ length: this.count }); } }


/** Ligne « opportunité » pour les demandes « Je cherche… » (liste compacte, plus lisible qu'une grille de cartes). */
@Component({
  selector: 'app-request-row', standalone: true,
  imports: [CommonModule, RouterLink, IconComponent, TndPipe],
  template: `
  <a class="opp" [routerLink]="['/requests', row['id']]">
    <span class="opp-ico"><app-icon [name]="icon()" [size]="22" /></span>
    <span class="opp-main">
      <span class="opp-title">{{ row['title'] }} <span class="badge-pill terra" *ngIf="row['urgent']">Urgent</span></span>
      <span class="opp-sub" *ngIf="desc()">{{ desc() }}</span>
      <span class="opp-meta">
        <span *ngIf="category()">{{ category() }}</span>
        <span *ngIf="city()"><app-icon name="pin" [size]="13" /> {{ city() }}</span>
        <span *ngIf="row['createdAt']"><app-icon name="clock" [size]="13" /> {{ row['createdAt'] | date:'dd/MM/yyyy' }}</span>
      </span>
    </span>
    <span class="opp-side">
      <strong *ngIf="row['budgetMax'] != null">≤ {{ row['budgetMax'] | tnd }}</strong>
      <span class="opp-go"><app-icon name="arrow" [size]="18" /></span>
    </span>
  </a>`
})
export class RequestRowComponent implements OnChanges {
  private refs = inject(RefCache);
  private _row = signal<Row>({});
  @Input() set row(v: Row) { this._row.set(v ?? {}); } get row(): Row { return this._row(); }
  private cities = signal<Map<number, string>>(new Map());
  private cats = signal<Map<number, Row>>(new Map());
  private started = false;
  city = computed(() => { const id = this.row['cityId']; return id ? (this.cities().get(id) ?? '') : ''; });
  private catRow = computed(() => { const id = this.row['categoryId']; return id ? this.cats().get(id) : undefined; });
  category = computed(() => String(this.catRow()?.['name'] ?? ''));
  icon = computed(() => categoryIcon(this.catRow() as any));
  desc = computed(() => { const t = String(this.row['description'] ?? ''); return t.length > 120 ? t.slice(0, 117) + '…' : t; });
  ngOnChanges() {
    if (this.started) return;
    this.started = true;
    this.refs.options('cities').subscribe({ next: o => this.cities.set(new Map(o.map(x => [x.id, x.label]))), error: () => {} });
    this.refs.options('categories').subscribe({ next: o => this.cats.set(new Map(o.map(x => [x.id, x.raw]))), error: () => {} });
  }
}
