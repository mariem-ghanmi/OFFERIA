import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ENTITY_META, EntityMeta, FieldMeta } from '../../core/models/entity-meta';
import { Row, label } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { Option, RefCache } from '../../core/services/ref-cache.service';
import { ToastService } from '../../core/services/toast.service';
import { EmptyComponent, PaginationComponent, LabelPipe } from '../../shared/ui';
import { IconComponent } from '../../shared/icons';
import { CardKind, ListingCardComponent, SkeletonGridComponent } from '../../shared/cards';

/** Catalogue public générique : filtres, recherche, tri et pagination générés depuis ENTITY_META. */
@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, EmptyComponent, PaginationComponent, LabelPipe, IconComponent, ListingCardComponent, SkeletonGridComponent],
  template: `
  <div class="page-head"><h1>{{ title }}</h1><span class="muted" *ngIf="!loading()">{{ total }} résultat(s)</span></div>
  <button type="button" class="btn secondary sm filters-toggle" (click)="showFilters.set(!showFilters())" [attr.aria-expanded]="showFilters()"><app-icon name="search" [size]="16" /> {{ showFilters() ? 'Masquer les filtres' : 'Filtres et tri' }}</button>
  <div class="cat-layout">
    <form class="card filters-box" [class.open]="showFilters()" (ngSubmit)="apply(); showFilters.set(false)">
      <label class="fld" *ngIf="hasSearch">Recherche<input name="q" [(ngModel)]="q" placeholder="Mots-clés"></label>
      <label class="fld" *ngFor="let f of filterFields">{{ f.label }}
        <ng-container [ngSwitch]="f.kind">
          <select *ngSwitchCase="'enum'" [name]="f.name" [(ngModel)]="values[f.name]"><option [ngValue]="''">Tous</option><option *ngFor="let v of f.values" [ngValue]="v">{{ v | lbl }}</option></select>
          <select *ngSwitchCase="'bool'" [name]="f.name" [(ngModel)]="values[f.name]"><option [ngValue]="''">Tous</option><option ngValue="true">Oui</option></select>
          <select *ngSwitchCase="'ref'" [name]="f.name" [(ngModel)]="values[f.name]" (ngModelChange)="onParent(f)"><option [ngValue]="''">Tous</option><option *ngFor="let o of options[f.name] || []" [ngValue]="o.id">{{ o.label }}</option></select>
        </ng-container>
      </label>
      <div class="fld" *ngFor="let f of rangeFields">{{ f.label }}
        <div class="row"><input type="number" [name]="f.name+'Min'" [(ngModel)]="values[f.name+'Min']" placeholder="Min"><input type="number" [name]="f.name+'Max'" [(ngModel)]="values[f.name+'Max']" placeholder="Max"></div>
      </div>
      <label class="fld" *ngIf="sorts.length">Trier par
        <select name="sort" [(ngModel)]="sort"><option *ngFor="let s of sorts" [ngValue]="s.v">{{ s.l }}</option></select>
      </label>
      <button class="btn" type="submit">Appliquer</button>
      <button class="btn secondary" type="button" (click)="reset()">Réinitialiser</button>
    </form>
    <section>
      <app-empty *ngIf="!loading() && !rows().length" icon="search" title="Aucun résultat" text="Essayez d'élargir vos filtres ou de modifier vos mots-clés."><button class="btn sm secondary" type="button" (click)="reset()">Réinitialiser les filtres</button></app-empty>
      <app-skeleton-grid *ngIf="loading()" [count]="6" />
      <div class="grid cards" *ngIf="!loading()">
        <app-listing-card *ngFor="let r of rows()" [kind]="kind" [row]="r" [link]="link(r)" />
      </div>
      <app-pagination [page]="page" [totalPages]="totalPages" (pageChange)="go($event)" />
    </section>
  </div>`
})
export class CatalogPage implements OnInit {
  private route = inject(ActivatedRoute); private api = inject(Api); private refs = inject(RefCache); private toast = inject(ToastService);
  meta!: EntityMeta; title = ''; base = ''; fixed: Record<string, any> = {}; imgEntity: string | null = null;
  filterFields: FieldMeta[] = []; rangeFields: FieldMeta[] = []; hasSearch = false;
  values: Record<string, any> = {}; q = ''; sort = 'createdAt,desc'; sorts: { v: string; l: string }[] = [];
  options: Record<string, Option[]> = {}; cityMap = new Map<number, string>();
  showFilters = signal(false); kind: CardKind = 'product';
  rows = signal<Row[]>([]); loading = signal(true); page = 0; totalPages = 0; total = 0;

