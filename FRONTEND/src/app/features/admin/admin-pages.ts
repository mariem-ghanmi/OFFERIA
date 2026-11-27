import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent } from '../../shared/ui';

const NAMES: Record<string, string> = {
  users: 'Utilisateurs', activeUsers: 'Comptes actifs', suspendedUsers: 'Comptes suspendus', products: 'Produits', services: 'Services', professionals: 'Profils pro',
  pendingVerifications: 'Vérifications en attente', openReports: 'Signalements ouverts', openSuspicious: 'Alertes suspectes ouvertes', reviews: 'Avis'
};

@Component({
  standalone: true, imports: [CommonModule, SpinnerComponent],
  template: `
  <h1>Tableau de bord d'administration</h1>
  <app-spinner *ngIf="!d()" />
  <div class="grid stats" *ngIf="d() as s"><div class="card stat" *ngFor="let k of keys(s)"><b>{{ s[k] }}</b><span>{{ names[k] || k }}</span></div></div>`
})
export class AdminDashboardPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  d = signal<Row | null>(null); names = NAMES;
  keys(s: Row) { return Object.keys(s); }
  ngOnInit() { this.api.get<Row>('admin/dashboard').subscribe({ next: r => this.d.set(r), error: e => this.toast.error(Api.message(e)) }); }
}

@Component({
  standalone: true, imports: [CommonModule, FormsModule, SpinnerComponent],
  template: `
  <h1>Paramètres de la plateforme</h1>
  <p class="muted">Chaque modification est journalisée. Les valeurs sont des nombres ou des booléens selon le paramètre.</p>
  <app-spinner *ngIf="loading()" />
  <table class="tbl" *ngIf="!loading()"><thead><tr><th>Clé</th><th>Valeur</th><th>Description</th><th></th></tr></thead>
    <tbody><tr *ngFor="let s of rows()"><td>{{ s['key'] }}</td><td><input [name]="s['key']" [(ngModel)]="s['value']" maxlength="2000"></td><td>{{ s['description'] }}</td>
      <td><button class="btn sm" (click)="save(s)">Enregistrer</button></td></tr></tbody></table>`
})
export class AdminSettingsPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  rows = signal<Row[]>([]); loading = signal(true);
  ngOnInit() { this.api.get<Row[]>('admin/settings').subscribe({ next: r => { this.rows.set(r); this.loading.set(false); }, error: e => { this.toast.error(Api.message(e)); this.loading.set(false); } }); }
  save(s: Row) { this.api.put('admin/settings/' + encodeURIComponent(s['key']), { value: s['value'] }).subscribe({ next: () => this.toast.ok('Paramètre enregistré.'), error: e => this.toast.error(Api.message(e)) }); }
}
