import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { DateTimePipe, EmptyComponent, LabelPipe, PaginationComponent, SpinnerComponent } from '../../shared/ui';

/* ------------------------------------------------------------------ notifications */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, RouterLink, DateTimePipe, EmptyComponent, PaginationComponent, SpinnerComponent],
  template: `
  <div class="page-head"><h1>Notifications</h1><button class="btn ghost" (click)="readAll()">Tout marquer comme lu</button></div>
  <label class="check"><input type="checkbox" [(ngModel)]="unreadOnly" (change)="reload()"> Non lues seulement</label>
  <app-spinner *ngIf="loading()" />
  <app-empty *ngIf="!loading() && !rows().length" text="Aucune notification." />
  <div class="card notif" *ngFor="let n of rows()" [class.unread]="!n['readAt']">
    <b>{{ n['title'] }}</b> <span class="muted">{{ n['createdAt'] | dt }}</span>
    <p *ngIf="n['body']">{{ n['body'] }}</p>
    <div class="row">
      <a *ngIf="n['linkUrl']" class="btn sm ghost" [routerLink]="n['linkUrl']" (click)="read(n)">Ouvrir</a>
      <button *ngIf="!n['readAt']" class="btn sm ghost" (click)="read(n)">Marquer comme lu</button>
      <button class="btn sm danger" (click)="remove(n)">Supprimer</button>
    </div>
  </div>
  <app-pagination [page]="page" [totalPages]="totalPages" (pageChange)="go($event)" />
  <div class="card" *ngIf="prefs().length">
    <h3>Préférences</h3>
    <p class="muted">Les SMS ne sont pas disponibles : aucun fournisseur SMS n'est configuré. Les e-mails sont envoyés seulement si le serveur d'e-mail est configuré (sinon ils apparaissent dans la boîte de développement).</p>
    <table class="tbl"><thead><tr><th>Type</th><th>Dans l'application</th><th>E-mail</th></tr></thead>
      <tbody><tr *ngFor="let p of prefs()"><td>{{ p['type'] }}</td>
        <td><input type="checkbox" [(ngModel)]="p['inApp']"></td><td><input type="checkbox" [(ngModel)]="p['email']"></td></tr></tbody></table>
    <button class="btn" (click)="savePrefs()">Enregistrer</button>
  </div>`
})
export class NotificationsPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  rows = signal<Row[]>([]); prefs = signal<Row[]>([]); loading = signal(true); page = 0; totalPages = 0; unreadOnly = false;
  ngOnInit() { this.load(); this.api.get<Row[]>('notifications/preferences').subscribe(p => this.prefs.set(p)); }
  reload() { this.page = 0; this.load(); }
  go(p: number) { this.page = p; this.load(); }
  load() {
    this.loading.set(true);
    this.api.page('notifications', { page: this.page, size: 20, unreadOnly: this.unreadOnly }).subscribe({
      next: p => { this.rows.set(p.content); this.totalPages = p.totalPages; this.loading.set(false); },
      error: e => { this.toast.error(Api.message(e)); this.loading.set(false); }
    });
  }
  read(n: Row) { if (!n['readAt']) this.api.post(`notifications/${n['id']}/read`).subscribe(() => { n['readAt'] = new Date().toISOString(); }); }
  readAll() { this.api.post('notifications/read-all').subscribe(() => this.load()); }
  remove(n: Row) { this.api.delete('notifications/' + n['id']).subscribe(() => this.load()); }
  savePrefs() { this.api.put('notifications/preferences', this.prefs()).subscribe({ next: () => this.toast.ok('Préférences enregistrées.'), error: e => this.toast.error(Api.message(e)) }); }
}

