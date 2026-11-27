import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PublicUser, Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { GalleryComponent, LabelPipe, ReportDialogComponent, SpinnerComponent, TndPipe } from '../../shared/ui';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, GalleryComponent, LabelPipe, TndPipe, SpinnerComponent, ReportDialogComponent],
  template: `
  <app-spinner *ngIf="!x()" />
  <ng-container *ngIf="x() as e">
    <div class="detail">
      <app-gallery entity="Product" [parentId]="e['offeredProductId']" />
      <div class="detail-info">
        <h1>{{ e['title'] }}</h1><span class="pill">{{ e['status'] | lbl }}</span>
        <p class="muted" *ngIf="product()">Produit proposé : <a [routerLink]="['/products', product()!['id']]">{{ product()!['title'] }}</a> ({{ product()!['price'] | tnd }})</p>
        <h3>Recherché en échange</h3><p class="pre">{{ e['wantedDescription'] }}</p>
        <div class="card seller" *ngIf="owner() as o"><strong>{{ o.displayName }}</strong></div>
        <app-report targetType="PRODUCT" [targetId]="e['offeredProductId']" />
      </div>
    </div>
    <section class="card" *ngIf="isOwner()">
      <h2>Propositions reçues</h2><p class="muted" *ngIf="!props().length">Aucune proposition.</p>
      <div class="row between" *ngFor="let p of props()"><span>Produit #{{ p['proposedProductId'] }} — {{ p['message'] }} <span class="pill">{{ p['status'] | lbl }}</span></span>
        <span *ngIf="p['status']==='PENDING'"><button class="btn sm" (click)="act(p,'accept')">Accepter</button> <button class="btn danger sm" (click)="act(p,'reject')">Refuser</button></span></div>
    </section>
    <section class="card" *ngIf="!isOwner() && e['status']==='OPEN'">
      <h2>Proposer un échange</h2>
      <p *ngIf="!auth.isAuth()"><a routerLink="/login" [queryParams]="{returnUrl: '/exchanges/' + e['id']}">Connectez-vous</a> pour proposer un produit.</p>
      <ng-container *ngIf="auth.isAuth()">
        <label class="fld">Votre produit<select [(ngModel)]="productId"><option [ngValue]="null">— choisir —</option><option *ngFor="let p of mine()" [ngValue]="p['id']">{{ p['title'] }}</option></select></label>
        <p class="muted" *ngIf="!mine().length">Vous n'avez pas encore de produit. <a routerLink="/account/products/new">En créer un</a>.</p>
        <label class="fld">Message<textarea rows="3" [(ngModel)]="message" maxlength="2000"></textarea></label>
        <button class="btn" [disabled]="!productId" (click)="send()">Envoyer la proposition</button>
      </ng-container>
    </section>
  </ng-container>`
})
export class ExchangeDetailPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private router = inject(Router); private toast = inject(ToastService); auth = inject(AuthService);
  x = signal<Row | null>(null); owner = signal<PublicUser | null>(null); product = signal<Row | null>(null); props = signal<Row[]>([]); mine = signal<Row[]>([]);
  productId: number | null = null; message = '';
  isOwner = () => this.auth.user()?.id === this.x()?.['ownerId'];
  ngOnInit() {
    this.api.get<Row>('exchanges/' + this.route.snapshot.paramMap.get('id')).subscribe({
      next: r => {
        this.x.set(r);
        this.api.get<PublicUser[]>('users/public', { ids: r['ownerId'] }).subscribe(u => this.owner.set(u[0] ?? null));
        this.api.get<Row>('products/' + r['offeredProductId']).subscribe({ next: p => this.product.set(p), error: () => {} });
        if (this.auth.isAuth()) {
          if (this.isOwner()) this.loadProps(); else this.api.page('products/mine', { size: 100 }).subscribe(p => this.mine.set(p.content.filter(i => i['status'] !== 'SUSPENDED')));
        }
      },
      error: e => { this.toast.error(Api.message(e)); this.router.navigateByUrl('/exchanges'); }
    });
  }
  loadProps() { this.api.get<Row[]>(`exchanges/${this.x()!['id']}/proposals`).subscribe(l => this.props.set(l)); }
  send() {
    this.api.post('exchange-proposals', { exchangeId: this.x()!['id'], proposedProductId: this.productId, message: this.message || null }).subscribe({
      next: () => { this.toast.ok('Proposition envoyée.'); this.message = ''; }, error: e => this.toast.error(Api.message(e))
    });
  }
  act(p: Row, a: string) {
    this.api.post(`exchange-proposals/${p['id']}/${a}`).subscribe({ next: () => { this.toast.ok('Mise à jour effectuée.'); this.loadProps(); }, error: e => this.toast.error(Api.message(e)) });
  }
}
