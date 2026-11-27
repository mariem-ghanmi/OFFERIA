import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PublicUser, Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { FavoriteButtonComponent, GalleryComponent, LabelPipe, ReportDialogComponent, SpinnerComponent, TndPipe } from '../../shared/ui';
import { ReviewsListComponent } from './reviews-list';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, GalleryComponent, FavoriteButtonComponent, ReportDialogComponent, TndPipe, LabelPipe, SpinnerComponent, ReviewsListComponent],
  template: `
  <app-spinner *ngIf="!p()" />
  <div *ngIf="p() as x" class="detail">
    <app-gallery entity="Product" [parentId]="x['id']" />
    <div class="detail-info">
      <h1>{{ x['title'] }}</h1>
      <div class="price big">{{ x['price'] | tnd }}</div>
      <div class="tags"><span class="pill">{{ x['itemCondition'] | lbl }}</span><span class="pill">{{ x['deliveryMode'] | lbl }}</span><span class="pill">Quantité : {{ x['quantity'] }}</span></div>
      <p class="muted" *ngIf="x['usageNote']">{{ x['usageNote'] }}</p>
      <p class="pre">{{ x['description'] }}</p>
      <div class="card seller" *ngIf="seller() as s">
        <strong>{{ s.displayName }}</strong> <span class="pill ok" *ngIf="s.verified">✓ Vérifié</span>
        <div *ngIf="s.phone">Tél. : {{ s.phone }}</div><div *ngIf="s.email">E-mail : {{ s.email }}</div>
        <a *ngIf="s.professionalSlug" [routerLink]="['/pros', s.professionalSlug]">Voir le profil professionnel</a>
      </div>
      <div class="row">
        <button class="btn" (click)="contact()" *ngIf="!mine()">Contacter le vendeur</button>
        <app-fav type="PRODUCT" [targetId]="x['id']" />
        <app-report targetType="PRODUCT" [targetId]="x['id']" />
        <a class="btn ghost" *ngIf="mine()" routerLink="/account/products">Gérer mes produits</a>
      </div>
    </div>
  </div>
  <app-reviews *ngIf="p()" [filter]="{productId: p()!['id']}" />`
})
export class ProductDetailPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private auth = inject(AuthService);
  private router = inject(Router); private toast = inject(ToastService);
  p = signal<Row | null>(null); seller = signal<PublicUser | null>(null);
  mine = () => this.auth.user()?.id === this.p()?.['ownerId'];
  ngOnInit() {
    this.api.get<Row>('products/' + this.route.snapshot.paramMap.get('id')).subscribe({
      next: r => { this.p.set(r); this.api.get<PublicUser[]>('users/public', { ids: r['ownerId'] }).subscribe(u => this.seller.set(u[0] ?? null)); },
      error: e => { this.toast.error(Api.message(e)); this.router.navigateByUrl('/products'); }
    });
  }
  contact() {
    if (!this.auth.isAuth()) { this.router.navigate(['/login'], { queryParams: { returnUrl: this.router.url } }); return; }
    this.api.post('conversations', { recipientId: this.p()!['ownerId'], contextType: 'PRODUCT', contextId: this.p()!['id'] }).subscribe({
      next: (c: any) => this.router.navigate(['/account/messages'], { queryParams: { c: c.id } }), error: e => this.toast.error(Api.message(e))
    });
  }
}
