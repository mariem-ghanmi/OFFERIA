import { Routes } from '@angular/router';
import { crudRoutes, table } from '../crud/crud-routes';

const P = '/pro';
const form = () => import('../crud/crud-form.page').then(m => m.CrudFormPage);
export const PRO_ROUTES: Routes = [
  { path: '', pathMatch: 'full', loadComponent: () => import('./pro-pages').then(m => m.ProDashboardPage) },
  { path: 'stats', loadComponent: () => import('./pro-pages').then(m => m.ProDashboardPage) },
  { path: 'profile', pathMatch: 'full', loadComponent: () => import('./pro-pages').then(m => m.ProProfileEntryPage) },
  { path: 'profile/:id', loadComponent: form, data: { key: 'ProfessionalProfile', back: '/pro' } },
  { path: 'qr', loadComponent: () => import('./pro-pages').then(m => m.QrPage) },
  { path: 'stock', loadComponent: () => import('./pro-pages').then(m => m.StockPage) },
  { path: 'accounting', loadComponent: () => import('./pro-pages').then(m => m.AccountingPage) },
  { path: 'sales/new', loadComponent: () => import('./pro-pages').then(m => m.SaleFormPage) },
  {
    path: 'sales', loadComponent: table,
    data: { title: 'Ventes', intro: 'Ventes déclarées. Utilisez « Enregistrer une vente » dans le menu Ventes → /pro/sales/new.', endpoint: 'pro/sales',
      columns: [{ key: 'soldAt', label: 'Date', type: 'dt' }, { key: 'customerName', label: 'Client' }, { key: 'quantity', label: 'Qté' }, { key: 'unitPrice', label: 'Prix unitaire', type: 'tnd' }, { key: 'totalAmount', label: 'Total', type: 'tnd' }] }
  },
  ...crudRoutes('projects', P, 'ProfessionalProject', 'mine', 'Mes réalisations', { path: 'pro/project-images', parentField: 'projectId', title: 'Photos de la réalisation' }),
  ...crudRoutes('before-after', P, 'BeforeAfterPair', 'mine', 'Avant / Après'),
  ...crudRoutes('skills', P, 'ProfessionalSkill', 'mine', 'Compétences'),
  ...crudRoutes('products', P, 'Product', 'mine', 'Mes produits', { path: 'product-images', parentField: 'productId', title: 'Photos du produit' }),
  ...crudRoutes('services', P, 'ServiceListing', 'mine', 'Mes services', { path: 'service-images', parentField: 'serviceId', title: 'Photos du service' }),
  ...crudRoutes('clients', P, 'ProClient', 'mine', 'Clients'),
  ...crudRoutes('expenses', P, 'Expense', 'mine', 'Dépenses'),
  ...crudRoutes('availabilities', P, 'ProfessionalAvailability', 'mine', 'Disponibilités hebdomadaires'),
  ...crudRoutes('unavailable', P, 'UnavailablePeriod', 'mine', 'Périodes d\'indisponibilité'),
  {
    path: 'requests', loadComponent: table,
    data: { title: 'Demandes « Je cherche… » ouvertes', intro: 'Répondez en envoyant une offre depuis la page de la demande.', endpoint: 'requests?status=OPEN', paged: true,
      columns: [{ key: 'title', label: 'Demande' }, { key: 'budgetMax', label: 'Budget max', type: 'tnd' }, { key: 'createdAt', label: 'Date', type: 'dt' }] }
  },
  {
    path: 'quotes', loadComponent: table,
    data: { title: 'Devis reçus', endpoint: 'quotes/received', paged: false,
      columns: [{ key: 'serviceTitle', label: 'Service' }, { key: 'requesterName', label: 'Client' }, { key: 'message', label: 'Message' }, { key: 'quotedPrice', label: 'Prix', type: 'tnd' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Répondre (prix)', path: '{id}/respond', whenField: 'status', whenIn: ['PENDING'], prompt: { field: 'price', label: 'Prix proposé en TND' } },
        { label: 'Clore', path: '{id}/close', whenField: 'status', whenIn: ['PENDING', 'QUOTED'] }] }
  },
  {
    path: 'reservations', loadComponent: table,
    data: { title: 'Réservations reçues', endpoint: 'reservations/received', filters: [{ param: 'status', label: 'Statut', options: ['PENDING', 'CONFIRMED', 'REFUSED', 'CANCELLED', 'COMPLETED'] }],
      columns: [{ key: 'serviceTitle', label: 'Service' }, { key: 'clientName', label: 'Client' }, { key: 'startAt', label: 'Début', type: 'dt' }, { key: 'description', label: 'Détails' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Confirmer', path: '{id}/confirm', whenField: 'status', whenIn: ['PENDING'] },
        { label: 'Refuser', path: '{id}/refuse', whenField: 'status', whenIn: ['PENDING'], prompt: { field: 'reason', label: 'Motif du refus' }, danger: true },
        { label: 'Terminer', path: '{id}/complete', whenField: 'status', whenIn: ['CONFIRMED'], confirm: 'Marquer ce rendez-vous comme terminé ?' },
        { label: 'Annuler', path: '{id}/cancel', whenField: 'status', whenIn: ['CONFIRMED'], prompt: { field: 'reason', label: 'Motif' }, danger: true }] }
  },
  {
    path: 'calendar', loadComponent: () => import('./calendar.page').then(m => m.CalendarPage)
  },
  {
    path: 'reviews', loadComponent: () => import('./reviews-pro.page').then(m => m.ProReviewsPage)
  }
];
