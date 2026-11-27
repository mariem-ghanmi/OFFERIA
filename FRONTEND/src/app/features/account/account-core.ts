import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ENTITY_META } from '../../core/models/entity-meta';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Option, RefCache } from '../../core/services/ref-cache.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService, DateTimePipe, EmptyComponent, LabelPipe, PaginationComponent, SpinnerComponent, UploadFieldComponent } from '../../shared/ui';

/* ------------------------------------------------------------------ tableau de bord */
@Component({
  standalone: true, imports: [CommonModule, RouterLink, SpinnerComponent],
  template: `
  <h1>Bonjour {{ auth.user()?.firstName }} 👋</h1>
  <div class="alert" *ngIf="auth.user() && !auth.user()!.emailVerified">Votre adresse e-mail n'est pas encore confirmée : la publication d'annonces nécessite une adresse confirmée. <button class="lnk" (click)="resend()">Renvoyer le lien</button></div>
  <app-spinner *ngIf="!d()" />
  <div class="grid stats" *ngIf="d() as s">
    <a class="card stat" routerLink="/account/products"><b>{{ s['products'] }}</b><span>Produits</span></a>
    <a class="card stat" routerLink="/account/services"><b>{{ s['services'] }}</b><span>Services</span></a>
    <a class="card stat" routerLink="/account/requests"><b>{{ s['requests'] }}</b><span>Demandes</span></a>
    <a class="card stat" routerLink="/account/offers"><b>{{ s['offersSent'] }}</b><span>Offres envoyées</span></a>
    <a class="card stat" routerLink="/account/requests"><b>{{ s['offersReceived'] }}</b><span>Offres reçues</span></a>
    <a class="card stat" routerLink="/account/reservations"><b>{{ s['reservations'] }}</b><span>Réservations</span></a>
    <a class="card stat" routerLink="/account/favorites"><b>{{ s['favorites'] }}</b><span>Favoris</span></a>
    <a class="card stat" routerLink="/account/notifications"><b>{{ s['unreadNotifications'] }}</b><span>Notifications non lues</span></a>
    <a class="card stat" routerLink="/account/messages"><b>{{ s['unreadMessages'] }}</b><span>Messages non lus</span></a>
    <a class="card stat" routerLink="/account/loyalty"><b>{{ s['loyaltyBalance'] }}</b><span>Points ({{ s['loyaltyLevel'] }})</span></a>
  </div>`
})
export class AccountDashboardPage implements OnInit {
  auth = inject(AuthService); private api = inject(Api); private toast = inject(ToastService);
  d = signal<Row | null>(null);
  ngOnInit() { this.api.get<Row>('me/dashboard').subscribe({ next: r => this.d.set(r), error: e => this.toast.error(Api.message(e)) }); }
  resend() { this.api.post('auth/resend-verification', { email: this.auth.user()!.email }).subscribe(() => this.toast.ok('Si l\'adresse n\'est pas confirmée, un nouveau lien a été envoyé.')); }
}

