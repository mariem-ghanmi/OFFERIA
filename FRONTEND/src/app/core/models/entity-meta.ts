// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py — ne pas modifier à la main.
export type FieldKind = 'text' | 'textarea' | 'int' | 'long' | 'decimal' | 'bool' | 'date' | 'datetime' | 'enum' | 'ref' | 'file';

export interface FieldMeta {
  name: string; label: string; kind: FieldKind; required: boolean; readOnly: boolean; list: boolean;
  values?: string[]; refPath?: string; dependsOn?: string; createOnly?: boolean; filter?: boolean; range?: boolean;
  search?: boolean; min?: number; max?: number; maxLength?: number; auto?: boolean;
}

export interface EntityMeta {
  key: string; path: string; label: string; plural: string; mode: "full" | "read";
  adminWrite: boolean; publicRead: boolean; ownerScoped: boolean; statuses: string[]; ownerStatuses: string[]; fields: FieldMeta[];
}

export const ENTITY_META: Record<string, EntityMeta> = {
  'Governorate': {
    key: 'Governorate', path: 'governorates', label: 'Gouvernorat', plural: 'Gouvernorats',
    mode: 'full', adminWrite: true, publicRead: true,
    ownerScoped: false,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'name', label: 'Nom', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 80 }
    ]
  },
  'City': {
    key: 'City', path: 'cities', label: 'Ville', plural: 'Villes',
    mode: 'full', adminWrite: true, publicRead: true,
    ownerScoped: false,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'governorateId', label: 'Gouvernorat', kind: 'ref', required: true, readOnly: false, list: true, refPath: 'governorates', filter: true },
      { name: 'name', label: 'Nom', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 100 }
    ]
  },
  'Category': {
    key: 'Category', path: 'categories', label: 'Catégorie', plural: 'Catégories',
    mode: 'full', adminWrite: true, publicRead: true,
    ownerScoped: false,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'name', label: 'Nom', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 100 },
      { name: 'slug', label: 'Slug', kind: 'text', required: true, readOnly: false, list: false, maxLength: 120 },
      { name: 'icon', label: 'Icône', kind: 'text', required: false, readOnly: false, list: false, maxLength: 50 },
      { name: 'kind', label: 'Type', kind: 'enum', required: true, readOnly: false, list: true, values: ['PRODUCT', 'SERVICE', 'BOTH'], filter: true },
      { name: 'active', label: 'Active', kind: 'bool', required: false, readOnly: false, list: true, filter: true }
    ]
  },
  'SubCategory': {
    key: 'SubCategory', path: 'subcategories', label: 'Sous-catégorie', plural: 'Sous-catégories',
    mode: 'full', adminWrite: true, publicRead: true,
    ownerScoped: false,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'categoryId', label: 'Catégorie', kind: 'ref', required: true, readOnly: false, list: true, refPath: 'categories', filter: true },
      { name: 'name', label: 'Nom', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 100 },
      { name: 'slug', label: 'Slug', kind: 'text', required: true, readOnly: false, list: false, maxLength: 120 },
      { name: 'active', label: 'Active', kind: 'bool', required: false, readOnly: false, list: false, filter: true }
    ]
  },
  'Product': {
    key: 'Product', path: 'products', label: 'Produit', plural: 'Produits',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: ['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SOLD', 'SUSPENDED'], ownerStatuses: ['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SOLD'],
    fields: [
      { name: 'ownerId', label: 'Propriétaire', kind: 'ref', required: false, readOnly: true, list: false, filter: true },
      { name: 'categoryId', label: 'Catégorie', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'categories', filter: true },
      { name: 'subCategoryId', label: 'Sous-catégorie', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'subcategories', dependsOn: 'categoryId', filter: true },
      { name: 'title', label: 'Titre', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 200 },
      { name: 'description', label: 'Description', kind: 'textarea', required: true, readOnly: false, list: false, search: true },
      { name: 'price', label: 'Prix (TND)', kind: 'decimal', required: true, readOnly: false, list: true, range: true, min: 0 },
      { name: 'itemCondition', label: 'État', kind: 'enum', required: true, readOnly: false, list: true, values: ['NEW', 'USED'], filter: true },
      { name: 'usageNote', label: 'Note d\'usage (occasion)', kind: 'text', required: false, readOnly: false, list: false, maxLength: 300 },
      { name: 'quantity', label: 'Quantité', kind: 'int', required: true, readOnly: false, list: false, createOnly: true, min: 0 },
      { name: 'governorateId', label: 'Gouvernorat', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'governorates', filter: true },
      { name: 'cityId', label: 'Ville', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'cities', dependsOn: 'governorateId', filter: true },
      { name: 'deliveryMode', label: 'Remise / livraison', kind: 'enum', required: true, readOnly: false, list: false, values: ['PICKUP', 'DELIVERY', 'BOTH'], filter: true },
      { name: 'status', label: 'Statut', kind: 'enum', required: false, readOnly: true, list: true, values: ['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SOLD', 'SUSPENDED'], filter: true },
      { name: 'viewCount', label: 'View count', kind: 'int', required: false, readOnly: true, list: false },
      { name: 'ratingAvg', label: 'Rating avg', kind: 'decimal', required: false, readOnly: true, list: false, range: true },
      { name: 'ratingCount', label: 'Rating count', kind: 'int', required: false, readOnly: true, list: false }
    ]
  },
  'ProductImage': {
    key: 'ProductImage', path: 'product-images', label: 'Photo produit', plural: 'Photos produit',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'productId', label: 'Product id', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'products', filter: true },
      { name: 'fileId', label: 'File id', kind: 'long', required: true, readOnly: false, list: false },
      { name: 'sortOrder', label: 'Sort order', kind: 'int', required: false, readOnly: false, list: false }
    ]
  },
  'ServiceListing': {
    key: 'ServiceListing', path: 'services', label: 'Service', plural: 'Services',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: ['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SUSPENDED'], ownerStatuses: ['DRAFT', 'PUBLISHED', 'UNPUBLISHED'],
    fields: [
      { name: 'ownerId', label: 'Propriétaire', kind: 'ref', required: false, readOnly: true, list: false, filter: true },
      { name: 'categoryId', label: 'Catégorie', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'categories', filter: true },
      { name: 'subCategoryId', label: 'Sous-catégorie', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'subcategories', dependsOn: 'categoryId', filter: true },
      { name: 'title', label: 'Titre', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 200 },
      { name: 'description', label: 'Description', kind: 'textarea', required: true, readOnly: false, list: false, search: true },
      { name: 'priceType', label: 'Type de prix', kind: 'enum', required: true, readOnly: false, list: false, values: ['FIXED', 'INDICATIVE', 'QUOTE'], filter: true },
      { name: 'price', label: 'Prix (TND)', kind: 'decimal', required: false, readOnly: false, list: true, range: true, min: 0 },
      { name: 'governorateId', label: 'Gouvernorat', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'governorates', filter: true },
      { name: 'cityId', label: 'Ville', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'cities', dependsOn: 'governorateId', filter: true },
      { name: 'serviceZone', label: 'Zones d\'intervention', kind: 'text', required: false, readOnly: false, list: false, maxLength: 300 },
      { name: 'estimatedDurationMin', label: 'Durée estimée (min)', kind: 'int', required: false, readOnly: false, list: false, min: 1 },
      { name: 'status', label: 'Statut', kind: 'enum', required: false, readOnly: true, list: true, values: ['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SUSPENDED'], filter: true },
      { name: 'viewCount', label: 'View count', kind: 'int', required: false, readOnly: true, list: false },
      { name: 'ratingAvg', label: 'Rating avg', kind: 'decimal', required: false, readOnly: true, list: false, range: true },
      { name: 'ratingCount', label: 'Rating count', kind: 'int', required: false, readOnly: true, list: false }
    ]
  },
  'ServiceImage': {
    key: 'ServiceImage', path: 'service-images', label: 'Photo service', plural: 'Photos service',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'serviceId', label: 'Service id', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'services', filter: true },
      { name: 'fileId', label: 'File id', kind: 'long', required: true, readOnly: false, list: false },
      { name: 'sortOrder', label: 'Sort order', kind: 'int', required: false, readOnly: false, list: false }
    ]
  },
  'SearchRequest': {
    key: 'SearchRequest', path: 'requests', label: 'Demande', plural: 'Demandes',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: ['OPEN', 'CLOSED', 'EXPIRED', 'SUSPENDED'], ownerStatuses: ['OPEN', 'CLOSED'],
    fields: [
      { name: 'ownerId', label: 'Propriétaire', kind: 'ref', required: false, readOnly: true, list: false, filter: true },
      { name: 'title', label: 'Titre', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 200 },
      { name: 'description', label: 'Description', kind: 'textarea', required: true, readOnly: false, list: false, search: true },
      { name: 'categoryId', label: 'Catégorie', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'categories', filter: true },
      { name: 'subCategoryId', label: 'Sous-catégorie', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'subcategories', dependsOn: 'categoryId', filter: true },
      { name: 'budgetMin', label: 'Budget min (TND)', kind: 'decimal', required: false, readOnly: false, list: false, range: true, min: 0 },
      { name: 'budgetMax', label: 'Budget max (TND)', kind: 'decimal', required: false, readOnly: false, list: true, min: 0 },
      { name: 'governorateId', label: 'Gouvernorat', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'governorates', filter: true },
      { name: 'cityId', label: 'Ville', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'cities', dependsOn: 'governorateId', filter: true },
      { name: 'needType', label: 'Type de besoin', kind: 'enum', required: true, readOnly: false, list: true, values: ['PRODUCT', 'SERVICE'], filter: true },
      { name: 'urgent', label: 'Urgent', kind: 'bool', required: false, readOnly: false, list: true, filter: true },
      { name: 'expiresAt', label: 'Date d\'expiration', kind: 'datetime', required: false, readOnly: false, list: false },
      { name: 'status', label: 'Statut', kind: 'enum', required: false, readOnly: true, list: true, values: ['OPEN', 'CLOSED', 'EXPIRED', 'SUSPENDED'], filter: true },
      { name: 'viewCount', label: 'View count', kind: 'int', required: false, readOnly: true, list: false }
    ]
  },
  'RequestImage': {
    key: 'RequestImage', path: 'request-images', label: 'Photo demande', plural: 'Photos demande',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'requestId', label: 'Request id', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'requests', filter: true },
      { name: 'fileId', label: 'File id', kind: 'long', required: true, readOnly: false, list: false },
      { name: 'sortOrder', label: 'Sort order', kind: 'int', required: false, readOnly: false, list: false }
    ]
  },
  'ProfessionalProfile': {
    key: 'ProfessionalProfile', path: 'pro/profiles', label: 'Profil professionnel', plural: 'Profils professionnels',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'userId', label: 'Propriétaire', kind: 'ref', required: false, readOnly: true, list: false, filter: true },
      { name: 'slug', label: 'Slug', kind: 'text', required: false, readOnly: true, list: false, maxLength: 120 },
      { name: 'displayName', label: 'Nom professionnel', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 150 },
      { name: 'headline', label: 'Accroche', kind: 'text', required: false, readOnly: false, list: false, search: true, maxLength: 200 },
      { name: 'description', label: 'Description', kind: 'textarea', required: false, readOnly: false, list: false, search: true },
      { name: 'categoryId', label: 'Catégorie d\'activité', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'categories', filter: true },
      { name: 'experienceYears', label: 'Années d\'expérience', kind: 'int', required: false, readOnly: false, list: false, min: 0 },
      { name: 'governorateId', label: 'Gouvernorat', kind: 'ref', required: false, readOnly: false, list: true, refPath: 'governorates', filter: true },
      { name: 'cityId', label: 'Ville', kind: 'ref', required: false, readOnly: false, list: true, refPath: 'cities', dependsOn: 'governorateId', filter: true },
      { name: 'serviceZone', label: 'Zone d\'intervention', kind: 'text', required: false, readOnly: false, list: false, search: true, maxLength: 300 },
      { name: 'contactPhone', label: 'Téléphone professionnel', kind: 'text', required: false, readOnly: false, list: false, maxLength: 30 },
      { name: 'contactEmail', label: 'E-mail professionnel', kind: 'text', required: false, readOnly: false, list: false, maxLength: 190 },
      { name: 'showContact', label: 'Afficher mes coordonnées', kind: 'bool', required: false, readOnly: false, list: false },
      { name: 'active', label: 'Profil actif', kind: 'bool', required: false, readOnly: false, list: false, filter: true },
      { name: 'verified', label: 'Vérifié', kind: 'bool', required: false, readOnly: true, list: false, filter: true },
      { name: 'ratingAvg', label: 'Rating avg', kind: 'decimal', required: false, readOnly: true, list: false, range: true },
      { name: 'ratingCount', label: 'Rating count', kind: 'int', required: false, readOnly: true, list: false },
      { name: 'viewCount', label: 'View count', kind: 'int', required: false, readOnly: true, list: false }
    ]
  },
  'ProfessionalSkill': {
    key: 'ProfessionalSkill', path: 'pro/skills', label: 'Compétence', plural: 'Compétences',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: false, readOnly: true, list: false, refPath: 'pro/profiles', filter: true, auto: true },
      { name: 'name', label: 'Compétence', kind: 'text', required: true, readOnly: false, list: true, maxLength: 100 }
    ]
  },
  'ProfessionalProject': {
    key: 'ProfessionalProject', path: 'pro/projects', label: 'Réalisation', plural: 'Réalisations',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: ['PUBLISHED', 'HIDDEN', 'SUSPENDED'], ownerStatuses: ['PUBLISHED', 'HIDDEN'],
    fields: [
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: false, readOnly: true, list: false, refPath: 'pro/profiles', filter: true, auto: true },
      { name: 'title', label: 'Titre', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 200 },
      { name: 'description', label: 'Description', kind: 'textarea', required: false, readOnly: false, list: false, search: true },
      { name: 'categoryId', label: 'Catégorie', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'categories', filter: true },
      { name: 'completedOn', label: 'Date de réalisation', kind: 'date', required: false, readOnly: false, list: true },
      { name: 'priceIndicative', label: 'Prix indicatif (TND)', kind: 'decimal', required: false, readOnly: false, list: false, min: 0 },
      { name: 'location', label: 'Localisation', kind: 'text', required: false, readOnly: false, list: false, search: true, maxLength: 200 },
      { name: 'skillsUsed', label: 'Compétences utilisées', kind: 'text', required: false, readOnly: false, list: false, maxLength: 300 },
      { name: 'durationDays', label: 'Durée (jours)', kind: 'int', required: false, readOnly: false, list: false, min: 0 },
      { name: 'resultDescription', label: 'Description du résultat', kind: 'textarea', required: false, readOnly: false, list: false },
      { name: 'status', label: 'Statut', kind: 'enum', required: false, readOnly: true, list: true, values: ['PUBLISHED', 'HIDDEN', 'SUSPENDED'], filter: true },
      { name: 'viewCount', label: 'View count', kind: 'int', required: false, readOnly: true, list: false }
    ]
  },
  'ProfessionalProjectImage': {
    key: 'ProfessionalProjectImage', path: 'pro/project-images', label: 'Photo de réalisation', plural: 'Photos de réalisation',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'projectId', label: 'Project id', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'pro/projects', filter: true },
      { name: 'fileId', label: 'File id', kind: 'long', required: true, readOnly: false, list: false },
      { name: 'caption', label: 'Caption', kind: 'text', required: false, readOnly: false, list: false, maxLength: 200 },
      { name: 'sortOrder', label: 'Sort order', kind: 'int', required: false, readOnly: false, list: false }
    ]
  },
  'BeforeAfterPair': {
    key: 'BeforeAfterPair', path: 'pro/before-after', label: 'Avant / Après', plural: 'Avant / Après',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: false, readOnly: true, list: false, refPath: 'pro/profiles', filter: true, auto: true },
      { name: 'projectId', label: 'Réalisation liée', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'pro/projects', filter: true },
      { name: 'beforeFileId', label: 'Before file id', kind: 'file', required: true, readOnly: false, list: false },
      { name: 'afterFileId', label: 'After file id', kind: 'file', required: true, readOnly: false, list: false },
      { name: 'title', label: 'Titre', kind: 'text', required: false, readOnly: false, list: true, maxLength: 200 },
      { name: 'description', label: 'Description', kind: 'textarea', required: false, readOnly: false, list: false },
      { name: 'doneOn', label: 'Date', kind: 'date', required: false, readOnly: false, list: true },
      { name: 'categoryId', label: 'Catégorie', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'categories', filter: true }
    ]
  },
  'ProfessionalAvailability': {
    key: 'ProfessionalAvailability', path: 'pro/availabilities', label: 'Disponibilité hebdomadaire', plural: 'Disponibilités',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: false, readOnly: true, list: false, refPath: 'pro/profiles', filter: true, auto: true },
      { name: 'dayOfWeek', label: 'Jour (1=lundi … 7=dimanche)', kind: 'int', required: true, readOnly: false, list: true, min: 1, max: 7 },
      { name: 'startTime', label: 'Début (HH:mm)', kind: 'text', required: true, readOnly: false, list: true, maxLength: 5 },
      { name: 'endTime', label: 'Fin (HH:mm)', kind: 'text', required: true, readOnly: false, list: true, maxLength: 5 },
      { name: 'active', label: 'Actif', kind: 'bool', required: false, readOnly: false, list: false }
    ]
  },
  'UnavailablePeriod': {
    key: 'UnavailablePeriod', path: 'pro/unavailable-periods', label: 'Période indisponible', plural: 'Périodes indisponibles',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: false, readOnly: true, list: false, refPath: 'pro/profiles', filter: true, auto: true },
      { name: 'startAt', label: 'Début', kind: 'datetime', required: true, readOnly: false, list: true },
      { name: 'endAt', label: 'Fin', kind: 'datetime', required: true, readOnly: false, list: true },
      { name: 'reason', label: 'Motif', kind: 'text', required: false, readOnly: false, list: true, maxLength: 200 }
    ]
  },
  'ProClient': {
    key: 'ProClient', path: 'pro/clients', label: 'Client', plural: 'Clients',
    mode: 'full', adminWrite: false, publicRead: false,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: false, readOnly: true, list: false, refPath: 'pro/profiles', filter: true, auto: true },
      { name: 'clientUserId', label: 'Client user id', kind: 'long', required: false, readOnly: true, list: false },
      { name: 'name', label: 'Nom', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 150 },
      { name: 'phone', label: 'Téléphone', kind: 'text', required: false, readOnly: false, list: true, maxLength: 30 },
      { name: 'email', label: 'E-mail', kind: 'text', required: false, readOnly: false, list: true, maxLength: 190 },
      { name: 'note', label: 'Note', kind: 'textarea', required: false, readOnly: false, list: false }
    ]
  },
  'Expense': {
    key: 'Expense', path: 'pro/expenses', label: 'Dépense', plural: 'Dépenses',
    mode: 'full', adminWrite: false, publicRead: false,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: false, readOnly: true, list: false, refPath: 'pro/profiles', filter: true, auto: true },
      { name: 'label', label: 'Libellé', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 200 },
      { name: 'expenseCategory', label: 'Catégorie de dépense', kind: 'text', required: false, readOnly: false, list: true, maxLength: 80 },
      { name: 'amount', label: 'Montant (TND)', kind: 'decimal', required: true, readOnly: false, list: true, min: 0.01 },
      { name: 'spentOn', label: 'Date', kind: 'date', required: true, readOnly: false, list: true, range: true },
      { name: 'note', label: 'Note', kind: 'textarea', required: false, readOnly: false, list: false }
    ]
  },
  'ExchangeOffer': {
    key: 'ExchangeOffer', path: 'exchanges', label: 'Échange', plural: 'Échanges',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: ['OPEN', 'PENDING', 'ACCEPTED', 'CLOSED', 'CANCELLED'], ownerStatuses: ['OPEN', 'CANCELLED', 'CLOSED'],
    fields: [
      { name: 'ownerId', label: 'Propriétaire', kind: 'ref', required: false, readOnly: true, list: false, filter: true },
      { name: 'offeredProductId', label: 'Produit proposé', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'products', filter: true },
      { name: 'title', label: 'Titre', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 200 },
      { name: 'wantedDescription', label: 'Recherché en échange', kind: 'textarea', required: true, readOnly: false, list: false, search: true },
      { name: 'wantedCategoryId', label: 'Catégorie recherchée', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'categories', filter: true },
      { name: 'governorateId', label: 'Gouvernorat', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'governorates', filter: true },
      { name: 'cityId', label: 'Ville', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'cities', dependsOn: 'governorateId', filter: true },
      { name: 'status', label: 'Statut', kind: 'enum', required: false, readOnly: true, list: true, values: ['OPEN', 'PENDING', 'ACCEPTED', 'CLOSED', 'CANCELLED'], filter: true }
    ]
  },
  'Donation': {
    key: 'Donation', path: 'donations', label: 'Don', plural: 'Dons',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: ['AVAILABLE', 'RESERVED', 'GIVEN', 'CANCELLED'], ownerStatuses: ['AVAILABLE', 'CANCELLED', 'GIVEN'],
    fields: [
      { name: 'ownerId', label: 'Propriétaire', kind: 'ref', required: false, readOnly: true, list: false, filter: true },
      { name: 'title', label: 'Titre', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 200 },
      { name: 'description', label: 'Description', kind: 'textarea', required: true, readOnly: false, list: false, search: true },
      { name: 'categoryId', label: 'Catégorie', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'categories', filter: true },
      { name: 'governorateId', label: 'Gouvernorat', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'governorates', filter: true },
      { name: 'cityId', label: 'Ville', kind: 'ref', required: false, readOnly: false, list: false, refPath: 'cities', dependsOn: 'governorateId', filter: true },
      { name: 'availableUntil', label: 'Disponible jusqu\'au', kind: 'date', required: false, readOnly: false, list: true },
      { name: 'status', label: 'Statut', kind: 'enum', required: false, readOnly: true, list: true, values: ['AVAILABLE', 'RESERVED', 'GIVEN', 'CANCELLED'], filter: true }
    ]
  },
  'DonationImage': {
    key: 'DonationImage', path: 'donation-images', label: 'Photo don', plural: 'Photos don',
    mode: 'full', adminWrite: false, publicRead: true,
    ownerScoped: true,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'donationId', label: 'Donation id', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'donations', filter: true },
      { name: 'fileId', label: 'File id', kind: 'long', required: true, readOnly: false, list: false },
      { name: 'sortOrder', label: 'Sort order', kind: 'int', required: false, readOnly: false, list: false }
    ]
  },
  'Reward': {
    key: 'Reward', path: 'rewards', label: 'Récompense', plural: 'Récompenses',
    mode: 'full', adminWrite: true, publicRead: true,
    ownerScoped: false,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'title', label: 'Titre', kind: 'text', required: true, readOnly: false, list: true, search: true, maxLength: 150 },
      { name: 'description', label: 'Description', kind: 'textarea', required: false, readOnly: false, list: false },
      { name: 'costPoints', label: 'Coût (points)', kind: 'int', required: true, readOnly: false, list: true, min: 1 },
      { name: 'stock', label: 'Stock', kind: 'int', required: true, readOnly: false, list: true, min: 0 },
      { name: 'conditions', label: 'Conditions', kind: 'textarea', required: false, readOnly: false, list: false },
      { name: 'minLevel', label: 'Niveau minimum', kind: 'text', required: false, readOnly: false, list: false, maxLength: 30 },
      { name: 'active', label: 'Active', kind: 'bool', required: false, readOnly: false, list: true, filter: true }
    ]
  },
  'LoyaltyLevel': {
    key: 'LoyaltyLevel', path: 'loyalty-levels', label: 'Niveau de fidélité', plural: 'Niveaux de fidélité',
    mode: 'full', adminWrite: true, publicRead: true,
    ownerScoped: false,
    statuses: [], ownerStatuses: [],
    fields: [
      { name: 'name', label: 'Nom', kind: 'text', required: true, readOnly: false, list: true, maxLength: 30 },
      { name: 'minLifetimePoints', label: 'Points minimum', kind: 'int', required: true, readOnly: false, list: true, min: 0 },
      { name: 'sortOrder', label: 'Ordre', kind: 'int', required: true, readOnly: false, list: true }
    ]
  },
  'Review': {
    key: 'Review', path: 'reviews', label: 'Avis', plural: 'Avis',
    mode: 'read', adminWrite: false, publicRead: true,
    ownerScoped: false,
    statuses: ['PUBLISHED', 'HIDDEN', 'REMOVED'], ownerStatuses: [],
    fields: [
      { name: 'reviewerId', label: 'Reviewer id', kind: 'ref', required: true, readOnly: false, list: false },
      { name: 'profileId', label: 'Profile id', kind: 'ref', required: true, readOnly: false, list: false, refPath: 'pro/profiles', filter: true },
      { name: 'serviceId', label: 'Service id', kind: 'long', required: false, readOnly: false, list: false, filter: true },
      { name: 'productId', label: 'Product id', kind: 'long', required: false, readOnly: false, list: false, filter: true },
      { name: 'operationType', label: 'Operation type', kind: 'enum', required: true, readOnly: false, list: false, values: ['RESERVATION', 'SALE', 'OFFER', 'EXCHANGE'] },
      { name: 'operationId', label: 'Operation id', kind: 'long', required: true, readOnly: false, list: false },
      { name: 'rating', label: 'Rating', kind: 'int', required: true, readOnly: false, list: false, filter: true, range: true },
      { name: 'commentText', label: 'Comment text', kind: 'textarea', required: false, readOnly: false, list: false },
      { name: 'status', label: 'Status', kind: 'enum', required: false, readOnly: false, list: false, values: ['PUBLISHED', 'HIDDEN', 'REMOVED'], filter: true },
      { name: 'proReply', label: 'Pro reply', kind: 'textarea', required: false, readOnly: false, list: false },
      { name: 'proRepliedAt', label: 'Pro replied at', kind: 'datetime', required: false, readOnly: false, list: false },
      { name: 'verified', label: 'Verified', kind: 'bool', required: false, readOnly: false, list: false }
    ]
  }
};

export const META_BY_PATH: Record<string, EntityMeta> = Object.values(ENTITY_META)
  .reduce((acc, m) => { acc[m.path] = m; return acc; }, {} as Record<string, EntityMeta>);
