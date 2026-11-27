import { Injectable, signal } from '@angular/core';

/** i18n minimal : dictionnaire français ; l'arabe/RTL est préparé (lang + dir) mais non traduit. */
const FR: Record<string, string> = {
  'nav.products': 'Produits', 'nav.services': 'Services', 'nav.pros': 'Professionnels', 'nav.requests': 'Je cherche…',
  'nav.used': 'Occasion', 'nav.exchanges': 'Échanges', 'nav.donations': 'Dons', 'nav.pro': 'OFFERIA PRO',
  'auth.login': 'Connexion', 'auth.register': 'Inscription', 'auth.logout': 'Déconnexion', 'common.loading': 'Chargement…',
  'common.empty': 'Aucun résultat pour le moment.', 'common.save': 'Enregistrer', 'common.cancel': 'Annuler'
};

@Injectable({ providedIn: 'root' })
export class I18nService {
  readonly locale = signal<'fr' | 'ar' | 'en'>('fr');
  t(key: string): string { return FR[key] ?? key; }
  setLocale(l: string | null | undefined) {
    this.locale.set(l === 'ar' || l === 'en' ? l : 'fr');
    this.apply();
  }
  apply() {
    const l = this.locale();
    document.documentElement.lang = l;
    document.documentElement.dir = l === 'ar' ? 'rtl' : 'ltr';
  }
}