/* ------------------------------------------------------------------ profil */
@Component({
  standalone: true, imports: [CommonModule, ReactiveFormsModule, UploadFieldComponent, SpinnerComponent],
  template: `
  <h1>Mon profil</h1>
  <app-spinner *ngIf="loading()" />
  <form *ngIf="!loading()" [formGroup]="form" (ngSubmit)="save()" class="card form">
    <div class="alert" *ngIf="error()">{{ error() }}</div>
    <div class="fld wide"><label>Photo de profil</label><app-upload [value]="form.value.avatarFileId ?? null" (valueChange)="form.patchValue({avatarFileId: $event})" /></div>
    <label class="fld">Prénom*<input formControlName="firstName"></label>
    <label class="fld">Nom*<input formControlName="lastName"></label>
    <label class="fld">Téléphone<input formControlName="phone" inputmode="tel"><small class="hint">Numéro tunisien à 8 chiffres. Modifier le numéro annule sa vérification.</small></label>
    <label class="fld">Date de naissance<input type="date" formControlName="birthDate"></label>
    <label class="fld">Gouvernorat<select formControlName="governorateId" (change)="onGov()"><option [ngValue]="null">—</option><option *ngFor="let o of govs" [ngValue]="o.id">{{ o.label }}</option></select></label>
    <label class="fld">Ville<select formControlName="cityId"><option [ngValue]="null">—</option><option *ngFor="let o of cities" [ngValue]="o.id">{{ o.label }}</option></select></label>
    <label class="fld wide">Adresse<input formControlName="address"></label>
    <label class="fld wide">À propos<textarea rows="4" formControlName="bio"></textarea></label>
    <label class="fld">Visibilité du profil<select formControlName="profileVisibility"><option value="PUBLIC">Public</option><option value="REGISTERED">Membres connectés</option><option value="PRIVATE">Privé</option></select></label>
    <label class="fld">Langue<select formControlName="locale"><option value="fr">Français</option><option value="ar">العربية (bientôt)</option><option value="en">English</option></select></label>
    <label class="check"><input type="checkbox" formControlName="showPhone"> Afficher mon téléphone sur mon profil</label>
    <label class="check"><input type="checkbox" formControlName="showEmail"> Afficher mon e-mail sur mon profil</label>
    <div class="row end wide"><button class="btn" type="submit" [disabled]="busy()">Enregistrer</button></div>
  </form>`
})
export class ProfilePage implements OnInit {
  private fb = inject(FormBuilder); private api = inject(Api); private auth = inject(AuthService); private refs = inject(RefCache); private toast = inject(ToastService);
  form = this.fb.group({ firstName: ['', Validators.required], lastName: ['', Validators.required], phone: [''], bio: [''], address: [''],
    governorateId: [null as number | null], cityId: [null as number | null], birthDate: [''], showPhone: [false], showEmail: [false],
    profileVisibility: ['PUBLIC'], locale: ['fr'], avatarFileId: [null as number | null] });
  govs: Option[] = []; cities: Option[] = []; loading = signal(true); busy = signal(false); error = signal('');
  ngOnInit() {
    this.refs.options('governorates').subscribe(o => this.govs = o);
    this.api.get<Row>('me/profile').subscribe({
      next: p => {
        const u = this.auth.user()!;
        this.form.patchValue({ firstName: u.firstName, lastName: u.lastName, phone: u.phone ?? '', bio: p['bio'], address: p['address'], governorateId: p['governorateId'],
          cityId: p['cityId'], birthDate: p['birthDate'] ?? '', showPhone: p['showPhone'], showEmail: p['showEmail'], profileVisibility: p['profileVisibility'], locale: p['locale'], avatarFileId: p['avatarFileId'] });
        if (p['governorateId']) this.refs.options('cities', { governorateId: p['governorateId'] }).subscribe(o => this.cities = o);
        this.loading.set(false);
      }, error: e => { this.error.set(Api.message(e)); this.loading.set(false); }
    });
  }
  onGov() { this.form.patchValue({ cityId: null }); const g = this.form.value.governorateId; this.cities = []; if (g) this.refs.options('cities', { governorateId: g }).subscribe(o => this.cities = o); }
  save() {
    this.busy.set(true); this.error.set('');
    const v: any = { ...this.form.value };
    for (const k of Object.keys(v)) if (v[k] === '') v[k] = null;
    this.api.put('me', v).subscribe({
      next: () => { this.toast.ok('Profil enregistré.'); this.busy.set(false); this.auth.reloadUser().subscribe(); },
      error: e => { this.error.set(Api.message(e)); this.busy.set(false); }
    });
  }
}

