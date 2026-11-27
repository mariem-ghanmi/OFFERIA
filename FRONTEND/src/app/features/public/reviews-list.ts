import { Component, Input, OnChanges, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { DateOnlyPipe, StarsComponent } from '../../shared/ui';

@Component({
  selector: 'app-reviews', standalone: true, imports: [CommonModule, StarsComponent, DateOnlyPipe],
  template: `
  <section class="card">
    <h3>Avis clients</h3>
    <p class="muted" *ngIf="!rows().length">Aucun avis pour le moment.</p>
    <div class="review" *ngFor="let r of rows()">
      <app-stars [value]="r['rating']" />
      <small class="muted"> {{ r['createdAt'] | dd }} <span class="pill ok" *ngIf="r['verified']">Opération vérifiée</span></small>
      <p *ngIf="r['commentText']">{{ r['commentText'] }}</p>
      <p class="reply" *ngIf="r['proReply']"><strong>Réponse du professionnel :</strong> {{ r['proReply'] }}</p>
    </div>
  </section>`
})
export class ReviewsListComponent implements OnChanges {
  private api = inject(Api);
  @Input() filter: Record<string, any> = {};
  rows = signal<Row[]>([]);
  ngOnChanges() { this.api.page('reviews', { ...this.filter, size: 20 }).subscribe({ next: p => this.rows.set(p.content), error: () => {} }); }
}
