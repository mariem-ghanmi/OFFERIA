import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { EmptyComponent, SpinnerComponent, TndPipe } from '../../shared/ui';

/** Résultats de recherche : une section par type (produits, services, professionnels, demandes, réalisations). */
@Component({
  standalone: true, imports: [CommonModule, RouterLink, EmptyComponent, SpinnerComponent, TndPipe],
  template: `
  <h1>Résultats pour « {{ q }} »</h1>
  <app-spinner *ngIf="loading()" />
  <ng-container *ngIf="!loading()">
    <app-empty *ngIf="!total()" text="Aucun résultat. Essayez d'autres mots-clés ou publiez une demande « Je cherche… »." />
    <section *ngFor="let s of sections()" class="card">
      <div class="page-head"><h2>{{ s.title }} ({{ s.total }})</h2><a [routerLink]="s.more" [queryParams]="{q: q}">Voir tout →</a></div>
      <ul class="plain"><li *ngFor="let r of s.rows"><a [routerLink]="s.link(r)">{{ r['title'] || r['displayName'] }}</a>
        <span class="muted" *ngIf="r['price']!=null"> — {{ r['price'] | tnd }}</span><span class="muted" *ngIf="r['headline']"> — {{ r['headline'] }}</span></li></ul>
    </section>
  </ng-container>`
})
export class SearchPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute);
  q = ''; loading = signal(true); sections = signal<{ title: string; total: number; rows: Row[]; more: string; link: (r: Row) => any[] }[]>([]);
  total = () => this.sections().reduce((a, s) => a + s.total, 0);
  ngOnInit() {
    this.route.queryParamMap.subscribe(m => { this.q = m.get('q') ?? ''; this.run(); });
  }
  run() {
    this.loading.set(true);
    const defs = [
      { title: 'Produits', path: 'products', more: '/products', link: (r: Row) => ['/products', r['id']] },
      { title: 'Services', path: 'services', more: '/services', link: (r: Row) => ['/services', r['id']] },
      { title: 'Professionnels', path: 'pro/search', more: '/pros', link: (r: Row) => ['/pros', r['slug']] },
      { title: 'Demandes', path: 'requests', more: '/requests', link: (r: Row) => ['/requests', r['id']] },
      { title: 'Réalisations', path: 'pro/projects', more: '/pros', link: (r: Row) => ['/pros'] }
    ];
    const out: any[] = []; let pending = defs.length;
    for (const d of defs) {
      this.api.page(d.path, { q: this.q, size: 5 }).subscribe({
        next: p => { if (p.totalElements) out.push({ title: d.title, total: p.totalElements, rows: p.content, more: d.more, link: d.link }); if (--pending === 0) this.done(out, defs); },
        error: () => { if (--pending === 0) this.done(out, defs); }
      });
    }
  }
  private done(out: any[], defs: any[]) {
    out.sort((a, b) => defs.findIndex(d => d.title === a.title) - defs.findIndex(d => d.title === b.title));
    this.sections.set(out); this.loading.set(false);
  }
}