/* ------------------------------------------------------------------ sécurité */
@Component({
  standalone: true, imports: [CommonModule, ReactiveFormsModule, DateTimePipe, PaginationComponent, LabelPipe, EmptyComponent],
  template: `
  <h1>Sécurité du compte</h1>
  <form class="card form" [formGroup]="form" (ngSubmit)="change()">
    <h3 class="wide">Changer mon mot de passe</h3>
    <div class="alert wide" *ngIf="error()">{{ error() }}</div>
    <label class="fld">Mot de passe actuel<input type="password" formControlName="currentPassword" autocomplete="current-password"></label>
    <label class="fld">Nouveau mot de passe<input type="password" formControlName="newPassword" autocomplete="new-password"><small class="hint">10 caractères minimum, avec majuscule, minuscule, chiffre et caractère spécial.</small></label>
    <div class="row end wide"><button class="btn" [disabled]="form.invalid || busy()">Modifier</button></div>
  </form>
  <div class="card"><h3>Fermer toutes mes sessions</h3><p>Vous serez déconnecté de tous vos appareils.</p><button class="btn danger" (click)="logoutAll()">Se déconnecter partout</button></div>
  <h2>Historique de sécurité</h2>
  <app-empty *ngIf="!events().length" text="Aucun événement." />
  <div class="table-wrap" *ngIf="events().length"><table class="tbl"><thead><tr><th>Date</th><th>Événement</th><th>Gravité</th><th>Détail</th><th>Adresse IP</th></tr></thead>
    <tbody><tr *ngFor="let e of events()"><td data-l="Date">{{ e['createdAt'] | dt }}</td><td data-l="Événement">{{ e['type'] }}</td><td data-l="Gravité"><span class="pill" [class.warn]="e['severity']!=='INFO'">{{ e['severity'] | lbl }}</span></td><td data-l="Détail">{{ e['detail'] }}</td><td data-l="IP">{{ e['ipAddress'] }}</td></tr></tbody></table></div>
  <app-pagination [page]="page" [totalPages]="totalPages" (pageChange)="load($event)" />`
})
export class SecurityPage implements OnInit {
  private fb = inject(FormBuilder); private api = inject(Api); private toast = inject(ToastService); private auth = inject(AuthService); private confirm = inject(ConfirmService);
  form = this.fb.group({ currentPassword: ['', Validators.required], newPassword: ['', [Validators.required, Validators.minLength(10)]] });
  events = signal<Row[]>([]); page = 0; totalPages = 0; busy = signal(false); error = signal('');
  ngOnInit() { this.load(0); }
  load(p: number) { this.page = p; this.api.page('me/security-events', { page: p, size: 15 }).subscribe(r => { this.events.set(r.content); this.totalPages = r.totalPages; }); }
  change() {
    this.busy.set(true); this.error.set('');
    this.api.put('me/password', this.form.value).subscribe({ next: () => { this.toast.ok('Mot de passe modifié. Vos autres sessions ont été fermées.'); this.form.reset(); this.busy.set(false); this.load(0); }, error: e => { this.error.set(Api.message(e)); this.busy.set(false); } });
  }
  async logoutAll() {
    if (!(await this.confirm.ask('Fermer toutes vos sessions, y compris celle-ci ?'))) return;
    this.api.post('auth/logout-all').subscribe({ next: () => { this.auth.clear(); location.href = '/login'; }, error: e => this.toast.error(Api.message(e)) });
  }
}

/* ------------------------------------------------------------------ sessions */
@Component({
  standalone: true, imports: [CommonModule, DateTimePipe, EmptyComponent],
  template: `
  <div class="page-head"><h1>Sessions et appareils</h1><button class="btn ghost" (click)="revokeOthers()">Fermer les autres sessions</button></div>
  <p class="muted">Les appareils sont identifiés de façon approximative à partir du navigateur et de l'adresse IP : ce n'est pas une preuve d'identité.</p>
  <app-empty *ngIf="!rows().length" />
  <div class="card row between" *ngFor="let s of rows()">
    <div><strong>{{ s['userAgent'] || 'Navigateur inconnu' }}</strong> <span class="pill ok" *ngIf="s['current']">Cette session</span>
      <div class="muted sm">IP {{ s['ipAddress'] }} · connecté le {{ s['createdAt'] | dt }} · dernière activité {{ s['lastActiveAt'] | dt }}</div></div>
    <button class="btn danger sm" *ngIf="!s['current']" (click)="revoke(s)">Fermer</button>
  </div>`
})
export class SessionsPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService);
  rows = signal<Row[]>([]);
  ngOnInit() { this.load(); }
  load() { this.api.get<Row[]>('me/sessions').subscribe(r => this.rows.set(r)); }
  revoke(s: Row) { this.api.delete('me/sessions/' + s['id']).subscribe({ next: () => { this.toast.ok('Session fermée.'); this.load(); }, error: e => this.toast.error(Api.message(e)) }); }
  revokeOthers() { this.api.post('me/sessions/revoke-others').subscribe({ next: () => { this.toast.ok('Autres sessions fermées.'); this.load(); }, error: e => this.toast.error(Api.message(e)) }); }
}

