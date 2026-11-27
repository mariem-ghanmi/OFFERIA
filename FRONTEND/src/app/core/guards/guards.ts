import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Les guards ne sont qu'une aide d'ergonomie : l'API revérifie toujours les droits côté serveur. */
export const authGuard: CanActivateFn = (_r, state) => {
  const a = inject(AuthService);
  return a.isAuth() ? true : inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

export const guestGuard: CanActivateFn = () => {
  const a = inject(AuthService);
  return a.isAuth() ? inject(Router).createUrlTree(['/account']) : true;
};

export const adminGuard: CanActivateFn = (_r, state) => {
  const a = inject(AuthService);
  if (!a.isAuth()) return inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  return a.isAdmin() ? true : inject(Router).createUrlTree(['/account']);
};

/** Espace professionnel : un compte connecté suffit (le profil pro se crée depuis l'espace). */
export const proGuard: CanActivateFn = authGuard;