  ngOnInit() {
    const d = this.route.snapshot.data;
    this.meta = ENTITY_META[d['key']];
    this.title = d['title'] ?? this.meta.plural;
    this.base = d['base'];
    this.kind = ({ Product: 'product', ServiceListing: 'service', SearchRequest: 'request', ExchangeOffer: 'exchange', Donation: 'donation' } as Record<string, CardKind>)[this.meta.key] ?? 'product';
    this.fixed = d['fixed'] ?? {};
    this.imgEntity = ['Product', 'ServiceListing', 'SearchRequest', 'Donation', 'ProfessionalProject'].includes(this.meta.key) ? this.meta.key : null;
    const hidden = new Set(['status', 'active', 'ownerId', 'userId', ...Object.keys(this.fixed)]);
    this.filterFields = this.meta.fields.filter(f => f.filter && !hidden.has(f.name) && ['enum', 'bool', 'ref'].includes(f.kind));
    this.rangeFields = this.meta.fields.filter(f => f.range && !f.readOnly);
    this.hasSearch = this.meta.fields.some(f => f.search);
    const has = (n: string) => this.meta.fields.some(f => f.name === n);
    this.sorts = [{ v: 'createdAt,desc', l: 'Plus récents' }];
    if (has('price')) { this.sorts.push({ v: 'price,asc', l: 'Prix croissant' }, { v: 'price,desc', l: 'Prix décroissant' }); }
    if (has('ratingAvg')) this.sorts.push({ v: 'ratingAvg,desc', l: 'Mieux notés' });
    if (has('viewCount')) this.sorts.push({ v: 'viewCount,desc', l: 'Plus consultés' });
    this.q = this.route.snapshot.queryParamMap.get('q') ?? '';
    for (const f of this.filterFields.filter(x => x.kind === 'ref' && x.refPath)) {
      this.values[f.name] = '';
      if (!f.dependsOn) this.refs.options(f.refPath!).subscribe(o => this.options[f.name] = o);
      else this.options[f.name] = [];
    }
    for (const k of this.route.snapshot.queryParamMap.keys) {
      if (k === 'q') continue;
      const raw = this.route.snapshot.queryParamMap.get(k) ?? '';
      this.values[k] = /^\d+$/.test(raw) ? Number(raw) : raw;
    }
    this.refs.options('cities').subscribe(o => { this.cityMap = new Map(o.map(x => [x.id, x.label])); });
    this.load();
  }

  onParent(f: FieldMeta) {
    for (const c of this.filterFields.filter(x => x.dependsOn === f.name)) {
      this.values[c.name] = '';
      const pv = this.values[f.name];
      if (pv) this.refs.options(c.refPath!, { [f.name]: pv }).subscribe(o => this.options[c.name] = o); else this.options[c.name] = [];
    }
  }

  apply() { this.page = 0; this.load(); }
  reset() { this.values = {}; this.q = ''; this.sort = 'createdAt,desc'; this.apply(); }
  go(p: number) { this.page = p; this.load(); }

  load() {
    this.loading.set(true);
    const params: Record<string, any> = { ...this.values, ...this.fixed, q: this.q, sort: this.sort, page: this.page, size: 12 };
    this.api.page(this.meta.path, params).subscribe({
      next: p => { this.rows.set(p.content); this.totalPages = p.totalPages; this.total = p.totalElements; this.loading.set(false); },
      error: e => { this.toast.error(Api.message(e)); this.loading.set(false); }
    });
  }

  link(r: Row): string { return this.meta.key === 'ProfessionalProfile' ? `/pros/${r['slug']}` : `${this.base}/${r['id']}`; }
  cityName(r: Row): string { return r['cityId'] ? (this.cityMap.get(r['cityId']) ?? '') : ''; }
  initials(r: Row): string { return String(r['displayName'] || r['title'] || '?').slice(0, 2).toUpperCase(); }
  lbl = label;
}
