import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { BeforeAfterComponent, DateOnlyPipe, FavoriteButtonComponent, GalleryComponent, LabelPipe, ReportDialogComponent, SpinnerComponent, StarsComponent, TndPipe } from '../../shared/ui';
import { ReviewsListComponent } from './reviews-list';

/** Profil professionnel public (cible du QR Code OFFERIA PRO) : portfolio, réalisations, avant/après, avis, services, produits. */
@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, BeforeAfterComponent, FavoriteButtonComponent, GalleryComponent, ReportDialogComponent, SpinnerComponent, StarsComponent, TndPipe, LabelPipe, DateOnlyPipe, ReviewsListComponent],
  template: `
  <app-spinner *ngIf="!b() && !gone()" />
  <div class="empty" *ngIf="gone()"><h1>Profil indisponible</h1><p>Ce profil professionnel n'est plus accessible.</p><a class="btn" routerLink="/pros">Chercher un professionnel</a></div>
  <ng-container *ngIf="b() as x">
    <section class="card pro-head">
      <div class="avatar">{{ x['profile']['displayName'].slice(0,2).toUpperCase() }}</div>
      <div>
        <h1>{{ x['profile']['displayName'] }} <span class="pill ok" *ngIf="x['profile']['verified']">✓ Profil vérifié</span></h1>
        <p class="muted">{{ x['profile']['headline'] }}</p>
        <app-stars [value]="x['profile']['ratingAvg']" [count]="x['profile']['ratingCount']" />
        <div class="tags"><span class="pill" *ngIf="x['profile']['experienceYears']!=null">{{ x['profile']['experienceYears'] }} an(s) d'expérience</span>
          <span class="pill" *ngIf="x['profile']['serviceZone']">{{ x['profile']['serviceZone'] }}</span></div>
        <div *ngIf="x['profile']['contactPhone']">Tél. : {{ x['profile']['contactPhone'] }}</div>
        <div *ngIf="x['profile']['contactEmail']">E-mail : {{ x['profile']['contactEmail'] }}</div>
        <div class="row"><app-fav type="PROFILE" [targetId]="x['profile']['id']" /><app-report targetType="USER" [targetId]="x['profile']['userId']" />
          <button class="btn ghost sm" (click)="share()">Partager le profil</button></div>
      </div>
    </section>
    <section class="card" *ngIf="x['profile']['description']"><h2>Présentation</h2><p class="pre">{{ x['profile']['description'] }}</p>
      <div class="chips"><span class="chip" *ngFor="let s of x['skills']">{{ s['name'] }}</span></div></section>
    <section *ngIf="x['services']?.length"><h2>Services proposés</h2>
      <div class="grid cards"><a class="card item" *ngFor="let s of x['services']" [routerLink]="['/services', s['id']]"><div class="item-body"><h3>{{ s['title'] }}</h3><div class="price" *ngIf="s['price']!=null">{{ s['price'] | tnd }}</div></div></a></div></section>
    <section *ngIf="x['products']?.length"><h2>Produits</h2>
      <div class="grid cards"><a class="card item" *ngFor="let p of x['products']" [routerLink]="['/products', p['id']]"><div class="item-body"><h3>{{ p['title'] }}</h3><div class="price">{{ p['price'] | tnd }}</div></div></a></div></section>
    <section *ngIf="x['projects']?.length"><h2>Portfolio et réalisations</h2>
      <div class="card" *ngFor="let p of x['projects']">
        <h3>{{ p['title'] }}</h3>
        <div class="muted sm"><span *ngIf="p['completedOn']">{{ p['completedOn'] | dd }} · </span><span *ngIf="p['location']">{{ p['location'] }} · </span><span *ngIf="p['durationDays']">{{ p['durationDays'] }} jour(s) · </span><span *ngIf="p['priceIndicative']!=null">≈ {{ p['priceIndicative'] | tnd }}</span></div>
        <p class="pre">{{ p['description'] }}</p><p class="pre" *ngIf="p['resultDescription']"><strong>Résultat :</strong> {{ p['resultDescription'] }}</p>
        <div class="muted sm" *ngIf="p['skillsUsed']">Compétences : {{ p['skillsUsed'] }}</div>
        <app-gallery entity="ProfessionalProject" [parentId]="p['id']" />
      </div></section>
    <section *ngIf="x['beforeAfter']?.length"><h2>Avant / Après</h2>
      <div class="grid cards"><div class="card" *ngFor="let ba of x['beforeAfter']"><app-before-after [before]="ba['beforeFileId']" [after]="ba['afterFileId']" />
        <div class="item-body"><h3>{{ ba['title'] }}</h3><p>{{ ba['description'] }}</p><small class="muted" *ngIf="ba['doneOn']">{{ ba['doneOn'] | dd }}</small></div></div></div></section>
    <section class="card" *ngIf="x['availabilities']?.length"><h2>Disponibilités</h2>
      <ul class="plain"><li *ngFor="let a of x['availabilities']">{{ days[a['dayOfWeek']-1] }} : {{ a['startTime'] }} – {{ a['endTime'] }}</li></ul></section>
    <app-reviews [filter]="{profileId: x['profile']['id']}" />
  </ng-container>`
})
export class ProPublicPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private toast = inject(ToastService);
  b = signal<Row | null>(null); gone = signal(false);
  days = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];
  ngOnInit() {
    this.api.get<Row>('public/pro/' + this.route.snapshot.paramMap.get('slug')).subscribe({ next: r => this.b.set(r), error: () => this.gone.set(true) });
  }
  share() {
    const url = location.href;
    if (navigator.share) navigator.share({ title: 'OFFERIA', url }).catch(() => {});
    else navigator.clipboard?.writeText(url).then(() => this.toast.ok('Lien copié dans le presse-papiers.'));
  }
}