/* ------------------------------------------------------------------ 2FA */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, SpinnerComponent],
  template: `
  <h1>Double authentification (TOTP)</h1>
  <app-spinner *ngIf="!st()" />
  <ng-container *ngIf="st() as s">
    <div class="card" *ngIf="!s['enabled'] && !setup()">
      <p>Protégez votre compte avec un code à usage unique généré par une application d'authentification. Facultatif.</p>
      <button class="btn" (click)="start()">Activer la double authentification</button>
    </div>
    <div class="card" *ngIf="setup() as su">
      <h3>1. Scannez le QR Code</h3>
      <img [src]="'data:image/png;base64,' + su['qrPngBase64']" alt="QR Code 2FA" width="220" height="220">
      <p class="muted">Ou saisissez cette clé : <code>{{ su['secret'] }}</code></p>
      <h3>2. Entrez le code à 6 chiffres</h3>
      <div class="row"><input [(ngModel)]="code" maxlength="6" inputmode="numeric" placeholder="123456"><button class="btn" (click)="enable()">Confirmer</button></div>
    </div>
    <div class="card" *ngIf="codes().length">
      <h3>Codes de récupération</h3><p class="alert">Conservez-les maintenant en lieu sûr : ils ne seront plus affichés. Chaque code ne sert qu'une fois.</p>
      <ul class="codes"><li *ngFor="let c of codes()"><code>{{ c }}</code></li></ul>
    </div>
    <div class="card" *ngIf="s['enabled']">
      <p>✅ La double authentification est <strong>activée</strong>. Codes de récupération restants : {{ s['remainingRecoveryCodes'] }}.</p>
      <div class="form"><label class="fld">Mot de passe<input type="password" [(ngModel)]="password"></label><label class="fld">Code actuel de l'application<input [(ngModel)]="code" maxlength="6"></label></div>
      <div class="row"><button class="btn ghost" (click)="regen()">Régénérer les codes de récupération</button><button class="btn danger" (click)="disable()">Désactiver</button></div>
    </div>
  </ng-container>`
})
export class TwoFactorPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService); private auth = inject(AuthService);
  st = signal<Row | null>(null); setup = signal<Row | null>(null); codes = signal<string[]>([]); code = ''; password = '';
  ngOnInit() { this.load(); }
  load() { this.api.get<Row>('me/2fa').subscribe(r => this.st.set(r)); }
  start() { this.api.post<Row>('me/2fa/setup').subscribe({ next: r => this.setup.set(r), error: e => this.toast.error(Api.message(e)) }); }
  enable() {
    this.api.post<Row>('me/2fa/enable', { code: this.code }).subscribe({
      next: r => { this.codes.set(r['codes']); this.setup.set(null); this.code = ''; this.load(); this.auth.reloadUser().subscribe(); this.toast.ok('Double authentification activée.'); },
      error: e => this.toast.error(Api.message(e))
    });
  }
  disable() {
    this.api.post('me/2fa/disable', { password: this.password, code: this.code }).subscribe({
      next: () => { this.toast.ok('Double authentification désactivée.'); this.password = ''; this.code = ''; this.load(); this.auth.reloadUser().subscribe(); }, error: e => this.toast.error(Api.message(e))
    });
  }
  regen() {
    this.api.post<Row>('me/2fa/recovery-codes', { password: this.password, code: this.code }).subscribe({ next: r => { this.codes.set(r['codes']); this.load(); }, error: e => this.toast.error(Api.message(e)) });
  }
}

