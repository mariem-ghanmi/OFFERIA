import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PublicUser, Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { FavoriteButtonComponent, GalleryComponent, LabelPipe, ReportDialogComponent, SpinnerComponent, TndPipe } from '../../shared/ui';
import { ReviewsListComponent } from './reviews-list';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterLink, GalleryComponent, FavoriteButtonComponent, ReportDialogComponent, TndPipe, LabelPipe, SpinnerComponent, ReviewsListComponent],
  template: `
  <app-spinner *ngIf="!s()" />
  <div *ngIf="s() as x" class="detail">
    <app-gallery entity="ServiceListing" [parentId]="x['id']" />
    <div class="detail-info">
      <h1>{{ x['title'] }}</h1>
      <div class="price big" *ngIf="x['price']!=null">{{ x['price'] | tnd }} <small>({{ x['priceType'] | lbl }})</small></div>
      <div class="price big" *ngIf="x['price']==null">{{ x['priceType'] | lbl }}</div>
      <div class="tags"><span class="pill" *ngIf="x['estimatedDurationMin']">{{ x['estimatedDurationMin'] }} min</span><span class="pill" *ngIf="x['serviceZone']">{{ x['serviceZone'] }}</span></div>
      <p class="pre">{{ x['description'] }}</p>
      <div class="card seller" *ngIf="provider() as pr">
        <strong>{{ pr.displayName }}</strong> <span class="pill ok" *ngIf="pr.verified">✓ Vérifié</span>
        <a *ngIf="pr.professionalSlug" [routerLink]="['/pros', pr.professionalSlug]"> Voir le profil et le portfolio</a>
      </div>
      <div class="row"><app-fav type="SERVICE" [targetId]="x['id']" /><app-report targetType="SERVICE" [targetId]="x['id']" /></div>
    </div>
  </div>
  <div class="two-col" *ngIf="s() as x">
    <section class="card" *ngIf="provider()?.professionalProfileId as pid">
      <h3>Réserver</h3>
      <p class="muted" *ngIf="!auth.isAuth()"><a routerLink="/login" [queryParams]="{returnUrl: '/services/' + x['id']}">Connectez-vous</a> pour réserver.</p>
      <ng-container *ngIf="auth.isAuth() && !isOwner()">
        <label class="fld">Date<input type="date" [min]="today" [(ngModel)]="date" (ngModelChange)="loadSlots(pid)"></label>
        <div class="slots" *ngIf="date"><button type="button" class="chip" *ngFor="let t of slots()" [class.on]="t===slot" (click)="slot=t">{{ t }}</button>
          <span class="muted" *ngIf="loadedSlots && !slots().length">Aucun créneau disponible ce jour-là.</span></div>
        <label class="fld">Précisions (facultatif)<textarea rows="3" [(ngModel)]="note" maxlength="2000"></textarea></label>
        <button class="btn" [disabled]="!slot || busy()" (click)="book()">Demander la réservation</button>
        <small class="hint">Le prestataire doit confirmer. Les disponibilités sont vérifiées côté serveur.</small>
      </ng-container>
    </section>
    <section class="card" *ngIf="auth.isAuth() && !isOwner()">
      <h3>Demander un devis</h3>
      <form [formGroup]="quote" (ngSubmit)="sendQuote()">
        <label class="fld">Votre besoin<textarea rows="4" formControlName="message" maxlength="2000"></textarea></label>
        <label class="fld">Date souhaitée<input type="date" formControlName="desiredDate"></label>
        <button class="btn" type="submit" [disabled]="quote.invalid || busy()">Envoyer la demande de devis</button>
      </form>
    </section>
  </div>
  <app-reviews *ngIf="s()" [filter]="{serviceId: s()!['id']}" />`
})
export class ServiceDetailPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private router = inject(Router);
  private toast = inject(ToastService); private fb = inject(FormBuilder); auth = inject(AuthService);
  s = signal<Row | null>(null); provider = signal<PublicUser | null>(null); slots = signal<string[]>([]); busy = signal(false);
  date = ''; slot = ''; note = ''; loadedSlots = false; today = new Date().toISOString().slice(0, 10);
  quote = this.fb.group({ message: ['', [Validators.required, Validators.maxLength(2000)]], desiredDate: [''] });
  isOwner = () => this.auth.user()?.id === this.s()?.['ownerId'];
  ngOnInit() {
    this.api.get<Row>('services/' + this.route.snapshot.paramMap.get('id')).subscribe({
      next: r => { this.s.set(r); this.api.get<PublicUser[]>('users/public', { ids: r['ownerId'] }).subscribe(u => this.provider.set(u[0] ?? null)); },
      error: e => { this.toast.error(Api.message(e)); this.router.navigateByUrl('/services'); }
    });
  }
  loadSlots(pid: number) {
    this.slot = ''; this.loadedSlots = false;
    if (!this.date) return;
    this.api.get<string[]>(`public/slots`, { profileId: pid, serviceId: this.s()!['id'], date: this.date }).subscribe({
      next: l => { this.slots.set(l); this.loadedSlots = true; }, error: e => this.toast.error(Api.message(e))
    });
  }
  book() {
    this.busy.set(true);
    this.api.post('reservations', { serviceId: this.s()!['id'], startAt: `${this.date}T${this.slot}:00`, description: this.note || null }).subscribe({
      next: () => { this.toast.ok('Demande de réservation envoyée au prestataire.'); this.busy.set(false); this.router.navigateByUrl('/account/reservations'); },
      error: e => { this.toast.error(Api.message(e)); this.busy.set(false); }
    });
  }
  sendQuote() {
    this.busy.set(true);
    const v = this.quote.value;
    this.api.post('quotes', { serviceId: this.s()!['id'], message: v.message, desiredDate: v.desiredDate || null }).subscribe({
      next: () => { this.toast.ok('Demande de devis envoyée.'); this.busy.set(false); this.quote.reset(); },
      error: e => { this.toast.error(Api.message(e)); this.busy.set(false); }
    });
  }
}
