import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { EmptyComponent, SpinnerComponent, StarsComponent, DateOnlyPipe } from '../../shared/ui';

@Component({
  standalone: true, imports: [CommonModule, FormsModule, EmptyComponent, SpinnerComponent, StarsComponent, DateOnlyPipe],
  template: `
  <h1>Avis reçus</h1>
  <p class="muted">Seuls les clients ayant réellement terminé une opération avec vous peuvent publier un avis. Vous pouvez répondre, pas les supprimer ; signalez un avis abusif à la modération.</p>
  <app-spinner *ngIf="loading()" />
  <app-empty *ngIf="!loading() && !rows().length" text="Aucun avis reçu." />
  <div class="card" *ngFor="let r of rows()">
    <app-stars [value]="r['rating']" /> <small class="muted">{{ r['createdAt'] | dd }}</small>
    <p>{{ r['commentText'] }}</p>
    <p *ngIf="r['proReply']"><strong>Votre réponse :</strong> {{ r['proReply'] }}</p>
    <form class="row" *ngIf="!r['proReply']" (ngSubmit)="reply(r)"><input [name]="'r' + r['id']" [(ngModel)]="r['_reply']" maxlength="2000" placeholder="Votre réponse publique"><button class="btn sm" type="submit">Répondre</button></form>
  </div>`
})
export class ProReviewsPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  rows = signal<Row[]>([]); loading = signal(true);
  ngOnInit() {
    this.api.page('pro/profiles/mine', { size: 1 }).subscribe({
      next: p => {
        if (!p.content.length) { this.loading.set(false); return; }
        this.api.page('reviews', { profileId: p.content[0]['id'], size: 50 }).subscribe({ next: r => { this.rows.set(r.content); this.loading.set(false); }, error: () => this.loading.set(false) });
      }, error: () => this.loading.set(false)
    });
  }
  reply(r: Row) { this.api.post(`reviews/${r['id']}/reply`, { reply: r['_reply'] }).subscribe({ next: x => { r['proReply'] = x['proReply'] ?? r['_reply']; this.toast.ok('Réponse publiée.'); }, error: e => this.toast.error(Api.message(e)) }); }
}