/* ------------------------------------------------------------------ vérification du compte */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, DateTimePipe, LabelPipe, EmptyComponent],
  template: `
  <h1>Vérification du compte</h1>
  <div class="card">
    <h3>E-mail</h3><p>{{ auth.user()?.emailVerified ? '✅ Adresse confirmée' : '⏳ Non confirmée' }}
      <button class="lnk" *ngIf="!auth.user()?.emailVerified" (click)="resend()">Renvoyer le lien</button></p>
    <h3>Téléphone</h3><p>{{ auth.user()?.phoneVerified ? '✅ Numéro vérifié' : '⏳ Non vérifié' }}</p>
    <div class="row" *ngIf="!auth.user()?.phoneVerified && auth.user()?.phone"><button class="btn ghost sm" (click)="otp()">Recevoir un code par SMS</button>
      <ng-container *ngIf="otpSent()"><input [(ngModel)]="otpCode" maxlength="6" placeholder="Code reçu"><button class="btn sm" (click)="verifyOtp()">Valider</button></ng-container></div>
    <small class="hint">La vérification par SMS n'est disponible que si un fournisseur SMS est configuré sur la plateforme.</small>
  </div>
  <div class="card form">
    <h3 class="wide">Demander la vérification de mon profil professionnel</h3>
    <label class="fld">Type<select [(ngModel)]="type"><option value="PROFESSIONAL">Profil professionnel</option><option value="DOCUMENT">Document justificatif</option></select></label>
    <label class="fld">Document (PDF, JPEG ou PNG, 5 Mo max)<input type="file" accept="application/pdf,image/jpeg,image/png" (change)="pick($event)"></label>
    <label class="fld wide">Message pour l'équipe<textarea rows="3" [(ngModel)]="note" maxlength="2000"></textarea></label>
    <div class="row end wide"><button class="btn" [disabled]="busy()" (click)="submit()">Envoyer ma demande</button></div>
    <small class="hint wide">Le badge « Vérifié » n'est attribué qu'après examen manuel par un administrateur. Les documents restent privés.</small>
  </div>
  <h2>Mes demandes</h2><app-empty *ngIf="!rows().length" />
  <div class="card" *ngFor="let v of rows()"><strong>{{ v['type'] | lbl }}</strong> — <span class="pill">{{ v['status'] | lbl }}</span> <small class="muted">{{ v['createdAt'] | dt }}</small>
    <p *ngIf="v['adminNote']"><em>Message de l'équipe :</em> {{ v['adminNote'] }}</p></div>`
})
export class VerificationPage implements OnInit {
  auth = inject(AuthService); private api = inject(Api); private toast = inject(ToastService);
  rows = signal<Row[]>([]); type = 'PROFESSIONAL'; note = ''; file: File | null = null; busy = signal(false); otpSent = signal(false); otpCode = '';
  ngOnInit() { this.load(); }
  load() { this.api.get<Row[]>('verifications').subscribe(r => this.rows.set(r)); }
  pick(e: Event) { this.file = (e.target as HTMLInputElement).files?.[0] ?? null; }
  resend() { this.api.post('auth/resend-verification', { email: this.auth.user()!.email }).subscribe(() => this.toast.ok('Si nécessaire, un nouveau lien a été envoyé.')); }
  otp() { this.api.post('me/phone/send-otp').subscribe({ next: () => { this.otpSent.set(true); this.toast.ok('Code envoyé.'); }, error: e => this.toast.error(Api.message(e)) }); }
  verifyOtp() { this.api.post('me/phone/verify-otp', { code: this.otpCode }).subscribe({ next: () => { this.toast.ok('Numéro vérifié.'); this.auth.reloadUser().subscribe(); }, error: e => this.toast.error(Api.message(e)) }); }
  submit() {
    this.busy.set(true);
    const send = (fileId: number | null) => this.api.post('verifications', { type: this.type, documentFileId: fileId, note: this.note || null }).subscribe({
      next: () => { this.toast.ok('Demande envoyée.'); this.busy.set(false); this.note = ''; this.load(); }, error: e => { this.toast.error(Api.message(e)); this.busy.set(false); } });
    if (this.file) this.api.upload(this.file, 'verification', 'PRIVATE').subscribe({ next: f => send(f.id), error: e => { this.toast.error(Api.message(e)); this.busy.set(false); } });
    else send(null);
  }
}