/* ------------------------------------------------------------------ messagerie */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, RouterLink, DateTimePipe, EmptyComponent, SpinnerComponent],
  template: `
  <h1>Messagerie</h1>
  <div class="msg-layout">
    <aside class="card">
      <app-spinner *ngIf="loading()" />
      <app-empty *ngIf="!loading() && !convs().length" text="Aucune conversation." />
      <a class="conv" *ngFor="let c of convs()" [routerLink]="['/account/messages', c['id']]" [class.on]="c['id']===currentId()">
        <b>{{ c['otherName'] }}</b> <span class="pill" *ngIf="c['unread']">{{ c['unread'] }}</span>
        <small class="muted">{{ c['lastMessage'] }}</small>
      </a>
    </aside>
    <section class="card" *ngIf="currentId()">
      <div class="row"><button class="btn ghost sm" (click)="toggleBlock()">{{ blocked() ? 'Débloquer' : 'Bloquer cet utilisateur' }}</button></div>
      <div class="thread">
        <div class="bubble" *ngFor="let m of messages()" [class.mine]="m['mine']"><span>{{ m['body'] }}</span><small>{{ m['createdAt'] | dt }}</small></div>
        <app-empty *ngIf="!messages().length" text="Aucun message." />
      </div>
      <form class="row" (ngSubmit)="send()">
        <input name="body" [(ngModel)]="body" maxlength="2000" placeholder="Votre message…" aria-label="Message" required>
        <button class="btn" type="submit" [disabled]="!body.trim()">Envoyer</button>
      </form>
    </section>
  </div>`
})
export class MessagesPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService); private route = inject(ActivatedRoute); private router = inject(Router);
  convs = signal<Row[]>([]); messages = signal<Row[]>([]); currentId = signal<number | null>(null); loading = signal(true); body = '';
  ngOnInit() {
    this.route.paramMap.subscribe(p => { const id = p.get('id'); this.currentId.set(id ? Number(id) : null); if (id) this.loadThread(); });
    this.loadConvs();
  }
  loadConvs() { this.api.get<Row[]>('conversations').subscribe({ next: c => { this.convs.set(c); this.loading.set(false); }, error: () => this.loading.set(false) }); }
  loadThread() {
    const id = this.currentId(); if (!id) return;
    this.api.page('conversations/' + id + '/messages', { size: 100 }).subscribe({
      next: p => { this.messages.set([...p.content].reverse()); this.api.post(`conversations/${id}/read`).subscribe(() => this.loadConvs()); },
      error: e => { this.toast.error(Api.message(e)); this.router.navigate(['/account/messages']); }
    });
  }
  blocked(): boolean { return !!this.convs().find(c => c['id'] === this.currentId())?.['blocked']; }
  send() {
    const id = this.currentId(); if (!id || !this.body.trim()) return;
    this.api.post('conversations/' + id + '/messages', { body: this.body }).subscribe({ next: () => { this.body = ''; this.loadThread(); }, error: e => this.toast.error(Api.message(e)) });
  }
  toggleBlock() {
    const c = this.convs().find(x => x['id'] === this.currentId()); if (!c) return;
    const call = c['blocked'] ? this.api.delete('blocks/' + c['otherUserId']) : this.api.post('blocks/' + c['otherUserId']);
    call.subscribe({ next: () => { this.toast.ok(c['blocked'] ? 'Utilisateur débloqué.' : 'Utilisateur bloqué.'); this.loadConvs(); }, error: e => this.toast.error(Api.message(e)) });
  }
}

/* ------------------------------------------------------------------ favoris */
@Component({
  standalone: true, imports: [CommonModule, RouterLink, EmptyComponent, SpinnerComponent, LabelPipe],
  template: `
  <h1>Mes favoris</h1>
  <app-spinner *ngIf="loading()" />
  <app-empty *ngIf="!loading() && !rows().length" text="Aucun favori pour le moment." />
  <div class="card" *ngFor="let f of rows()">
    <span class="pill">{{ f['targetType'] | lbl }}</span>
    <a [routerLink]="link(f)" *ngIf="f['available']"><b>{{ f['title'] }}</b></a>
    <b *ngIf="!f['available']" class="muted">{{ f['title'] }} (indisponible)</b>
    <span class="muted"> {{ f['subtitle'] }}</span>
    <button class="btn sm danger" (click)="remove(f)">Retirer</button>
  </div>`
})
export class FavoritesPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  rows = signal<Row[]>([]); loading = signal(true);
  ngOnInit() { this.load(); }
  load() { this.api.get<Row[]>('favorites').subscribe({ next: r => { this.rows.set(r); this.loading.set(false); }, error: () => this.loading.set(false) }); }
  link(f: Row): string[] { return f['targetType'] === 'PRODUCT' ? ['/products', f['targetId']] : f['targetType'] === 'SERVICE' ? ['/services', f['targetId']] : ['/pros']; }
  remove(f: Row) { this.api.delete('favorites', { targetType: f['targetType'], targetId: f['targetId'] }).subscribe({ next: () => this.load(), error: e => this.toast.error(Api.message(e)) }); }
}

