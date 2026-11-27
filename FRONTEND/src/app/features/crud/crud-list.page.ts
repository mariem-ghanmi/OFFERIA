import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ENTITY_META, EntityMeta, FieldMeta } from '../../core/models/entity-meta';
import { Row, REFERENCE_PATHS, label, tnd, dateOnly, dateTime } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { RefCache } from '../../core/services/ref-cache.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService, EmptyComponent, PaginationComponent, SpinnerComponent, LabelPipe } from '../../shared/ui';

/** Liste générique pilotée par ENTITY_META : /mine (espace utilisateur/pro) ou ?all=true (administration). */
@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, EmptyComponent, PaginationComponent, SpinnerComponent, LabelPipe],
  template: `
  <div class="page-head">
    <h1>{{ title }}</h1>
    <a *ngIf="canCreate" class="btn" [routerLink]="base + '/new'">+ Nouveau</a>
  </div>
  <form class="filters" *ngIf="hasSearch" (ngSubmit)="reload()">
    <input name="q" [(ngModel)]="q" placeholder="Rechercher…" aria-label="Recherche">
    <button class="btn ghost sm" type="submit">Filtrer</button>
  </form>
  <app-spinner *ngIf="loading()" />
  <ng-container *ngIf="!loading()">
    <app-empty *ngIf="!rows().length" />
    <div class="table-wrap" *ngIf="rows().length">
      <table class="tbl">
        <thead><tr>
          <th *ngFor="let f of cols">{{ f.label }}</th>
          <th *ngIf="meta.statuses.length">Statut</th>
          <th>Actions</th>
        </tr></thead>
        <tbody>
          <tr *ngFor="let r of rows()">
            <td *ngFor="let f of cols" [attr.data-l]="f.label">{{ cell(r, f) }}</td>
            <td *ngIf="meta.statuses.length" data-l="Statut"><span class="pill" [class.warn]="r['status']==='SUSPENDED'">{{ r['status'] | lbl }}</span></td>
            <td class="acts" data-l="Actions">
              <a class="btn ghost sm" *ngIf="canEdit" [routerLink]="base + '/' + r['id']">Modifier</a>
              <a class="btn ghost sm" *ngFor="let l of links" [routerLink]="base + '/' + r['id'] + '/' + l.path">{{ l.label }}</a>
              <button class="btn ghost sm" *ngFor="let s of statusActions(r)" (click)="setStatus(r, s)">{{ statusVerb(s) }}</button>
              <button class="btn danger sm" *ngIf="canDelete" (click)="remove(r)">Supprimer</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <app-pagination [page]="page" [totalPages]="totalPages" (pageChange)="go($event)" />
  </ng-container>`
})
export class CrudListPage implements OnInit {
  private route = inject(ActivatedRoute); private api = inject(Api); private refs = inject(RefCache);
  private toast = inject(ToastService); private confirm = inject(ConfirmService); private router = inject(Router);
  meta!: EntityMeta; scope: 'mine' | 'admin' = 'mine'; base = ''; title = ''; links: { label: string; path: string }[] = [];
  cols: FieldMeta[] = []; hasSearch = false; canCreate = false; canEdit = true; canDelete = true;
  rows = signal<Row[]>([]); loading = signal(true); page = 0; totalPages = 0; q = '';
  private refMap: Record<string, Map<number, string>> = {};

  ngOnInit() {
    const d = this.route.snapshot.data;
    this.meta = ENTITY_META[d['key']];
    this.scope = d['scope'] ?? 'mine';
    this.base = d['base'];
    this.title = d['title'] ?? this.meta.plural;
    this.links = d['links'] ?? [];
    this.cols = this.meta.fields.filter(f => f.list);
    this.hasSearch = this.meta.fields.some(f => f.search);
    const full = this.meta.mode === 'full';
    const adminOnlyWrite = this.meta.adminWrite && this.scope !== 'admin';
    this.canCreate = full && !adminOnlyWrite;
    this.canEdit = full && !adminOnlyWrite;
    this.canDelete = full && !adminOnlyWrite;
    for (const f of this.cols.filter(c => c.kind === 'ref' && c.refPath && REFERENCE_PATHS.includes(c.refPath))) {
      this.refs.options(f.refPath!).subscribe(o => { this.refMap[f.name] = new Map(o.map(x => [x.id, x.label])); });
    }
    this.load();
  }

  reload() { this.page = 0; this.load(); }
  go(p: number) { this.page = p; this.load(); }

  load() {
    this.loading.set(true);
    const path = this.scope === 'admin' ? this.meta.path : this.meta.path + '/mine';
    this.api.page(path, { page: this.page, size: 20, q: this.q, all: this.scope === 'admin' ? true : undefined }).subscribe({
      next: p => { this.rows.set(p.content); this.totalPages = p.totalPages; this.loading.set(false); },
      error: e => { this.toast.error(Api.message(e)); this.loading.set(false); }
    });
  }

  cell(r: Row, f: FieldMeta): string {
    const v = r[f.name];
    if (v === null || v === undefined) return '';
    switch (f.kind) {
      case 'enum': return label(v);
      case 'bool': return v ? '✓' : '—';
      case 'date': return dateOnly(v);
      case 'datetime': return dateTime(v);
      case 'ref': return this.refMap[f.name]?.get(v) ?? '#' + v;
      case 'file': return '🖼️';
      case 'decimal': return /price|budget|amount|prix/i.test(f.name) ? tnd(v) : String(v);
      default: return String(v);
    }
  }

  statusActions(r: Row): string[] {
    const all = this.scope === 'admin' ? this.meta.statuses : this.meta.ownerStatuses;
    if (!all.length) return [];
    if (this.scope !== 'admin' && r['status'] === 'SUSPENDED') return [];
    return all.filter(s => s !== r['status']);
  }
  statusVerb(s: string): string {
    const m: Record<string, string> = { PUBLISHED: 'Publier', UNPUBLISHED: 'Dépublier', DRAFT: 'Brouillon', SOLD: 'Marquer vendu', SUSPENDED: 'Suspendre', OPEN: 'Rouvrir', CLOSED: 'Clôturer', HIDDEN: 'Masquer', CANCELLED: 'Annuler', GIVEN: 'Marquer donné', AVAILABLE: 'Rendre disponible' };
    return m[s] ?? label(s);
  }
  setStatus(r: Row, s: string) {
    this.api.patch(`${this.meta.path}/${r['id']}/status`, { status: s }).subscribe({
      next: () => { this.toast.ok('Statut mis à jour.'); this.load(); },
      error: e => this.toast.error(Api.message(e))
    });
  }
  async remove(r: Row) {
    if (!(await this.confirm.ask('Supprimer définitivement cet élément ?'))) return;
    this.api.delete(`${this.meta.path}/${r['id']}`).subscribe({
      next: () => { this.toast.ok('Élément supprimé.'); this.refs.invalidate(); this.load(); },
      error: e => this.toast.error(Api.message(e))
    });
  }
}
