import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Row, dateOnly, dateTime, label, tnd } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService, EmptyComponent, PaginationComponent, SpinnerComponent } from '../../shared/ui';

export interface DtColumn { key: string; label: string; type?: 'text' | 'lbl' | 'dt' | 'dd' | 'tnd' | 'bool'; }
export interface DtAction { label: string; path: string; method?: 'POST' | 'PUT' | 'PATCH' | 'DELETE'; whenField?: string; whenIn?: string[];
  prompt?: { field: string; label: string }; fixed?: Record<string, any>; confirm?: string; danger?: boolean; }
export interface DtFilter { param: string; label: string; options?: string[]; }

/** Table pilotée par la configuration de route, pour les endpoints non CRUD (administration, gestion pro). */
@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, EmptyComponent, PaginationComponent, SpinnerComponent],
  template: `
  <div class="page-head"><h1>{{ title }}</h1></div>
  <p class="muted" *ngIf="intro">{{ intro }}</p>
  <form class="filters" *ngIf="filters.length" (ngSubmit)="reload()">
    <label *ngFor="let f of filters" class="fld inline">{{ f.label }}
      <select *ngIf="f.options" [name]="f.param" [(ngModel)]="fv[f.param]"><option value="">Tous</option><option *ngFor="let o of f.options" [value]="o">{{ lbl(o) }}</option></select>
      <input *ngIf="!f.options" [name]="f.param" [(ngModel)]="fv[f.param]">
    </label>
    <button class="btn ghost sm" type="submit">Filtrer</button>
  </form>
  <app-spinner *ngIf="loading()" />
  <ng-container *ngIf="!loading()">
    <app-empty *ngIf="!rows().length" />
    <div class="table-wrap" *ngIf="rows().length">
      <table class="tbl">
        <thead><tr><th *ngFor="let c of columns">{{ c.label }}</th><th *ngIf="actions.length">Actions</th></tr></thead>
        <tbody>
          <tr *ngFor="let r of rows()">
            <td *ngFor="let c of columns" [attr.data-l]="c.label">{{ cell(r, c) }}</td>
            <td class="acts" *ngIf="actions.length" data-l="Actions">
              <ng-container *ngFor="let a of actions">
                <button *ngIf="show(r, a)" class="btn sm" [class.danger]="a.danger" [class.ghost]="!a.danger" (click)="run(r, a)">{{ a.label }}</button>
              </ng-container>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <app-pagination [page]="page" [totalPages]="totalPages" (pageChange)="go($event)" />
  </ng-container>`
})
export class DataTablePage implements OnInit {
  private route = inject(ActivatedRoute); private api = inject(Api); private toast = inject(ToastService); private confirm = inject(ConfirmService);
  title = ''; intro = ''; endpoint = ''; columns: DtColumn[] = []; actions: DtAction[] = []; filters: DtFilter[] = []; paged = true;
  fv: Record<string, string> = {}; rows = signal<Row[]>([]); loading = signal(true); page = 0; totalPages = 0; lbl = label;
  ngOnInit() {
    const d = this.route.snapshot.data;
    this.title = d['title']; this.intro = d['intro'] ?? ''; this.endpoint = d['endpoint']; this.columns = d['columns'];
    this.actions = d['actions'] ?? []; this.filters = d['filters'] ?? []; this.paged = d['paged'] !== false;
    this.load();
  }
  reload() { this.page = 0; this.load(); }
  go(p: number) { this.page = p; this.load(); }
  load() {
    this.loading.set(true);
    this.api.get<any>(this.endpoint, { ...this.fv, page: this.paged ? this.page : undefined, size: this.paged ? 20 : undefined }).subscribe({
      next: r => {
        if (Array.isArray(r)) { this.rows.set(r); this.totalPages = 0; } else { this.rows.set(r.content ?? []); this.totalPages = r.totalPages ?? 0; }
        this.loading.set(false);
      },
      error: e => { this.toast.error(Api.message(e)); this.loading.set(false); }
    });
  }
  cell(r: Row, c: DtColumn): string {
    const v = r[c.key];
    if (v === null || v === undefined) return '';
    switch (c.type) {
      case 'lbl': return label(v); case 'dt': return dateTime(v); case 'dd': return dateOnly(v); case 'tnd': return tnd(v);
      case 'bool': return v ? '✓' : '—'; default: return String(v);
    }
  }
  show(r: Row, a: DtAction): boolean { return !a.whenField || (a.whenIn ?? []).includes(String(r[a.whenField])); }
  async run(r: Row, a: DtAction) {
    if (a.confirm && !(await this.confirm.ask(a.confirm))) return;
    let body: Record<string, any> = { ...(a.fixed ?? {}) };
    if (a.prompt) {
      const v = window.prompt(a.prompt.label);
      if (v === null) return;
      body[a.prompt.field] = v;
    }
    const path = this.endpoint.split('?')[0] + '/' + a.path.replace('{id}', String(r['id']));
    const m = a.method ?? 'POST';
    const call = m === 'DELETE' ? this.api.delete(path) : m === 'PUT' ? this.api.put(path, body) : m === 'PATCH' ? this.api.patch(path, body) : this.api.post(path, body);
    call.subscribe({ next: () => { this.toast.ok('Action effectuée.'); this.load(); }, error: e => this.toast.error(Api.message(e)) });
  }
}