/* ------------------------------------------------------------------ fidélité et récompenses */
@Component({
  standalone: true, imports: [CommonModule, DateTimePipe, EmptyComponent, SpinnerComponent],
  template: `
  <h1>Fidélité</h1>
  <app-spinner *ngIf="!acc()" />
  <div class="card" *ngIf="acc() as a">
    <p><b>{{ a['balance'] }}</b> points disponibles · niveau <span class="pill">{{ a['level'] }}</span></p>
    <p class="muted" *ngIf="a['nextLevel']">Encore {{ a['pointsToNextLevel'] }} points (cumulés) pour atteindre {{ a['nextLevel'] }}.</p>
    <p class="muted">Les points récompensent des actions vérifiées (inscription confirmée, avis vérifié, rendez-vous terminé), dans la limite d'un plafond quotidien. Aucune valeur monétaire.</p>
  </div>
  <h3>Historique</h3>
  <app-empty *ngIf="!tx().length" text="Aucun mouvement." />
  <table class="tbl" *ngIf="tx().length"><thead><tr><th>Date</th><th>Motif</th><th>Points</th></tr></thead>
    <tbody><tr *ngFor="let t of tx()"><td>{{ t['createdAt'] | dt }}</td><td>{{ t['reason'] }}</td><td>{{ t['points'] }}</td></tr></tbody></table>`
})
export class LoyaltyPage implements OnInit {
  private api = inject(Api);
  acc = signal<Row | null>(null); tx = signal<Row[]>([]);
  ngOnInit() { this.api.get<Row>('loyalty').subscribe(a => this.acc.set(a)); this.api.get<any>('loyalty/transactions', { size: 50 }).subscribe(r => this.tx.set(Array.isArray(r) ? r : r.content ?? [])); }
}

@Component({
  standalone: true, imports: [CommonModule, DateTimePipe, EmptyComponent, SpinnerComponent],
  template: `
  <h1>Récompenses</h1>
  <p class="muted">Catalogue de démonstration : aucune valeur monétaire.</p>
  <app-spinner *ngIf="loading()" />
  <div class="grid">
    <div class="card" *ngFor="let r of rewards()">
      <h3>{{ r['title'] }}</h3><p>{{ r['description'] }}</p>
      <p><b>{{ r['costPoints'] }}</b> points · niveau min. {{ r['minLevel'] }} · stock {{ r['stock'] }}</p>
      <button class="btn" (click)="redeem(r)" [disabled]="!r['stock']">Échanger</button>
    </div>
  </div>
  <h3>Mes échanges de points</h3>
  <app-empty *ngIf="!mine().length" text="Aucun échange." />
  <table class="tbl" *ngIf="mine().length"><thead><tr><th>Date</th><th>Récompense</th><th>Points</th><th>Statut</th><th>Code</th></tr></thead>
    <tbody><tr *ngFor="let m of mine()"><td>{{ m['createdAt'] | dt }}</td><td>{{ m['rewardTitle'] }}</td><td>{{ m['pointsSpent'] }}</td><td>{{ m['status'] }}</td><td>{{ m['code'] }}</td></tr></tbody></table>`
})
export class RewardsPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  rewards = signal<Row[]>([]); mine = signal<Row[]>([]); loading = signal(true);
  ngOnInit() { this.load(); }
  load() {
    this.api.page('rewards', { size: 50, active: true }).subscribe({ next: p => { this.rewards.set(p.content); this.loading.set(false); }, error: () => this.loading.set(false) });
    this.api.get<any>('loyalty/redemptions').subscribe(r => this.mine.set(Array.isArray(r) ? r : r.content ?? []));
  }
  redeem(r: Row) { this.api.post(`loyalty/rewards/${r['id']}/redeem`).subscribe({ next: () => { this.toast.ok('Récompense demandée.'); this.load(); }, error: e => this.toast.error(Api.message(e)) }); }
}
