import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { Option, RefCache } from '../../core/services/ref-cache.service';
import { ToastService } from '../../core/services/toast.service';
import { EmptyComponent, PaginationComponent, SpinnerComponent, StarsComponent } from '../../shared/ui';
import { IconComponent } from '../../shared/icons';

/** Recherche de professionnels : « Je cherche un peintre à Sfax » (mots-clés + gouvernorat + ville + catégorie + note + jour). */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, RouterLink, EmptyComponent, PaginationComponent, SpinnerComponent, StarsComponent, IconComponent],
  template: `
  <div class="page-head"><h1>Trouver un professionnel</h1><span class="muted" *ngIf="!loading()">{{ total }} résultat(s)</span></div>
  <div class="cat-layout">
    <form class="card filters-box" (ngSubmit)="apply()">
      <label class="fld">Que cherchez-vous ?<input name="q" [(ngModel)]="v['q']" placeholder="peintre, coiffeuse, plombier…"></label>
      <label class="fld">Gouvernorat<select name="g" [(ngModel)]="v['governorateId']" (ngModelChange)="onGov()"><option value="">Tous</option><option *ngFor="let o of govs" [ngValue]="o.id">{{ o.label }}</option></select></label>
      <label class="fld">Ville<select name="c" [(ngModel)]="v['cityId']"><option value="">Toutes</option><option *ngFor="let o of cities" [ngValue]="o.id">{{ o.label }}</option></select></label>
      <label class="fld">Catégorie<select name="k" [(ngModel)]="v['categoryId']"><option value="">Toutes</option><option *ngFor="let o of cats" [ngValue]="o.id">{{ o.label }}</option></select></label>
      <label class="fld">Note minimale<select name="r" [(ngModel)]="v['ratingMin']"><option value="">Toutes</option><option *ngFor="let n of [3,4,5]" [ngValue]="n">{{ n }}★ et plus</option></select></label>
      <label class="fld">Disponible le<select name="d" [(ngModel)]="v['availableDay']"><option value="">Peu importe</option><option *ngFor="let d of days; let i = index" [ngValue]="i+1">{{ d }}</option></select></label>
      <button class="btn" type="submit">Rechercher</button>
    </form>
    <section>
      <app-spinner *ngIf="loading()" />
      <app-empty *ngIf="!loading() && !rows().length" icon="briefcase" title="Aucun professionnel trouvé" text="Aucun professionnel ne correspond. Publiez une demande « Je cherche… » pour recevoir des propositions." />
      <div class="grid cards pros" *ngIf="!loading()"><a class="card pro-card" *ngFor="let r of rows()" [routerLink]="['/pros', r['slug']]">
        <span class="pro-av">{{ r['displayName'].slice(0,2).toUpperCase() }}</span>
        <span class="pro-body"><strong>{{ r['displayName'] }}</strong>
          <span class="badge-pill ok" *ngIf="r['verified']"><app-icon name="shield" [size]="12" /> Vérifié</span>
          <span class="muted sm clamp" *ngIf="r['headline']">{{ r['headline'] }}</span>
          <span class="lc-meta"><span *ngIf="r['serviceZone']"><app-icon name="pin" [size]="14" /> {{ r['serviceZone'] }}</span><span *ngIf="r['experienceYears']"><app-icon name="briefcase" [size]="14" /> {{ r['experienceYears'] }} an(s)</span></span>
          <app-stars *ngIf="r['ratingCount']>0" [value]="r['ratingAvg']" [count]="r['ratingCount']" /></span></a></div>
      <app-pagination [page]="page" [totalPages]="totalPages" (pageChange)="go($event)" />
    </section>
  </div>`
})
export class ProsSearchPage implements OnInit {
  private api = inject(Api); private refs = inject(RefCache); private toast = inject(ToastService); private route = inject(ActivatedRoute);
  v: Record<string, any> = { q: '', governorateId: '', cityId: '', categoryId: '', ratingMin: '', availableDay: '' };
  govs: Option[] = []; cities: Option[] = []; cats: Option[] = [];
  days = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];
  rows = signal<Row[]>([]); loading = signal(true); page = 0; totalPages = 0; total = 0;
  ngOnInit() {
    this.v['q'] = this.route.snapshot.queryParamMap.get('q') ?? '';
    this.refs.options('governorates').subscribe(o => this.govs = o);
    this.refs.options('categories').subscribe(o => this.cats = o);
    this.load();
  }
  onGov() { this.v['cityId'] = ''; this.cities = []; if (this.v['governorateId']) this.refs.options('cities', { governorateId: this.v['governorateId'] }).subscribe(o => this.cities = o); }
  apply() { this.page = 0; this.load(); }
  go(p: number) { this.page = p; this.load(); }
  load() {
    this.loading.set(true);
    this.api.page('pro/search', { ...this.v, page: this.page, size: 12 }).subscribe({
      next: p => { this.rows.set(p.content); this.totalPages = p.totalPages; this.total = p.totalElements; this.loading.set(false); },
      error: e => { this.toast.error(Api.message(e)); this.loading.set(false); }
    });
  }
}
