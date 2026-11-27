import { Routes } from '@angular/router';
import { crudRoutes, table } from '../crud/crud-routes';

const A = '/account';
export const ACCOUNT_ROUTES: Routes = [
  { path: '', pathMatch: 'full', loadComponent: () => import('./account-core').then(m => m.AccountDashboardPage) },
  { path: 'profile', loadComponent: () => import('./account-core').then(m => m.ProfilePage) },
  { path: 'security', loadComponent: () => import('./account-core').then(m => m.SecurityPage) },
  { path: 'sessions', loadComponent: () => import('./account-core').then(m => m.SessionsPage) },
  { path: '2fa', loadComponent: () => import('./account-core').then(m => m.TwoFactorPage) },
  { path: 'verification', loadComponent: () => import('./account-core').then(m => m.VerificationPage) },
  { path: 'privacy', loadComponent: () => import('./account-core').then(m => m.PrivacyPage) },
  { path: 'notifications', loadComponent: () => import('./account-extra').then(m => m.NotificationsPage) },
  { path: 'messages', loadComponent: () => import('./account-extra').then(m => m.MessagesPage) },
  { path: 'messages/:id', loadComponent: () => import('./account-extra').then(m => m.MessagesPage) },
  { path: 'favorites', loadComponent: () => import('./account-extra').then(m => m.FavoritesPage) },
  { path: 'loyalty', loadComponent: () => import('./account-extra').then(m => m.LoyaltyPage) },
  { path: 'rewards', loadComponent: () => import('./account-extra').then(m => m.RewardsPage) },
  ...crudRoutes('products', A, 'Product', 'mine', 'Mes produits', { path: 'product-images', parentField: 'productId', title: 'Photos du produit' }),
  ...crudRoutes('services', A, 'ServiceListing', 'mine', 'Mes services', { path: 'service-images', parentField: 'serviceId', title: 'Photos du service' }),
  ...crudRoutes('requests', A, 'SearchRequest', 'mine', 'Mes demandes « Je cherche… »', { path: 'request-images', parentField: 'requestId', title: 'Photos de la demande' }),
  ...crudRoutes('exchanges', A, 'ExchangeOffer', 'mine', 'Mes échanges'),
  ...crudRoutes('donations', A, 'Donation', 'mine', 'Mes dons', { path: 'donation-images', parentField: 'donationId', title: 'Photos du don' }),
  {
    path: 'offers', loadComponent: table,
    data: { title: 'Mes offres envoyées', endpoint: 'offers/mine', paged: false,
      columns: [{ key: 'requestId', label: 'Demande n°' }, { key: 'description', label: 'Description' }, { key: 'price', label: 'Prix', type: 'tnd' }, { key: 'status', label: 'Statut', type: 'lbl' }, { key: 'createdAt', label: 'Date', type: 'dt' }],
      actions: [{ label: 'Retirer', path: '{id}/withdraw', whenField: 'status', whenIn: ['PENDING'], confirm: 'Retirer cette offre ?' }] }
  },
  {
    path: 'exchange-proposals', loadComponent: table,
    data: { title: 'Propositions d\'échange', intro: 'Propositions que vous avez faites (« mine ») puis celles reçues sur vos échanges.', endpoint: 'exchange-proposals/received', paged: false,
      columns: [{ key: 'exchangeTitle', label: 'Échange' }, { key: 'proposerName', label: 'Proposant' }, { key: 'proposedProductTitle', label: 'Produit proposé' }, { key: 'message', label: 'Message' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Accepter', path: '{id}/accept', whenField: 'status', whenIn: ['PENDING'], confirm: 'Accepter cette proposition ?' },
        { label: 'Refuser', path: '{id}/reject', whenField: 'status', whenIn: ['PENDING'], danger: true }] }
  },
  {
    path: 'my-exchange-proposals', loadComponent: table,
    data: { title: 'Mes propositions d\'échange envoyées', endpoint: 'exchange-proposals/mine', paged: false,
      columns: [{ key: 'exchangeTitle', label: 'Échange' }, { key: 'proposedProductTitle', label: 'Produit proposé' }, { key: 'status', label: 'Statut', type: 'lbl' }, { key: 'createdAt', label: 'Date', type: 'dt' }],
      actions: [{ label: 'Retirer', path: '{id}/withdraw', whenField: 'status', whenIn: ['PENDING'] }] }
  },
  {
    path: 'donation-requests', loadComponent: table,
    data: { title: 'Demandes de don reçues', endpoint: 'donation-requests/received', paged: false,
      columns: [{ key: 'donationTitle', label: 'Don' }, { key: 'requesterName', label: 'Demandeur' }, { key: 'message', label: 'Message' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Accepter', path: '{id}/accept', whenField: 'status', whenIn: ['PENDING'], confirm: 'Accepter cette demande ?' },
        { label: 'Refuser', path: '{id}/reject', whenField: 'status', whenIn: ['PENDING'], danger: true }] }
  },
  {
    path: 'reservations', loadComponent: table,
    data: { title: 'Mes réservations', endpoint: 'reservations/mine', filters: [{ param: 'status', label: 'Statut', options: ['PENDING', 'CONFIRMED', 'REFUSED', 'CANCELLED', 'COMPLETED'] }],
      columns: [{ key: 'serviceTitle', label: 'Service' }, { key: 'providerName', label: 'Professionnel' }, { key: 'startAt', label: 'Début', type: 'dt' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Annuler', path: '{id}/cancel', whenField: 'status', whenIn: ['PENDING', 'CONFIRMED'], prompt: { field: 'reason', label: 'Motif d\'annulation (facultatif)' }, danger: true }] }
  },
  {
    path: 'quotes', loadComponent: table,
    data: { title: 'Mes demandes de devis', endpoint: 'quotes/mine', paged: false,
      columns: [{ key: 'serviceTitle', label: 'Service' }, { key: 'message', label: 'Message' }, { key: 'quotedPrice', label: 'Prix proposé', type: 'tnd' }, { key: 'response', label: 'Réponse' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Accepter le devis', path: '{id}/accept', whenField: 'status', whenIn: ['QUOTED'] }, { label: 'Refuser', path: '{id}/decline', whenField: 'status', whenIn: ['QUOTED'], danger: true }] }
  },
  {
    path: 'history', loadComponent: table,
    data: { title: 'Historique de connexions et de sécurité', endpoint: 'me/security-events',
      columns: [{ key: 'createdAt', label: 'Date', type: 'dt' }, { key: 'type', label: 'Évènement' }, { key: 'ipAddress', label: 'Adresse IP' }, { key: 'detail', label: 'Détail' }] }
  }
];
