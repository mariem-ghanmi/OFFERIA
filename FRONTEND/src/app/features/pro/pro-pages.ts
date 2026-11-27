import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Row, dateOnly, tnd } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { EmptyComponent, SpinnerComponent } from '../../shared/ui';

/* Le profil pro est unique par utilisateur : on redirige vers la création ou la modification. */
@Component({ standalone: true, imports: [SpinnerComponent], template: `<app-spinner />` })
export class ProProfileEntryPage implements OnInit {
  private api = inject(Api); private router = inject(Router);
  ngOnInit() {
    this.api.page('pro/profiles/mine', { size: 1 }).subscribe({
      next: p => this.router.navigate(['/pro/profile', p.content.length ? p.content[0]['id'] : 'new'], { replaceUrl: true }),
      error: () => this.router.navigate(['/pro/profile', 'new'], { replaceUrl: true })
    });
  }
}

@Component({
  standalone: true, imports: [CommonModule, RouterLink, SpinnerComponent],
  template: `
  <h1>Tableau de bord professionnel</h1>
  <app-spinner *ngIf="!s() && !none()" />
  <div class="card" *ngIf="none()"><p>Vous n'avez pas encore de profil professionnel.</p><a class="btn" routerLink="/pro/profile">Créer mon profil</a></div>
  <div class="grid stats" *ngIf="s() as d">
    <div class="card stat"><b>{{ d['profileViews'] }}</b><span>Vues du profil</span></div>
    <div class="card stat"><b>{{ d['ratingAvg'] }} ({{ d['ratingCount'] }})</b><span>Note moyenne</span></div>
    <div class="card stat"><b>{{ d['services'] }}</b><span>Services</span></div>
    <div class="card stat"><b>{{ d['products'] }}</b><span>Produits</span></div>
    <div class="card stat"><b>{{ d['projects'] }}</b><span>Réalisations</span></div>
    <div class="card stat"><b>{{ d['clients'] }}</b><span>Clients</span></div>
    <div class="card stat"><b>{{ d['reservationsPending'] }}</b><span>Réservations en attente</span></div>
    <div class="card stat"><b>{{ d['reservationsConfirmed'] }}</b><span>Réservations confirmées</span></div>
  </div>
  <div class="card" *ngIf="s() as d"><h3>Réalisations les plus vues</h3>
    <ol><li *ngFor="let p of d['topProjects']">{{ p.title }} — {{ p.views }} vues</li></ol>
    <p class="muted" *ngIf="!d['topProjects']?.length">Aucune réalisation publiée.</p></div>`
})
export class ProDashboardPage implements OnInit {
  private api = inject(Api);
  s = signal<Row | null>(null); none = signal(false);
  ngOnInit() { this.api.get<Row>('pro/me/stats').subscribe({ next: r => this.s.set(r), error: () => this.none.set(true) }); }
}

