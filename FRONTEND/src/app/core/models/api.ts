export interface Page<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; }
export interface UserDto {
  id: number; email: string; firstName: string; lastName: string; phone: string | null; roles: string[]; status: string;
  emailVerified: boolean; phoneVerified: boolean; professionalVerified: boolean; twoFactorEnabled: boolean;
  professionalProfileId: number | null; professionalSlug: string | null; loyaltyLevel: string; loyaltyBalance: number;
  locale: string; avatarFileId: number | null;
}
export interface AuthResponse { accessToken: string | null; expiresIn: number; user: UserDto | null; twoFactorRequired: boolean; }
export interface PublicUser {
  id: number; displayName: string; avatarFileId: number | null; verified: boolean; professionalProfileId: number | null;
  professionalSlug: string | null; phone: string | null; email: string | null;
}
export interface FileDto { id: number; url: string; contentType: string; sizeBytes: number; }
export interface ApiErrorBody { status?: number; code?: string; message?: string; fieldErrors?: Record<string, string>; }
export type Row = Record<string, any>;

/** Types de ressources pour lesquelles une image principale est lue via un endpoint d'images enfants. */
export const IMAGE_SOURCES: Record<string, { path: string; parentField: string }> = {
  Product: { path: 'product-images', parentField: 'productId' },
  ServiceListing: { path: 'service-images', parentField: 'serviceId' },
  SearchRequest: { path: 'request-images', parentField: 'requestId' },
  Donation: { path: 'donation-images', parentField: 'donationId' },
  ProfessionalProject: { path: 'pro/project-images', parentField: 'projectId' }
};

export const REFERENCE_PATHS = ['governorates', 'cities', 'categories', 'subcategories', 'loyalty-levels', 'rewards'];

export const ENUM_LABELS: Record<string, string> = {
  DRAFT: 'Brouillon', PUBLISHED: 'Publié', UNPUBLISHED: 'Dépublié', SOLD: 'Vendu', SUSPENDED: 'Suspendu', HIDDEN: 'Masqué',
  OPEN: 'Ouverte', CLOSED: 'Clôturée', EXPIRED: 'Expirée', NEW: 'Neuf', USED: 'Occasion', PICKUP: 'Retrait sur place',
  DELIVERY: 'Livraison', BOTH: 'Retrait ou livraison', FIXED: 'Prix fixe', INDICATIVE: 'Prix indicatif', QUOTE: 'Sur devis',
  PRODUCT: 'Produit', SERVICE: 'Service', PENDING: 'En attente', CONFIRMED: 'Confirmée', REFUSED: 'Refusée',
  CANCELLED: 'Annulée', COMPLETED: 'Terminée', ACCEPTED: 'Acceptée', REJECTED: 'Rejetée', WITHDRAWN: 'Retirée',
  AVAILABLE: 'Disponible', RESERVED: 'Réservé', GIVEN: 'Donné', IN: 'Entrée', OUT: 'Sortie', ADJUST: 'Ajustement',
  APPROVED: 'Approuvée', MORE_INFO: 'Infos demandées', RESOLVED: 'Traité', IN_REVIEW: 'En cours', REVIEWED: 'Examinée',
  DISMISSED: 'Écartée', CONFIRMED_: 'Confirmée', ACTIVE: 'Actif', DELETED: 'Supprimé', INFO: 'Info', WARNING: 'Alerte',
  CRITICAL: 'Critique', QUOTED: 'Devis envoyé', DEMO: 'Démonstration', FULFILLED: 'Remise', PUBLIC: 'Public',
  REGISTERED: 'Membres connectés', PRIVATE: 'Privé', EARN: 'Gain', SPEND: 'Dépense', REMOVED: 'Supprimé'
};
export function label(v: any): string { return v == null ? '' : (ENUM_LABELS[String(v)] ?? String(v)); }
export function tnd(v: any): string {
  if (v == null || v === '') return '';
  return new Intl.NumberFormat('fr-TN', { style: 'currency', currency: 'TND', minimumFractionDigits: 2 }).format(Number(v));
}
export function dateTime(v: any): string {
  if (!v) return '';
  const d = new Date(v);
  return isNaN(d.getTime()) ? String(v) : d.toLocaleString('fr-TN', { dateStyle: 'medium', timeStyle: 'short' });
}
export function dateOnly(v: any): string {
  if (!v) return '';
  const d = new Date(v);
  return isNaN(d.getTime()) ? String(v) : d.toLocaleDateString('fr-TN', { dateStyle: 'medium' });
}
