import { Routes } from '@angular/router';
import { PublicLayoutComponent, SidebarLayoutComponent } from './layouts/layouts';
import { adminGuard, authGuard, guestGuard, proGuard } from './core/guards/guards';
import { ACCOUNT_MENU, ADMIN_MENU, PRO_MENU } from './layouts/menus';

export const routes: Routes = [
  {
    path: '', component: PublicLayoutComponent,
    children: [
      { path: '', pathMatch: 'full', loadComponent: () => import('./features/public/home.page').then(m => m.HomePage) },
      { path: '', loadChildren: () => import('./features/public/public.routes').then(m => m.PUBLIC_ROUTES) },
      { path: '', loadChildren: () => import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES) }
    ]
  },
  {
    path: 'account', component: SidebarLayoutComponent, canActivate: [authGuard],
    data: { title: 'Mon espace', menu: ACCOUNT_MENU, base: '/account' },
    loadChildren: () => import('./features/account/account.routes').then(m => m.ACCOUNT_ROUTES)
  },
  {
    path: 'pro', component: SidebarLayoutComponent, canActivate: [proGuard],
    data: { title: 'Espace professionnel', menu: PRO_MENU, base: '/pro' },
    loadChildren: () => import('./features/pro/pro.routes').then(m => m.PRO_ROUTES)
  },
  {
    path: 'admin', component: SidebarLayoutComponent, canActivate: [adminGuard],
    data: { title: 'Administration', menu: ADMIN_MENU, base: '/admin' },
    loadChildren: () => import('./features/admin/admin.routes').then(m => m.ADMIN_ROUTES)
  },
  { path: '**', loadComponent: () => import('./features/public/not-found.page').then(m => m.NotFoundPage) }
];
export const _guards = { guestGuard };