/* ------------------------------------------------------------------ QR OFFERIA PRO */
@Component({
  standalone: true, imports: [CommonModule, SpinnerComponent],
  template: `
  <h1>QR OFFERIA PRO</h1>
  <p>Ce QR code ouvre votre profil public. Imprimez-le sur vos cartes, véhicules ou devis.</p>
  <app-spinner *ngIf="!q() && !err()" />
  <p class="alert" *ngIf="err()">Créez d'abord votre profil professionnel.</p>
  <div class="card" *ngIf="q() as x">
    <img *ngIf="img()" [src]="img()" alt="QR code de votre profil" width="256" height="256">
    <p>Lien : <code>{{ x['url'] }}</code></p>
    <p>Statut : {{ x['active'] ? 'actif' : 'désactivé' }} · {{ x['downloads'] }} téléchargement(s)</p>
    <div class="row">
      <button class="btn" (click)="download()">Télécharger en PNG</button>
      <button class="btn ghost" (click)="toggle()">{{ x['active'] ? 'Désactiver' : 'Réactiver' }}</button>
      <button class="btn danger" (click)="regen()">Régénérer (l'ancien QR cessera de fonctionner)</button>
    </div>
  </div>`
})
export class QrPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  q = signal<Row | null>(null); img = signal(''); err = signal(false);
  ngOnInit() { this.load(); }
  load() {
    this.api.get<Row>('pro/me/qr').subscribe({ next: r => { this.q.set(r); this.preview(); }, error: () => this.err.set(true) });
  }
  preview() { this.api.blob('pro/me/qr.png', { size: 256 }).subscribe(b => { const old = this.img(); if (old) URL.revokeObjectURL(old); this.img.set(URL.createObjectURL(b)); }); }
  download() {
    this.api.blob('pro/me/qr.png', { size: 1024 }).subscribe(b => { const a = document.createElement('a'); a.href = URL.createObjectURL(b); a.download = 'offeria-pro-qr.png'; a.click(); URL.revokeObjectURL(a.href); this.load(); });
  }
  toggle() { this.api.post('pro/me/qr/active?value=' + !this.q()!['active']).subscribe({ next: () => this.load(), error: e => this.toast.error(Api.message(e)) }); }
  regen() { if (!confirm('Régénérer le QR ? Les anciens QR imprimés ne fonctionneront plus.')) return; this.api.post('pro/me/qr/regenerate').subscribe({ next: () => { this.toast.ok('QR régénéré.'); this.load(); }, error: e => this.toast.error(Api.message(e)) }); }
}

/* ------------------------------------------------------------------ stock */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, EmptyComponent, SpinnerComponent],
  template: `
  <h1>Stock</h1>
  <p class="muted">Chaque mouvement est tracé. Les quantités ne peuvent pas devenir négatives.</p>
  <app-spinner *ngIf="loading()" />
  <app-empty *ngIf="!loading() && !rows().length" text="Aucun produit. Créez d'abord un produit." />
  <div class="table-wrap" *ngIf="rows().length"><table class="tbl">
    <thead><tr><th>Produit</th><th>Quantité</th><th>Seuil d'alerte</th><th>Mouvement</th></tr></thead>
    <tbody><tr *ngFor="let r of rows()">
      <td data-l="Produit">{{ r['title'] }} <span class="pill warn" *ngIf="r['low']">Stock bas</span></td>
      <td data-l="Quantité">{{ r['quantity'] }}</td>
      <td data-l="Seuil"><input type="number" min="0" [(ngModel)]="r['lowStockThreshold']" (change)="threshold(r)" style="width:5rem"></td>
      <td class="acts" data-l="Mouvement">
        <input type="number" min="1" [(ngModel)]="r['_qty']" placeholder="Qté" style="width:5rem" aria-label="Quantité">
        <button class="btn sm ghost" (click)="move(r, 'IN')">Entrée</button>
        <button class="btn sm ghost" (click)="move(r, 'OUT')">Sortie</button>
        <button class="btn sm ghost" (click)="move(r, 'ADJUST')">Fixer</button>
      </td></tr></tbody></table></div>`
})
export class StockPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  rows = signal<Row[]>([]); loading = signal(true);
  ngOnInit() { this.load(); }
  load() { this.api.get<any>('pro/stock').subscribe({ next: r => { this.rows.set(Array.isArray(r) ? r : r.content ?? []); this.loading.set(false); }, error: e => { this.toast.error(Api.message(e)); this.loading.set(false); } }); }
  move(r: Row, type: string) {
    const q = Number(r['_qty']); if (!Number.isInteger(q) || q < 0) { this.toast.error('Quantité invalide.'); return; }
    this.api.post(`pro/stock/${r['productId']}/movements`, { type, quantity: q, reason: null, refCode: crypto.randomUUID() }).subscribe({ next: () => { this.toast.ok('Mouvement enregistré.'); this.load(); }, error: e => this.toast.error(Api.message(e)) });
  }
  threshold(r: Row) { this.api.put(`pro/stock/${r['productId']}/threshold`, { threshold: Number(r['lowStockThreshold']) }).subscribe({ next: () => this.toast.ok('Seuil enregistré.'), error: e => this.toast.error(Api.message(e)) }); }
}

