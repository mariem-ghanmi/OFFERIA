import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Row, label } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { EmptyComponent, SpinnerComponent } from '../../shared/ui';

/** Calendrier hebdomadaire : rendez-vous confirmés ou en attente, jour par jour (7 jours glissants par pas de semaine). */
@Component({
  standalone: true, imports: [CommonModule, EmptyComponent, SpinnerComponent],
  template: `
  <div class="page-head"><h1>Calendrier</h1>
    <div class="row"><button class="btn ghost sm" (click)="shift(-7)">← Semaine précédente</button><button class="btn ghost sm" (click)="shift(7)">Semaine suivante →</button></div></div>
  <p class="muted">Du {{ from }} au {{ to }}. Les disponibilités se règlent dans Disponibilités / Indisponibilités.</p>
  <app-spinner *ngIf="loading()" />
  <div class="grid cal" *ngIf="!loading()">
    <div class="card" *ngFor="let d of days()">
      <h4>{{ d.label }}</h4>
      <p class="muted" *ngIf="!d.items.length">Libre</p>
      <div *ngFor="let r of d.items" class="cal-item"><b>{{ time(r['startAt']) }}–{{ time(r['endAt']) }}</b> {{ r['serviceTitle'] }}<br><small>{{ r['clientName'] }} · {{ lbl(r['status']) }}</small></div>
    </div>
  </div>`
})
export class CalendarPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  start = this.monday(new Date()); from = ''; to = ''; loading = signal(true); days = signal<{ label: string; items: Row[] }[]>([]); lbl = label;
  ngOnInit() { this.load(); }
  monday(d: Date): Date { const x = new Date(d); const k = (x.getDay() + 6) % 7; x.setDate(x.getDate() - k); x.setHours(0, 0, 0, 0); return x; }
  iso(d: Date): string { return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`; }
  shift(n: number) { this.start = new Date(this.start.getTime() + n * 86400000); this.load(); }
  time(v: string): string { return String(v).substring(11, 16); }
  load() {
    this.loading.set(true);
    const end = new Date(this.start.getTime() + 6 * 86400000);
    this.from = this.iso(this.start); this.to = this.iso(end);
    this.api.get<Row[]>('reservations/calendar', { from: this.from, to: this.to }).subscribe({
      next: rows => {
        const out = [];
        for (let i = 0; i < 7; i++) {
          const d = new Date(this.start.getTime() + i * 86400000); const k = this.iso(d);
          out.push({ label: d.toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' }), items: rows.filter(r => String(r['startAt']).startsWith(k)).sort((a, b) => String(a['startAt']).localeCompare(String(b['startAt']))) });
        }
        this.days.set(out); this.loading.set(false);
      },
      error: e => { this.toast.error(Api.message(e)); this.loading.set(false); }
    });
  }
}
