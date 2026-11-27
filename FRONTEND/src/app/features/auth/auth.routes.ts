import { Routes } from '@angular/router';
import { guestGuard } from '../../core/guards/guards';

export const AUTH_ROUTES: Routes = [
  { path: 'login', canActivate: [guestGuard], loadComponent: () => import('./auth-pages').then(m => m.LoginPage) },
  { path: 'register', canActivate: [guestGuard], loadComponent: () => import('./auth-pages').then(m => m.RegisterPage) },
  { path: 'forgot-password', loadComponent: () => import('./auth-pages').then(m => m.ForgotPasswordPage) },
  { path: 'reset-password', loadComponent: () => import('./auth-pages').then(m => m.ResetPasswordPage) },
  { path: 'verify-email', loadComponent: () => import('./auth-pages').then(m => m.VerifyEmailPage) }
];
