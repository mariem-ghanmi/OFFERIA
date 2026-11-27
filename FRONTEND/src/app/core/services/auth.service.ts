import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, of, shareReplay, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, UserDto } from '../models/api';
import { I18nService } from './i18n.service';

/**
 * Le jeton d'accès reste UNIQUEMENT en mémoire (jamais localStorage/sessionStorage).
 * Le Refresh Token est un cookie HttpOnly géré par le navigateur ; le refresh est « single-flight ».
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private i18n = inject(I18nService);

  private token: string | null = null;
  private inflight: Observable<AuthResponse | null> | null = null;
  readonly user = signal<UserDto | null>(null);
  readonly ready = signal(false);
  readonly isAuth = computed(() => !!this.user());
  readonly isAdmin = computed(() => !!this.user()?.roles.includes('ADMIN'));

  get accessToken(): string | null { return this.token; }

  private headers() { return new HttpHeaders({ 'X-Requested-With': 'OFFERIA' }); }

  private apply(r: AuthResponse) {
    this.token = r.accessToken;
    this.user.set(r.user);
    this.i18n.setLocale(r.user?.locale);
  }

  /** Appelé au démarrage : tente de restaurer la session via le cookie Refresh Token. */
  init(): Observable<boolean> {
    return this.refresh().pipe(map(r => !!r), finalize(() => this.ready.set(true)));
  }

  refresh(): Observable<AuthResponse | null> {
    if (!this.inflight) {
      this.inflight = this.http.post<AuthResponse>(`${environment.apiUrl}/auth/refresh`, {}, { withCredentials: true, headers: this.headers() }).pipe(
        tap(r => this.apply(r)),
        catchError(() => { this.clear(); return of(null); }),
        finalize(() => { this.inflight = null; }),
        shareReplay(1)
      );
    }
    return this.inflight;
  }

  login(body: { email: string; password: string; totpCode?: string; recoveryCode?: string }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, body, { withCredentials: true, headers: this.headers() }).pipe(
      tap(r => { if (!r.twoFactorRequired) this.apply(r); })
    );
  }

  reloadUser(): Observable<UserDto> {
    return this.http.get<UserDto>(`${environment.apiUrl}/me`).pipe(tap(u => { this.user.set(u); this.i18n.setLocale(u.locale); }));
  }

  logout(redirect = true) {
    this.http.post(`${environment.apiUrl}/auth/logout`, {}, { withCredentials: true, headers: this.headers() })
      .pipe(catchError(() => of(null))).subscribe(() => {
        this.clear();
        if (redirect) this.router.navigateByUrl('/');
      });
  }

  clear() { this.token = null; this.user.set(null); }
}
