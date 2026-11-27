import { Component, Input, inject, signal, OnChanges, OnInit } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';

/** Jeu d'icônes SVG intégré (aucune police ni image distante). Tracés 24×24, trait uniforme. */
export const ICONS: Record<string, string> = {
  search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
  heart: '<path d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z"/>',
  bell: '<path d="M6 16v-5a6 6 0 1 1 12 0v5l1.5 2h-15z"/><path d="M10 21h4"/>',
  mail: '<rect x="3" y="5" width="18" height="14" rx="2"/><path d="m3 7 9 6 9-6"/>',
  user: '<circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 4-6 8-6s8 2 8 6"/>',
  menu: '<path d="M4 7h16M4 12h16M4 17h16"/>',
  close: '<path d="M6 6l12 12M18 6 6 18"/>',
  pin: '<path d="M12 21s7-6.2 7-11.5A7 7 0 0 0 5 9.5C5 14.8 12 21 12 21z"/><circle cx="12" cy="9.5" r="2.5"/>',
  tag: '<path d="M3 12V4h8l10 10-8 8z"/><circle cx="7.5" cy="8.5" r="1.2"/>',
  wrench: '<path d="M14.7 6.3a4 4 0 0 0-5 5L3 18l3 3 6.7-6.7a4 4 0 0 0 5-5l-2.7 2.7-2.3-.7-.7-2.3z"/>',
  exchange: '<path d="M7 7h12l-3-3M17 17H5l3 3"/>',
  gift: '<rect x="3" y="9" width="18" height="12" rx="1"/><path d="M12 9v12M3 13h18"/><path d="M12 9c-3 0-5-1-5-3a2 2 0 0 1 3.5-1.3C11.5 6 12 9 12 9zM12 9c3 0 5-1 5-3a2 2 0 0 0-3.5-1.3C12.5 6 12 9 12 9z"/>',
  briefcase: '<rect x="3" y="7" width="18" height="13" rx="2"/><path d="M9 7V5a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2M3 13h18"/>',
  shield: '<path d="M12 3 5 6v6c0 4.5 3 7.5 7 9 4-1.5 7-4.5 7-9V6z"/><path d="m9 12 2 2 4-4"/>',
  star: '<path d="m12 3 2.8 5.8 6.2.9-4.5 4.4 1 6.2-5.5-3-5.5 3 1-6.2L3 9.7l6.2-.9z"/>',
  laptop: '<rect x="5" y="5" width="14" height="10" rx="1"/><path d="M2 19h20"/>',
  shirt: '<path d="m8 3-5 3 2 4 3-1v11h8V9l3 1 2-4-5-3a4 4 0 0 1-8 0z"/>',
  sofa: '<path d="M5 11V8a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v3"/><path d="M3 13a2 2 0 0 1 4 0v2h10v-2a2 2 0 0 1 4 0v5H3zM6 18v2M18 18v2"/>',
  car: '<path d="M4 16v-4l2-5h12l2 5v4zM4 12h16M4 16v2h3v-2M17 16v2h3v-2"/>',
  home: '<path d="M3 11 12 4l9 7v9H3z"/><path d="M10 20v-6h4v6"/>',
  book: '<path d="M4 5a2 2 0 0 1 2-2h13v16H6a2 2 0 0 0-2 2z"/><path d="M4 19V5"/>',
  ball: '<circle cx="12" cy="12" r="9"/><path d="M12 3v18M3 12h18"/>',
  baby: '<circle cx="12" cy="12" r="9"/><path d="M8 14c1 2 7 2 8 0M9 10h.01M15 10h.01"/>',
  grid: '<rect x="4" y="4" width="7" height="7" rx="1"/><rect x="13" y="4" width="7" height="7" rx="1"/><rect x="4" y="13" width="7" height="7" rx="1"/><rect x="13" y="13" width="7" height="7" rx="1"/>',
  arrow: '<path d="M5 12h14M13 6l6 6-6 6"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  image: '<rect x="3" y="4" width="18" height="16" rx="2"/><circle cx="9" cy="10" r="1.6"/><path d="m21 16-5-5-8 8"/>',
  check: '<path d="m5 12 5 5 9-10"/>',
  flag: '<path d="M5 21V4M5 4h11l-2 4 2 4H5"/>',
  chevron: '<path d="m6 9 6 6 6-6"/>',
  logout: '<path d="M10 4H5v16h5M15 8l4 4-4 4M19 12H9"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  phone: '<path d="M5 4h4l2 5-2.5 1.5a11 11 0 0 0 5 5L15 13l5 2v4a2 2 0 0 1-2 2A15 15 0 0 1 3 6a2 2 0 0 1 2-2z"/>',
  qr: '<rect x="4" y="4" width="6" height="6"/><rect x="14" y="4" width="6" height="6"/><rect x="4" y="14" width="6" height="6"/><path d="M14 14h2v2h-2zM18 18h2v2h-2zM14 18h2M18 14h2"/>',
  calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4"/>',
  chart: '<path d="M4 20V4M4 20h16M8 16v-4M12 16V8M16 16v-6"/>',
  chat: '<path d="M4 5h16v11H9l-5 4z"/>',
  box: '<path d="m3 8 9-5 9 5v8l-9 5-9-5z"/><path d="m3 8 9 5 9-5M12 13v8"/>',
  sparkle: '<path d="m12 3 2 6 6 2-6 2-2 6-2-6-6-2 6-2z"/>',
  inbox: '<path d="M3 13l3-8h12l3 8v6H3z"/><path d="M3 13h5l1 3h6l1-3h5"/>',
  settings: '<circle cx="12" cy="12" r="3"/><path d="M12 3v3M12 18v3M3 12h3M18 12h3M5.6 5.6l2.1 2.1M16.3 16.3l2.1 2.1M18.4 5.6l-2.1 2.1M7.7 16.3l-2.1 2.1"/>',
  truck: '<path d="M3 6h11v10H3zM14 9h4l3 3v4h-7"/><circle cx="7" cy="17" r="1.6"/><circle cx="17" cy="17" r="1.6"/>',
  flagtn: '<path d="M5 21V4"/><path d="M5 5c4-2 6 2 10 0v8c-4 2-6-2-10 0"/>',
  game: '<rect x="3" y="8" width="18" height="10" rx="5"/><path d="M8 11v4M6 13h4M15.5 12h.01M18 14h.01"/>',
  hammer: '<path d="m14 6 4 4M4 20l9-9M12 4l6 0 2 2-2 4-2-2-2 2-4-4z"/>',
  broom: '<path d="M14 3l-4 8M8 11l8 3-2 7H6c0-3 0-6 2-10z"/>',
  scissors: '<circle cx="6" cy="6" r="2.5"/><circle cx="6" cy="18" r="2.5"/><path d="M8 7.500 20 18M8 16.500 20 6"/>',
  camera: '<path d="M4 8h3l2-3h6l2 3h3v11H4z"/><circle cx="12" cy="13" r="3.5"/>',
  dots: '<circle cx="6" cy="12" r="1.5"/><circle cx="12" cy="12" r="1.5"/><circle cx="18" cy="12" r="1.5"/>',
  alert: '<path d="M12 4 2.5 20h19z"/><path d="M12 10v5M12 17.5h.01"/>'
};

