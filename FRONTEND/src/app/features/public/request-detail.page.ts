import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PublicUser, Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService, GalleryComponent, LabelPipe, ReportDialogComponent, SpinnerComponent, StarsComponent, TndPipe, DateOnlyPipe } from '../../shared/ui';

@Component({
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, GalleryComponent, ReportDialogComponent, TndPipe, LabelPipe, DateOnlyPipe, SpinnerComponent, StarsComponent],
  template: `
  <app-spinner *ngIf="!r()" />
  <ng-container *ngIf="r() as x">
    <div class="detail">
      <app-gallery entity="SearchRequest" [parentId]="x['id']" />
      <div class="detail-info">
        <h1>{{ x['title'] }} <span class="pill warn" *ngIf="x['urgent']">Urgent</span></h1>
        <div class="tags"><span class="pill">{{ x['needType'] | lbl }}</span><span class="pill">{{ x['status'] | lbl }}</span>
          <span class="pill" *ngIf="x['expiresAt']">Expire le {{ x['expiresAt'] | dd }}</span></div>
        <div class="price" *ngIf="x['budgetMin']!=null || x['budgetMax']!=null">Budget : {{ x['budgetMin'] | tnd }} – {{ x['budgetMax'] | tnd }}</div>
        <p class="pre">{{ x['description'] }}</p>
        <div class="card seller" *ngIf="owner() as o"><strong>{{ o.displayName }}</strong>
          <a *ngIf="o.professionalSlug" [routerLink]="['/pros', o.professionalSlug]"> (profil)</a></div>
        <app-report targetType="REQUEST" [targetId]="x['id']" />
      </div>
    </div>

    <!-- Propriétaire : comparaison des propositions -->
    <section class="card" *ngIf="isOwner()">
      <h2>Propositions reçues ({{ offers().length }})</h2>
      <p class="muted" *ngIf="!offers().length">Aucune proposition pour le moment.</p>
      <div class="table-wrap" *ngIf="offers().length">
        <table class="tbl">
          <thead><tr><th>Professionnel</th><th><button class="lnk" (click)="sortBy='price'">Prix ↕</button></th><th><button class="lnk" (click)="sortBy='days'">Délai ↕</button></th><th>Avis</th><th>Détails</th><th>Statut</th><th></th></tr></thead>
          <tbody><tr *ngFor="let o of sorted()">
            <td data-l="Professionnel"><a *ngIf="o['senderSlug']" [routerLink]="['/pros', o['senderSlug']]">{{ o['senderName'] }}</a><span *ngIf="!o['senderSlug']">{{ o['senderName'] }}</span></td>
            <td data-l="Prix">{{ o['price'] | tnd }}</td>
            <td data-l="Délai">{{ o['estimatedDurationDays'] ? o['estimatedDurationDays'] + ' j' : '—' }}</td>
            <td data-l="Avis"><app-stars [value]="o['senderRating']" /></td>
            <td data-l="Détails">{{ o['description'] }}<div class="muted sm" *ngIf="o['conditions']">Conditions : {{ o['conditions'] }}</div><div class="muted sm" *ngIf="o['validUntil']">Valable jusqu'au {{ o['validUntil'] | dd }}</div></td>
            <td data-l="Statut"><span class="pill">{{ o['status'] | lbl }}</span></td>
            <td class="acts"><ng-container *ngIf="o['status']==='PENDING' && x['status']==='OPEN'">
              <button class="btn sm" (click)="decide(o,'accept')">Accepter</button><button class="btn danger sm" (click)="decide(o,'reject')">Refuser</button></ng-container></td>
          </tr></tbody>
        </table>
      </div>
    </section>

    <!-- Visiteur : envoyer une proposition -->
    <ng-container *ngIf="!isOwner() && x['status']==='OPEN'">
      <section class="card" *ngIf="auth.isAuth(); else login">
        <h2>Envoyer une proposition</h2>
        <form [formGroup]="form" (ngSubmit)="send()" class="form">
          <label class="fld">Prix proposé (TND)*<input type="number" step="0.01" min="0" formControlName="price"></label>
          <label class="fld">Délai estimé (jours)<input type="number" min="0" formControlName="estimatedDurationDays"></label>
          <label class="fld wide">Description*<textarea rows="4" formControlName="description" maxlength="5000"></textarea></label>
          <label class="fld">Disponibilité<input formControlName="availability" maxlength="200"></label>
          <label class="fld">Valable jusqu'au<input type="date" formControlName="validUntil"></label>
          <label class="fld wide">Conditions<textarea rows="2" formControlName="conditions"></textarea></label>
          <div class="wide"><button class="btn" type="submit" [disabled]="form.invalid || busy()">Envoyer ma proposition</button></div>
        </form>
        <h3 *ngIf="offers().length">Mes propositions</h3>
        <div *ngFor="let o of offers()" class="row between"><span>{{ o['price'] | tnd }} – {{ o['status'] | lbl }}</span>
          <button class="btn ghost sm" *ngIf="o['status']==='PENDING'" (click)="decide(o,'withdraw')">Retirer</button></div>
      </section>
      <ng-template #login><p class="card"><a routerLink="/login" [queryParams]="{returnUrl: '/requests/' + x['id']}">Connectez-vous</a> pour répondre à cette demande.</p></ng-template>
    </ng-container>`
})
export class RequestDetailPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private router = inject(Router); private toast = inject(ToastService);
  private fb = inject(FormBuilder); private confirm = inject(ConfirmService); auth = inject(AuthService);
  r = signal<Row | null>(null); owner = signal<PublicUser | null>(null); offers = signal<Row[]>([]); busy = signal(false); sortBy: 'price' | 'days' = 'price';
  form = this.fb.group({ price: [null as number | null, [Validators.required, Validators.min(0)]], estimatedDurationDays: [null as number | null],
    description: ['', Validators.required], availability: [''], conditions: [''], validUntil: [''] });
  isOwner = () => this.auth.user()?.id === this.r()?.['ownerId'];
  sorted = () => [...this.offers()].sort((a, b) => this.sortBy === 'price' ? a['price'] - b['price'] : (a['estimatedDurationDays'] ?? 9999) - (b['estimatedDurationDays'] ?? 9999));
  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    this.api.get<Row>('requests/' + id).subscribe({
      next: r => { this.r.set(r); this.api.get<PublicUser[]>('users/public', { ids: r['ownerId'] }).subscribe(u => this.owner.set(u[0] ?? null)); this.loadOffers(); },
      error: e => { this.toast.error(Api.message(e)); this.router.navigateByUrl('/requests'); }
    });
  }
  loadOffers() {
    if (!this.auth.isAuth()) return;
    this.api.get<Row[]>('offers/request/' + this.r()!['id']).subscribe({ next: l => this.offers.set(l), error: () => {} });
  }
  send() {
    this.busy.set(true);
    const v: any = { ...this.form.value, requestId: this.r()!['id'] };
    for (const k of Object.keys(v)) if (v[k] === '') v[k] = null;
    this.api.post('offers', v).subscribe({
      next: () => { this.toast.ok('Proposition envoyée.'); this.form.reset(); this.busy.set(false); this.loadOffers(); },
      error: e => { this.toast.error(Api.message(e)); this.busy.set(false); }
    });
  }
  async decide(o: Row, action: 'accept' | 'reject' | 'withdraw') {
    if (action === 'accept' && !(await this.confirm.ask('Accepter cette proposition ? Les autres seront refusées et la demande clôturée.'))) return;
    this.api.post(`offers/${o['id']}/${action}`).subscribe({
      next: () => { this.toast.ok('Mise à jour effectuée.'); this.api.get<Row>('requests/' + this.r()!['id']).subscribe(r => this.r.set(r)); this.loadOffers(); },
      error: e => this.toast.error(Api.message(e))
    });
  }
}
