import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Api } from '../../core/services/api.service';
import { SpinnerComponent } from '../../shared/ui';
import { CommonModule } from '@angular/common';

/** Cible du QR Code : résout le jeton public puis redirige vers le profil. */
@Component({
  standalone: true, imports: [CommonModule, RouterLink, SpinnerComponent],
  template: `<app-spinner *ngIf="!msg()" /><div class="empty" *ngIf="msg()"><h1>{{ msg() }}</h1><a class="btn" routerLink="/pros">Chercher un professionnel</a></div>`
})
export class QrRedirectPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private router = inject(Router);
  msg = signal('');
  ngOnInit() {
    this.api.get<{ slug: string }>('public/qr/' + this.route.snapshot.paramMap.get('token')).subscribe({
      next: r => this.router.navigate(['/pros', r.slug], { replaceUrl: true }),
      error: e => this.msg.set(e.status === 410 ? 'Ce profil professionnel est désactivé.' : 'QR Code inconnu ou expiré.')
    });
  }
}
