import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';

/**
 * Ajoute le jeton d'accès en mémoire aux appels de l'API. Sur 401 (hors /auth/*), tente UN refresh partagé
 * puis rejoue la requête ; en cas d'échec, déconnecte et redirige vers /login.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(environment.apiUrl)) return next(req);
  const auth = inject(AuthService);
  const router = inject(Router);
  const isAuthCall = req.url.startsWith(environment.apiUrl + '/auth/');
  const withToken = (r: typeof req) => auth.accessToken ? r.clone({ setHeaders: { Authorization: `Bearer ${auth.accessToken}` } }) : r;

  return next(withToken(req)).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status !== 401 || isAuthCall || !auth.isAuth()) return throwError(() => err);
      return auth.refresh().pipe(
        switchMap(r => {
          if (!r) {
            router.navigate(['/login'], { queryParams: { returnUrl: router.url } });
            return throwError(() => err);
          }
          return next(withToken(req));
        })
      );
    })
  );
};