/* ------------------------------------------------------------------ confidentialité */
@Component({
  standalone: true, imports: [CommonModule, FormsModule, DateTimePipe],
  template: `
  <h1>Confidentialité et données personnelles</h1>
  <div class="card" *ngIf="p() as x">
    <h3>Consentements</h3>
    <label class="check" *ngFor="let c of types"><input type="checkbox" [checked]="granted(c.k)" (change)="toggle(c.k, $any($event.target).checked)"> {{ c.l }}</label>
    <p class="muted">La visibilité du profil se règle dans <a href="/account/profile">Mon profil</a>.</p>
  </div>
  <div class="card"><h3>Exporter mes données</h3><p>Téléchargez une copie de vos données (JSON).</p><button class="btn" (click)="export()">Télécharger</button></div>
  <div class="card" *ngIf="p() as x">
    <h3>Supprimer mon compte</h3>
    <p>Après un délai de réflexion, vos données personnelles sont anonymisées. Certaines données (opérations comptables, signalements) sont conservées selon la politique de conservation.</p>
    <p class="alert" *ngIf="x['deletionRequestedAt']">Suppression demandée le {{ x['deletionRequestedAt'] | dt }}. <button class="lnk" (click)="cancel()">Annuler la demande</button></p>
    <div class="row" *ngIf="!x['deletionRequestedAt']"><input type="password" [(ngModel)]="password" placeholder="Votre mot de passe"><button class="btn danger" (click)="del()">Demander la suppression</button></div>
  </div>`
})
export class PrivacyPage implements OnInit {
  private api = inject(Api); private toast = inject(ToastService); private confirm = inject(ConfirmService);
  p = signal<Row | null>(null); password = '';
  types = [{ k: 'MARKETING', l: 'Recevoir des communications OFFERIA' }, { k: 'ANALYTICS', l: 'Autoriser des statistiques d\'usage anonymes' }];
  ngOnInit() { this.load(); }
  load() { this.api.get<Row>('me/privacy').subscribe(r => this.p.set(r)); }
  granted(k: string) { return !!this.p()?.['consents']?.find((c: Row) => c['consentType'] === k)?.['granted']; }
  toggle(k: string, v: boolean) { this.api.put('me/privacy/consents', { consentType: k, granted: v }).subscribe({ next: () => this.load(), error: e => this.toast.error(Api.message(e)) }); }
  export() {
    this.api.blob('me/export').subscribe({ next: b => { const a = document.createElement('a'); a.href = URL.createObjectURL(b); a.download = 'offeria-mes-donnees.json'; a.click(); URL.revokeObjectURL(a.href); }, error: e => this.toast.error(Api.message(e)) });
  }
  async del() {
    if (!(await this.confirm.ask('Demander la suppression de votre compte ?'))) return;
    this.api.post('me/deletion', { password: this.password }).subscribe({ next: () => { this.toast.ok('Demande enregistrée.'); this.password = ''; this.load(); }, error: e => this.toast.error(Api.message(e)) });
  }
  cancel() { this.api.delete('me/deletion').subscribe({ next: () => { this.toast.ok('Demande annulée.'); this.load(); }, error: e => this.toast.error(Api.message(e)) }); }
}