/* ------------------------------------------------------------------ comptabilité simplifiée */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, SpinnerComponent],
  template: `
  <h1>Comptabilité simplifiée</h1>
  <form class="filters" (ngSubmit)="load()">
    <label class="fld inline">Du <input type="date" name="from" [(ngModel)]="from"></label>
    <label class="fld inline">Au <input type="date" name="to" [(ngModel)]="to"></label>
    <button class="btn ghost sm" type="submit">Calculer</button>
  </form>
  <app-spinner *ngIf="loading()" />
  <ng-container *ngIf="s() as d">
    <div class="grid stats">
      <div class="card stat"><b>{{ t(d['revenue']) }}</b><span>Recettes ({{ d['salesCount'] }} ventes)</span></div>
      <div class="card stat"><b>{{ t(d['expenses']) }}</b><span>Dépenses ({{ d['expensesCount'] }})</span></div>
      <div class="card stat"><b>{{ t(d['estimatedProfit']) }}</b><span>Bénéfice estimé</span></div>
    </div>
    <table class="tbl"><thead><tr><th>Mois</th><th>Recettes</th><th>Dépenses</th></tr></thead>
      <tbody><tr *ngFor="let m of d['byMonth']"><td>{{ m.month }}</td><td>{{ t(m.revenue) }}</td><td>{{ t(m.expenses) }}</td></tr></tbody></table>
    <p class="muted">{{ d['disclaimer'] }}</p>
  </ng-container>`
})
export class AccountingPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  s = signal<Row | null>(null); loading = signal(false); from = ''; to = ''; t = tnd;
  ngOnInit() { this.load(); }
  load() { this.loading.set(true); this.api.get<Row>('pro/accounting', { from: this.from, to: this.to }).subscribe({ next: r => { this.s.set(r); this.loading.set(false); }, error: e => { this.toast.error(Api.message(e)); this.loading.set(false); } }); }
}

/* ------------------------------------------------------------------ nouvelle vente */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, RouterLink],
  template: `
  <div class="page-head"><h1>Enregistrer une vente</h1><a class="btn ghost" routerLink="/pro/sales">← Ventes</a></div>
  <form class="card" (ngSubmit)="save()">
    <label class="fld">Client (nom)<input name="customerName" [(ngModel)]="v.customerName" maxlength="150"></label>
    <label class="fld">Produit n° (facultatif)<input type="number" name="productId" [(ngModel)]="v.productId"></label>
    <label class="fld">Quantité<input type="number" min="1" name="quantity" [(ngModel)]="v.quantity" required></label>
    <label class="fld">Prix unitaire (TND)<input type="number" min="0" step="0.001" name="unitPrice" [(ngModel)]="v.unitPrice" required></label>
    <label class="fld">Note<input name="note" [(ngModel)]="v.note" maxlength="2000"></label>
    <p class="muted">Une vente liée à un produit décrémente le stock. Les ventes déclarées ne donnent aucun point de fidélité.</p>
    <button class="btn" type="submit">Enregistrer</button>
  </form>`
})
export class SaleFormPage {
  private api = inject(Api); private toast = inject(ToastService); private router = inject(Router);
  v: Row = { quantity: 1, unitPrice: 0 };
  save() {
    const b = { ...this.v, productId: this.v['productId'] || null, refCode: crypto.randomUUID() };
    this.api.post('pro/sales', b).subscribe({ next: () => { this.toast.ok('Vente enregistrée.'); this.router.navigate(['/pro/sales']); }, error: e => this.toast.error(Api.message(e)) });
  }
}
export const _dd = dateOnly;