/** Choisit une icône de catégorie d'après son nom ou son slug (l'API ne fournit qu'un champ texte libre `icon`). */
export function categoryIcon(c: { name?: string; slug?: string; icon?: string } | null | undefined): string {
  if (c?.icon && ICONS[c.icon]) return c.icon;
  const s = `${c?.slug ?? ''} ${c?.name ?? ''}`.toLowerCase();
  const rules: [RegExp, string][] = [
    [/tech|informat|électron|electron|téléphon|telephon|ordinateur|phone|high/, 'laptop'],
    [/mode|vêtement|vetement|habill|fashion|chauss|beauté|beaute|coiff/, 'shirt'],
    [/meuble|maison|déco|deco|furniture|jardin|électrom|electrom/, 'sofa'],
    [/véhicule|vehicule|auto|voiture|moto|transport/, 'car'],
    [/immobil|logement|location/, 'home'],
    [/livre|éducation|education|cours|forma|école|ecole/, 'book'],
    [/sport|loisir|jeux|jouet/, 'ball'],
    [/enfant|bébé|bebe|puériculture/, 'baby'],
    [/bricol|travaux|plomb|électric|electric|répar|repar|artisan|peintr|menuis|maçon|macon|nettoy|service/, 'wrench']
  ];
  for (const [re, ic] of rules) if (re.test(s)) return ic;
  return 'sparkle';
}

@Component({
  selector: 'app-icon', standalone: true,
  template: `<span class="ico" aria-hidden="true" [innerHTML]="html()"></span>`
})
export class IconComponent implements OnChanges, OnInit {
  private san = inject(DomSanitizer);
  @Input() name = 'sparkle'; @Input() size = 20; @Input() fill = false;
  html = signal<SafeHtml>('');
  ngOnChanges() { this.render(); }
  ngOnInit() { this.render(); }
  private render() {
    const body = ICONS[this.name] ?? ICONS['sparkle'];
    const f = this.fill ? 'currentColor' : 'none';
    // Contenu statique du dépôt (jamais saisi par un utilisateur) : l'approbation explicite est sûre.
    this.html.set(this.san.bypassSecurityTrustHtml(
      `<svg xmlns="http://www.w3.org/2000/svg" width="${this.size}" height="${this.size}" viewBox="0 0 24 24" fill="${f}" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${body}</svg>`));
  }
}
