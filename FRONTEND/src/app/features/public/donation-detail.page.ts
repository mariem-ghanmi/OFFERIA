import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PublicUser, Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { DateOnlyPipe, GalleryComponent, LabelPipe, SpinnerComponent } from '../../shared/ui';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, GalleryComponent, LabelPipe, DateOnlyPipe, SpinnerComponent],
  template: `
  <app-spinner *ngIf="!x()" />
  <ng-container *ngIf="x() as d">
    <div class="detail">
      <app-gallery entity="Donation" [parentId]="d['id']" />
      <div class="detail-info"><h1>{{ d['title'] }}</h1><span class="pill">{{ d['status'] | lbl }}</span>
        <p class="muted" *ngIf="d['availableUntil']">Disponible jusqu'au {{ d['availableUntil'] | dd }}</p><p class="pre">{{ d['description'] }}</p>
        <div class="card seller" *ngIf="owner() as o"><strong>{{ o.displayName }}</strong></div></div>
    </div>
    <section class="card" *ngIf="isOwner()">
      <h2>Demandes de récupération</h2><p class="muted" *ngIf="!reqs().length">Aucune demande.</p>
      <div class="row between" *ngFor="let r of reqs()"><span>Demandeur #{{ r['requesterId'] }} — {{ r['message'] }} <span class="pill">{{ r['status'] | lbl }}</span></span>
        <span *ngIf="r['status']==='PENDING'"><button class="btn sm" (click)="act(r,'accept')">Accepter</button> <button class="btn danger sm" (click)="act(r,'reject')">Refuser</button></span></div>
    </section>
    <section class="card" *ngIf="!isOwner() && d['status']==='AVAILABLE'">
      <h2>Demander ce don</h2>
      <p *ngIf="!auth.isAuth()"><a routerLink="/login" [queryParams]="{returnUrl: '/donations/' + d['id']}">Connectez-vous</a> pour faire une demande.</p>
      <ng-container *ngIf="auth.isAuth()"><label class="fld">Message<textarea rows="3" [(ngModel)]="message" maxlength="2000"></textarea></label>
        <button class="btn" (click)="send()">Envoyer ma demande</button></ng-container>
    </section>
  </ng-container>`
})
export class DonationDetailPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private router = inject(Router); private toast = inject(ToastService); auth = inject(AuthService);
  x = signal<Row | null>(null); owner = signal<PublicUser | null>(null); reqs = signal<Row[]>([]); message = '';
  isOwner = () => this.auth.user()?.id === this.x()?.['ownerId'];
  ngOnInit() {
    this.api.get<Row>('donations/' + this.route.snapshot.paramMap.get('id')).subscribe({
      next: r => { this.x.set(r); this.api.get<PublicUser[]>('users/public', { ids: r['ownerId'] }).subscribe(u => this.owner.set(u[0] ?? null)); if (this.auth.isAuth() && this.isOwner()) this.loadReqs(); },
      error: e => { this.toast.error(Api.message(e)); this.router.navigateByUrl('/donations'); }
    });
  }
  loadReqs() { this.api.get<Row[]>(`donations/${this.x()!['id']}/requests`).subscribe(l => this.reqs.set(l)); }
  send() { this.api.post('donation-requests', { donationId: this.x()!['id'], message: this.message || null }).subscribe({ next: () => { this.toast.ok('Demande envoyée.'); this.message = ''; }, error: e => this.toast.error(Api.message(e)) }); }
  act(r: Row, a: string) { this.api.post(`donation-requests/${r['id']}/${a}`).subscribe({ next: () => { this.toast.ok('Mise à jour effectuée.'); this.loadReqs(); }, error: e => this.toast.error(Api.message(e)) }); }
}
