import { Routes } from '@angular/router';

const catalog = () => import('../crud/catalog.page').then(m => m.CatalogPage);

export const PUBLIC_ROUTES: Routes = [
  { path: 'search', loadComponent: () => import('./search.page').then(m => m.SearchPage) },
  { path: 'products', loadComponent: catalog, data: { key: 'Product', base: '/products', title: 'Produits' } },
  { path: 'products/:id', loadComponent: () => import('./product-detail.page').then(m => m.ProductDetailPage) },
  { path: 'used', loadComponent: catalog, data: { key: 'Product', base: '/products', title: "Produits d'occasion", fixed: { itemCondition: 'USED' } } },
  { path: 'services', loadComponent: catalog, data: { key: 'ServiceListing', base: '/services', title: 'Services' } },
  { path: 'services/:id', loadComponent: () => import('./service-detail.page').then(m => m.ServiceDetailPage) },
  { path: 'pros', loadComponent: () => import('./pros-search.page').then(m => m.ProsSearchPage) },
  { path: 'pros/:slug', loadComponent: () => import('./pro-public.page').then(m => m.ProPublicPage) },
  { path: 'qr/:token', loadComponent: () => import('./qr-redirect.page').then(m => m.QrRedirectPage) },
  { path: 'requests', loadComponent: catalog, data: { key: 'SearchRequest', base: '/requests', title: 'Demandes « Je cherche… »' } },
  { path: 'requests/:id', loadComponent: () => import('./request-detail.page').then(m => m.RequestDetailPage) },
  { path: 'exchanges', loadComponent: catalog, data: { key: 'ExchangeOffer', base: '/exchanges', title: 'Échanges de produits' } },
  { path: 'exchanges/:id', loadComponent: () => import('./exchange-detail.page').then(m => m.ExchangeDetailPage) },
  { path: 'donations', loadComponent: catalog, data: { key: 'Donation', base: '/donations', title: 'Dons' } },
  { path: 'donations/:id', loadComponent: () => import('./donation-detail.page').then(m => m.DonationDetailPage) },
  { path: 'offeria-pro', loadComponent: () => import('./pro-landing.page').then(m => m.ProLandingPage) }
];
