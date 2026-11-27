import { Routes } from '@angular/router';
import { crudRoutes, table } from '../crud/crud-routes';

const A = '/admin';
export const ADMIN_ROUTES: Routes = [
  { path: '', pathMatch: 'full', loadComponent: () => import('./admin-pages').then(m => m.AdminDashboardPage) },
  { path: 'settings', loadComponent: () => import('./admin-pages').then(m => m.AdminSettingsPage) },
  {
    path: 'users', loadComponent: table,
    data: { title: 'Utilisateurs', endpoint: 'admin/users', filters: [{ param: 'q', label: 'Recherche' }, { param: 'status', label: 'Statut', options: ['PENDING', 'ACTIVE', 'SUSPENDED', 'DELETED'] }],
      columns: [{ key: 'email', label: 'E-mail' }, { key: 'firstName', label: 'Prénom' }, { key: 'lastName', label: 'Nom' }, { key: 'status', label: 'Statut', type: 'lbl' },
        { key: 'emailVerified', label: 'E-mail vérifié', type: 'bool' }, { key: 'professionalVerified', label: 'Pro vérifié', type: 'bool' }, { key: 'lastLoginAt', label: 'Dernière connexion', type: 'dt' }],
      actions: [{ label: 'Suspendre', path: '{id}/status', method: 'PUT', fixed: { status: 'SUSPENDED' }, whenField: 'status', whenIn: ['ACTIVE', 'PENDING'], prompt: { field: 'reason', label: 'Motif de suspension' }, danger: true },
        { label: 'Réactiver', path: '{id}/status', method: 'PUT', fixed: { status: 'ACTIVE' }, whenField: 'status', whenIn: ['SUSPENDED'] }] }
  },
  {
    path: 'verifications', loadComponent: table,
    data: { title: 'Demandes de vérification', endpoint: 'admin/verifications', filters: [{ param: 'status', label: 'Statut', options: ['PENDING', 'APPROVED', 'REJECTED', 'MORE_INFO'] }],
      columns: [{ key: 'id', label: 'N°' }, { key: 'type', label: 'Type', type: 'lbl' }, { key: 'note', label: 'Note du demandeur' }, { key: 'status', label: 'Statut', type: 'lbl' }, { key: 'createdAt', label: 'Date', type: 'dt' }],
      actions: [{ label: 'Approuver', path: '{id}', method: 'PUT', fixed: { decision: 'APPROVED' }, whenField: 'status', whenIn: ['PENDING', 'MORE_INFO'], confirm: 'Approuver cette vérification ?' },
        { label: 'Refuser', path: '{id}', method: 'PUT', fixed: { decision: 'REJECTED' }, whenField: 'status', whenIn: ['PENDING', 'MORE_INFO'], prompt: { field: 'adminNote', label: 'Motif du refus' }, danger: true },
        { label: 'Demander des infos', path: '{id}', method: 'PUT', fixed: { decision: 'MORE_INFO' }, whenField: 'status', whenIn: ['PENDING'], prompt: { field: 'adminNote', label: 'Informations demandées' } }] }
  },
  {
    path: 'reports', loadComponent: table,
    data: { title: 'Signalements', endpoint: 'admin/reports', filters: [{ param: 'status', label: 'Statut', options: ['OPEN', 'IN_REVIEW', 'RESOLVED', 'REJECTED'] }],
      columns: [{ key: 'id', label: 'N°' }, { key: 'targetType', label: 'Cible', type: 'lbl' }, { key: 'targetId', label: 'Cible n°' }, { key: 'reason', label: 'Motif' }, { key: 'status', label: 'Statut', type: 'lbl' }, { key: 'createdAt', label: 'Date', type: 'dt' }],
      actions: [{ label: 'Suspendre le contenu', path: '{id}', method: 'PUT', fixed: { status: 'RESOLVED', suspendContent: true }, whenField: 'status', whenIn: ['OPEN', 'IN_REVIEW'], prompt: { field: 'resolution', label: 'Décision' }, confirm: 'Suspendre le contenu signalé ?', danger: true },
        { label: 'Classer (résolu)', path: '{id}', method: 'PUT', fixed: { status: 'RESOLVED', suspendContent: false }, whenField: 'status', whenIn: ['OPEN', 'IN_REVIEW'], prompt: { field: 'resolution', label: 'Décision' } },
        { label: 'Rejeter', path: '{id}', method: 'PUT', fixed: { status: 'REJECTED', suspendContent: false }, whenField: 'status', whenIn: ['OPEN', 'IN_REVIEW'], prompt: { field: 'resolution', label: 'Motif' } }] }
  },
  {
    path: 'suspicious', loadComponent: table,
    data: { title: 'Activités suspectes', intro: 'Aucun blocage automatique : chaque alerte est examinée par un humain.', endpoint: 'admin/suspicious', paged: false, filters: [{ param: 'status', label: 'Statut', options: ['OPEN', 'REVIEWED', 'DISMISSED', 'CONFIRMED'] }],
      columns: [{ key: 'createdAt', label: 'Date', type: 'dt' }, { key: 'userId', label: 'Utilisateur n°' }, { key: 'ruleCode', label: 'Règle' }, { key: 'detail', label: 'Détail' }, { key: 'score', label: 'Score' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Confirmer', path: '{id}', method: 'PUT', fixed: { status: 'CONFIRMED' }, whenField: 'status', whenIn: ['OPEN', 'REVIEWED'] },
        { label: 'Écarter', path: '{id}', method: 'PUT', fixed: { status: 'DISMISSED' }, whenField: 'status', whenIn: ['OPEN', 'REVIEWED'] }] }
  },
  {
    path: 'security-events', loadComponent: table,
    data: { title: 'Événements de sécurité', endpoint: 'admin/security-events', paged: false,
      columns: [{ key: 'createdAt', label: 'Date', type: 'dt' }, { key: 'userId', label: 'Utilisateur n°' }, { key: 'type', label: 'Type' }, { key: 'severity', label: 'Gravité', type: 'lbl' }, { key: 'ip', label: 'IP' }, { key: 'detail', label: 'Détail' }] }
  },
  {
    path: 'actions', loadComponent: table,
    data: { title: 'Journal des actions d\'administration', endpoint: 'admin/actions', paged: false,
      columns: [{ key: 'createdAt', label: 'Date', type: 'dt' }, { key: 'adminId', label: 'Admin n°' }, { key: 'action', label: 'Action' }, { key: 'targetType', label: 'Cible' }, { key: 'targetId', label: 'Cible n°' }, { key: 'detail', label: 'Détail' }] }
  },
  {
    path: 'payments', loadComponent: table,
    data: { title: 'Paiements (démonstration)', intro: 'Aucun paiement réel : tous les enregistrements sont des simulations.', endpoint: 'admin/payments', paged: false,
      columns: [{ key: 'createdAt', label: 'Date', type: 'dt' }, { key: 'refCode', label: 'Référence' }, { key: 'amount', label: 'Montant', type: 'tnd' }, { key: 'provider', label: 'Fournisseur' }, { key: 'status', label: 'Statut', type: 'lbl' }, { key: 'demo', label: 'Démo', type: 'bool' }] }
  },
  {
    path: 'outbox', loadComponent: table,
    data: { title: 'Boîte e-mail de développement', intro: 'Quand l\'envoi réel est désactivé, les e-mails (liens de vérification, réinitialisation…) sont consultables ici.', endpoint: 'admin/outbox', paged: false,
      columns: [{ key: 'createdAt', label: 'Date', type: 'dt' }, { key: 'to', label: 'Destinataire' }, { key: 'subject', label: 'Objet' }, { key: 'body', label: 'Contenu' }, { key: 'status', label: 'Statut', type: 'lbl' }] }
  },
  {
    path: 'redemptions', loadComponent: table,
    data: { title: 'Échanges de points', endpoint: 'admin/redemptions', paged: false, filters: [{ param: 'status', label: 'Statut', options: ['PENDING', 'FULFILLED', 'CANCELLED'] }],
      columns: [{ key: 'createdAt', label: 'Date', type: 'dt' }, { key: 'userId', label: 'Utilisateur n°' }, { key: 'rewardId', label: 'Récompense n°' }, { key: 'points', label: 'Points' }, { key: 'code', label: 'Code' }, { key: 'status', label: 'Statut', type: 'lbl' }],
      actions: [{ label: 'Remettre', path: '{id}/fulfill', whenField: 'status', whenIn: ['PENDING'] }, { label: 'Annuler (rembourser)', path: '{id}/cancel', whenField: 'status', whenIn: ['PENDING'], danger: true, confirm: 'Annuler et rembourser les points ?' }] }
  },
  {
    path: 'reviews', loadComponent: table,
    data: { title: 'Avis (modération)', endpoint: 'admin/reviews', filters: [{ param: 'status', label: 'Statut', options: ['PUBLISHED', 'HIDDEN'] }],
      columns: [{ key: 'id', label: 'N°' }, { key: 'rating', label: 'Note' }, { key: 'commentText', label: 'Commentaire' }, { key: 'status', label: 'Statut', type: 'lbl' }, { key: 'createdAt', label: 'Date', type: 'dt' }],
      actions: [{ label: 'Masquer', path: '{id}/status', method: 'PUT', fixed: { status: 'HIDDEN' }, whenField: 'status', whenIn: ['PUBLISHED'], danger: true },
        { label: 'Republier', path: '{id}/status', method: 'PUT', fixed: { status: 'PUBLISHED' }, whenField: 'status', whenIn: ['HIDDEN'] }] }
  },
  ...crudRoutes('products', A, 'Product', 'admin', 'Produits'),
  ...crudRoutes('services', A, 'ServiceListing', 'admin', 'Services'),
  ...crudRoutes('requests', A, 'SearchRequest', 'admin', 'Demandes'),
  ...crudRoutes('profiles', A, 'ProfessionalProfile', 'admin', 'Profils professionnels'),
  ...crudRoutes('categories', A, 'Category', 'admin', 'Catégories'),
  ...crudRoutes('subcategories', A, 'SubCategory', 'admin', 'Sous-catégories'),
  ...crudRoutes('governorates', A, 'Governorate', 'admin', 'Gouvernorats'),
  ...crudRoutes('cities', A, 'City', 'admin', 'Villes'),
  ...crudRoutes('rewards', A, 'Reward', 'admin', 'Récompenses'),
  ...crudRoutes('loyalty-levels', A, 'LoyaltyLevel', 'admin', 'Niveaux de fidélité'),
  {
    path: 'offers', loadComponent: table,
    data: { title: 'Offres', endpoint: 'admin/offers',
      columns: [{ key: 'id', label: 'N°' }, { key: 'requestId', label: 'Demande n°' }, { key: 'senderId', label: 'Auteur n°' }, { key: 'price', label: 'Prix', type: 'tnd' }, { key: 'status', label: 'Statut', type: 'lbl' }, { key: 'createdAt', label: 'Date', type: 'dt' }] }
  },
  {
    path: 'reservations', loadComponent: table,
    data: { title: 'Réservations', endpoint: 'admin/reservations',
      columns: [{ key: 'id', label: 'N°' }, { key: 'clientId', label: 'Client n°' }, { key: 'profileId', label: 'Profil pro n°' }, { key: 'startAt', label: 'Début', type: 'dt' }, { key: 'status', label: 'Statut', type: 'lbl' }] }
  }
];
