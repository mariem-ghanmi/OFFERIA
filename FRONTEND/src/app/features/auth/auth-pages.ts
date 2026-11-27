import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Api } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { SpinnerComponent } from '../../shared/ui';

const PWD_HINT = '10 caractères minimum, avec majuscule, minuscule, chiffre et caractère spécial.';

@Component({
  standalone: true, imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
  <div class="auth-card card">
    <h1>Connexion</h1>
    <div class="alert" *ngIf="error()">{{ error() }}</div>
    <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
      <ng-container *ngIf="!needCode()">
        <label class="fld">Adresse e-mail<input type="email" formControlName="email" autocomplete="username"></label>
        <label class="fld">Mot de passe<input type="password" formControlName="password" autocomplete="current-password"></label>
      </ng-container>
      <ng-container *ngIf="needCode()">
        <p>Double authentification : entrez le code à 6 chiffres de votre application, ou un code de récupération.</p>
        <label class="fld" *ngIf="!useRecovery()">Code à 6 chiffres<input formControlName="totpCode" inputmode="numeric" maxlength="6" autocomplete="one-time-code"></label>
        <label class="fld" *ngIf="useRecovery()">Code de récupération<input formControlName="recoveryCode" placeholder="xxxx-xxxx"></label>
        <button type="button" class="lnk" (click)="useRecovery.set(!useRecovery())">{{ useRecovery() ? 'Utiliser un code de l\\'application' : 'Utiliser un code de récupération' }}</button>
      </ng-container>
      <button class="btn block" type="submit" [disabled]="busy()">{{ busy() ? 'Connexion…' : 'Se connecter' }}</button>
    </form>
    <p class="center"><a routerLink="/forgot-password">Mot de passe oublié ?</a> · <a routerLink="/register">Créer un compte</a></p>
  </div>`
})
export class LoginPage {
  private fb = inject(FormBuilder); private auth = inject(AuthService); private router = inject(Router); private route = inject(ActivatedRoute);
  form = this.fb.group({ email: ['', [Validators.required, Validators.email]], password: ['', Validators.required], totpCode: [''], recoveryCode: [''] });
  error = signal(''); busy = signal(false); needCode = signal(false); useRecovery = signal(false);
  submit() {
    if (this.form.invalid) { this.error.set('Renseignez votre e-mail et votre mot de passe.'); return; }
    this.busy.set(true); this.error.set('');
    const v = this.form.value;
    const body: any = { email: v.email, password: v.password };
    if (this.needCode()) { if (this.useRecovery()) body.recoveryCode = v.recoveryCode; else body.totpCode = v.totpCode; }
    this.auth.login(body).subscribe({
      next: r => {
        this.busy.set(false);
        if (r.twoFactorRequired) { this.needCode.set(true); return; }
        this.router.navigateByUrl(this.route.snapshot.queryParamMap.get('returnUrl') || '/account');
      },
      error: e => { this.busy.set(false); this.error.set(Api.message(e)); }
    });
  }
}

@Component({
  standalone: true, imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
  <div class="auth-card card">
    <h1>Créer un compte</h1>
    <div class="alert ok" *ngIf="done()">Compte créé. Consultez votre boîte e-mail pour confirmer votre adresse (en mode développement, le message est visible par l'administrateur). <a routerLink="/login">Se connecter</a></div>
    <div class="alert" *ngIf="error()">{{ error() }}</div>
    <form *ngIf="!done()" [formGroup]="form" (ngSubmit)="submit()" novalidate>
      <label class="fld">Prénom*<input formControlName="firstName"><small class="err" *ngIf="fe['firstName']">{{ fe['firstName'] }}</small></label>
      <label class="fld">Nom*<input formControlName="lastName"><small class="err" *ngIf="fe['lastName']">{{ fe['lastName'] }}</small></label>
      <label class="fld">Adresse e-mail*<input type="email" formControlName="email" autocomplete="username"><small class="err" *ngIf="fe['email']">{{ fe['email'] }}</small></label>
      <label class="fld">Téléphone (Tunisie, 8 chiffres)<input formControlName="phone" placeholder="20 123 456" inputmode="tel"></label>
      <label class="fld">Mot de passe*<input type="password" formControlName="password" autocomplete="new-password"><small class="hint">${PWD_HINT}</small><small class="err" *ngIf="fe['password']">{{ fe['password'] }}</small></label>
      <label class="check"><input type="checkbox" formControlName="acceptTerms"> J'accepte les conditions d'utilisation et la politique de confidentialité.*</label>
      <label class="check"><input type="checkbox" formControlName="marketingConsent"> J'accepte de recevoir des communications OFFERIA (facultatif).</label>
      <button class="btn block" type="submit" [disabled]="busy()">Créer mon compte</button>
    </form>
    <p class="center">Déjà inscrit ? <a routerLink="/login">Connexion</a></p>
  </div>`
})
export class RegisterPage {
  private fb = inject(FormBuilder); private api = inject(Api);
  form = this.fb.group({ firstName: ['', Validators.required], lastName: ['', Validators.required], email: ['', [Validators.required, Validators.email]],
    phone: [''], password: ['', [Validators.required, Validators.minLength(10)]], acceptTerms: [false, Validators.requiredTrue], marketingConsent: [false] });
  error = signal(''); done = signal(false); busy = signal(false); fe: Record<string, string> = {};
  submit() {
    this.fe = {}; this.error.set('');
    this.form.markAllAsTouched();
    if (this.form.invalid) { this.error.set('Veuillez remplir les champs obligatoires et accepter les conditions.'); return; }
    this.busy.set(true);
    const v: any = { ...this.form.value }; if (!v.phone) delete v.phone;
    this.api.post('auth/register', v).subscribe({
      next: () => { this.done.set(true); this.busy.set(false); },
      error: e => { this.fe = Api.fieldErrors(e); this.error.set(Api.message(e)); this.busy.set(false); }
    });
  }
}

@Component({
  standalone: true, imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
  <div class="auth-card card"><h1>Mot de passe oublié</h1>
    <div class="alert ok" *ngIf="done()">Si un compte correspond à cette adresse, un lien de réinitialisation a été envoyé.</div>
    <div class="alert" *ngIf="error()">{{ error() }}</div>
    <form *ngIf="!done()" [formGroup]="form" (ngSubmit)="submit()"><label class="fld">Adresse e-mail<input type="email" formControlName="email"></label>
      <button class="btn block" [disabled]="form.invalid || busy()">Envoyer le lien</button></form>
    <p class="center"><a routerLink="/login">Retour à la connexion</a></p></div>`
})
export class ForgotPasswordPage {
  private fb = inject(FormBuilder); private api = inject(Api);
  form = this.fb.group({ email: ['', [Validators.required, Validators.email]] }); done = signal(false); busy = signal(false); error = signal('');
  submit() { this.busy.set(true); this.api.post('auth/forgot-password', this.form.value).subscribe({ next: () => { this.done.set(true); this.busy.set(false); }, error: e => { this.error.set(Api.message(e)); this.busy.set(false); } }); }
}

@Component({
  standalone: true, imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
  <div class="auth-card card"><h1>Nouveau mot de passe</h1>
    <div class="alert ok" *ngIf="done()">Mot de passe modifié. <a routerLink="/login">Se connecter</a></div>
    <div class="alert" *ngIf="error()">{{ error() }}</div>
    <form *ngIf="!done()" [formGroup]="form" (ngSubmit)="submit()"><label class="fld">Nouveau mot de passe<input type="password" formControlName="newPassword" autocomplete="new-password"><small class="hint">${PWD_HINT}</small></label>
      <button class="btn block" [disabled]="form.invalid || busy()">Enregistrer</button></form></div>`
})
export class ResetPasswordPage {
  private fb = inject(FormBuilder); private api = inject(Api); private route = inject(ActivatedRoute);
  form = this.fb.group({ newPassword: ['', [Validators.required, Validators.minLength(10)]] }); done = signal(false); busy = signal(false); error = signal('');
  submit() {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) { this.error.set('Lien invalide.'); return; }
    this.busy.set(true);
    this.api.post('auth/reset-password', { token, newPassword: this.form.value.newPassword }).subscribe({ next: () => { this.done.set(true); this.busy.set(false); }, error: e => { this.error.set(Api.message(e)); this.busy.set(false); } });
  }
}

@Component({
  standalone: true, imports: [CommonModule, RouterLink, SpinnerComponent],
  template: `<div class="auth-card card"><h1>Confirmation de l'adresse e-mail</h1><app-spinner *ngIf="state()==='wait'" />
    <div class="alert ok" *ngIf="state()==='ok'">Adresse e-mail confirmée. <a routerLink="/login">Se connecter</a></div>
    <div class="alert" *ngIf="state()==='ko'">{{ msg() }}</div></div>`
})
export class VerifyEmailPage implements OnInit {
  private api = inject(Api); private route = inject(ActivatedRoute); private auth = inject(AuthService);
  state = signal<'wait' | 'ok' | 'ko'>('wait'); msg = signal('');
  ngOnInit() {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) { this.state.set('ko'); this.msg.set('Lien invalide.'); return; }
    this.api.post('auth/verify-email', { token }).subscribe({
      next: () => { this.state.set('ok'); if (this.auth.isAuth()) this.auth.reloadUser().subscribe(); },
      error: e => { this.state.set('ko'); this.msg.set(Api.message(e)); }
    });
  }
}
