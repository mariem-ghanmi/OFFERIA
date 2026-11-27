import { Component, Injectable, Input, Output, EventEmitter, OnChanges, inject, signal, Pipe, PipeTransform, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api } from '../core/services/api.service';
import { AuthService } from '../core/services/auth.service';
import { ToastService } from '../core/services/toast.service';
import { dateOnly, dateTime, label, tnd, IMAGE_SOURCES } from '../core/models/api';
import { IconComponent } from './icons';

/* ------------------------------------------------------------------ pipes */
@Pipe({ name: 'lbl', standalone: true }) export class LabelPipe implements PipeTransform { transform(v: any) { return label(v); } }
@Pipe({ name: 'tnd', standalone: true }) export class TndPipe implements PipeTransform { transform(v: any) { return tnd(v); } }
@Pipe({ name: 'dt', standalone: true }) export class DateTimePipe implements PipeTransform { transform(v: any) { return dateTime(v); } }
@Pipe({ name: 'dd', standalone: true }) export class DateOnlyPipe implements PipeTransform { transform(v: any) { return dateOnly(v); } }

/* ------------------------------------------------------------------ confirmation + toasts */
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly state = signal<{ text: string; resolve: (v: boolean) => void } | null>(null);
  ask(text: string): Promise<boolean> {
    return new Promise(resolve => this.state.set({ text, resolve }));
  }
  answer(v: boolean) { const s = this.state(); this.state.set(null); s?.resolve(v); }
}

@Component({
  selector: 'app-toast-host',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="toasts" aria-live="polite">
      <div *ngFor="let t of toast.toasts()" class="toast" [class.t-ok]="t.kind==='ok'" [class.t-err]="t.kind==='error'" (click)="toast.dismiss(t.id)">{{ t.text }}</div>
    </div>
    <div class="modal-back" *ngIf="confirm.state() as s" (click)="confirm.answer(false)">
      <div class="modal" role="dialog" aria-modal="true" (click)="$event.stopPropagation()">
        <p>{{ s.text }}</p>
        <div class="row end">
          <button class="btn ghost" (click)="confirm.answer(false)">Annuler</button>
          <button class="btn danger" (click)="confirm.answer(true)">Confirmer</button>
        </div>
      </div>
    </div>`
})
export class ToastHostComponent {
  toast = inject(ToastService);
  confirm = inject(ConfirmService);
}

/* ------------------------------------------------------------------ états */
@Component({ selector: 'app-spinner', standalone: true, template: `<div class="spinner" role="status" aria-label="Chargement"></div>` })
export class SpinnerComponent {}

@Component({
  selector: 'app-empty', standalone: true, imports: [CommonModule, IconComponent],
  template: `<div class="empty"><div class="empty-ico"><app-icon [name]="icon" [size]="28" /></div><p class="empty-title" *ngIf="title">{{ title }}</p><p>{{ text }}</p><div class="empty-actions"><ng-content /></div></div>`
})
export class EmptyComponent { @Input() text = 'Aucun résultat pour le moment.'; @Input() title = ''; @Input() icon = 'inbox'; }

@Component({
  selector: 'app-pagination', standalone: true, imports: [CommonModule],
  template: `
    <nav class="pager" *ngIf="totalPages > 1" aria-label="Pagination">
      <button class="btn secondary sm" [disabled]="page===0" (click)="go(page-1)">‹ Précédent</button>
      <span class="pager-info">Page {{ page + 1 }} sur {{ totalPages }}</span>
      <button class="btn secondary sm" [disabled]="page+1>=totalPages" (click)="go(page+1)">Suivant ›</button>
    </nav>`
})
export class PaginationComponent {
  @Input() page = 0; @Input() totalPages = 0;
  @Output() pageChange = new EventEmitter<number>();
  go(p: number) { this.pageChange.emit(p); }
}

@Component({
  selector: 'app-stars', standalone: true, imports: [CommonModule],
  template: `<span class="stars" [attr.aria-label]="(value||0) + ' sur 5'"><ng-container *ngFor="let i of [1,2,3,4,5]"><span [class.on]="i <= round()" (click)="pick(i)" [class.pick]="editable">★</span></ng-container><small *ngIf="count!==null"> ({{ count }})</small></span>`
})
export class StarsComponent {
  @Input() value: number | null = 0; @Input() count: number | null = null; @Input() editable = false;
  @Output() valueChange = new EventEmitter<number>();
  round() { return Math.round(Number(this.value) || 0); }
  pick(i: number) { if (this.editable) { this.value = i; this.valueChange.emit(i); } }
}

/* ------------------------------------------------------------------ images */
@Component({
  selector: 'app-thumb', standalone: true, imports: [CommonModule, IconComponent],
  template: `<div class="thumb" [style.height.px]="height || null"><img *ngIf="url()" [src]="url()" alt="" loading="lazy"><span *ngIf="!url()" class="thumb-ph" aria-hidden="true"><app-icon name="image" [size]="30" /></span></div>`
})
export class ThumbComponent implements OnChanges {
  private api = inject(Api);
  /** Soit un fileId direct, soit (entityKey + parentId) pour récupérer la première photo. */
  @Input() fileId: number | null | undefined;
  @Input() entity: string | null = null;
  @Input() parentId: number | null = null;
  @Input() height = 150;
  url = signal('');
  ngOnChanges() {
    if (this.fileId) { this.url.set(this.api.fileUrl(this.fileId)); return; }
    this.url.set('');
    const src = this.entity ? IMAGE_SOURCES[this.entity] : null;
    if (src && this.parentId) {
      this.api.page(src.path, { [src.parentField]: this.parentId, size: 1, sort: 'sortOrder,asc' }).subscribe({
        next: p => { const f = p.content[0]?.['fileId']; if (f) this.url.set(this.api.fileUrl(f)); },
        error: () => {}
      });
    }
  }
}

@Component({
  selector: 'app-gallery', standalone: true, imports: [CommonModule, IconComponent],
  template: `
    <div *ngIf="files.length" class="gallery">
      <img class="gal-main" [src]="api.fileUrl(files[sel])" alt="">
      <div class="gal-thumbs" *ngIf="files.length>1">
        <img *ngFor="let f of files; let i = index" [src]="api.fileUrl(f)" alt="" [class.on]="i===sel" (click)="sel=i">
      </div>
    </div>
    <div *ngIf="!files.length" class="gallery ph"><app-icon name="image" [size]="48" /></div>`
})
export class GalleryComponent implements OnChanges {
  api = inject(Api);
  @Input() entity = ''; @Input() parentId: number | null = null;
  files: number[] = []; sel = 0;
  ngOnChanges() {
    const src = IMAGE_SOURCES[this.entity];
    if (!src || !this.parentId) return;
    this.api.page(src.path, { [src.parentField]: this.parentId, size: 30, sort: 'sortOrder,asc' }).subscribe(p => { this.files = p.content.map(r => r['fileId']); this.sel = 0; });
  }
}

@Component({
  selector: 'app-upload', standalone: true, imports: [CommonModule],
  template: `
    <div class="upload">
      <img *ngIf="value" class="up-prev" [src]="api.fileUrl(value)" alt="Aperçu">
      <label class="btn ghost sm">
        {{ busy() ? 'Envoi…' : (value ? 'Changer la photo' : 'Choisir une photo') }}
        <input type="file" hidden accept="image/jpeg,image/png" (change)="onFile($event)" [disabled]="busy()">
      </label>
      <button type="button" class="btn ghost sm" *ngIf="value" (click)="clear()">Retirer</button>
      <small class="hint">JPEG ou PNG, 5 Mo maximum.</small>
    </div>`
})
export class UploadFieldComponent {
  api = inject(Api); private toast = inject(ToastService);
  @Input() value: number | null = null;
  @Output() valueChange = new EventEmitter<number | null>();
  busy = signal(false);
  onFile(e: Event) {
    const f = (e.target as HTMLInputElement).files?.[0];
    if (!f) return;
    if (!['image/jpeg', 'image/png'].includes(f.type)) { this.toast.error('Format non autorisé (JPEG ou PNG).'); return; }
    if (f.size > 5 * 1024 * 1024) { this.toast.error('Fichier trop volumineux (5 Mo maximum).'); return; }
    this.busy.set(true);
    this.api.upload(f).subscribe({
      next: r => { this.value = r.id; this.valueChange.emit(r.id); this.busy.set(false); },
      error: err => { this.toast.error(Api.message(err)); this.busy.set(false); }
    });
    (e.target as HTMLInputElement).value = '';
  }
  clear() { this.value = null; this.valueChange.emit(null); }
}

@Component({
  selector: 'app-before-after', standalone: true, imports: [CommonModule, FormsModule],
  template: `
    <div class="ba" *ngIf="before && after">
      <div class="ba-stage">
        <img class="ba-img" [src]="api.fileUrl(after)" alt="Après">
        <div class="ba-clip" [style.width.%]="pos"><img class="ba-img" [src]="api.fileUrl(before)" alt="Avant"></div>
        <div class="ba-bar" [style.left.%]="pos"></div>
        <span class="ba-tag l">Avant</span><span class="ba-tag r">Après</span>
      </div>
      <input type="range" min="0" max="100" [(ngModel)]="pos" aria-label="Comparer avant et après">
    </div>`
})
export class BeforeAfterComponent {
  api = inject(Api);
  @Input() before: number | null = null; @Input() after: number | null = null;
  pos = 50;
}

/* ------------------------------------------------------------------ favoris / signalement */
/** Cache des favoris de l'utilisateur : une seule requête par type, partagée par toutes les cartes de la page. */
@Injectable({ providedIn: 'root' })
export class FavStore {
  private api = inject(Api); private auth = inject(AuthService);
  private loaded = new Set<string>(); private uid: number | null = null;
  readonly keys = signal<ReadonlySet<string>>(new Set());
  ensure(type: string) {
    const u = this.auth.user()?.id ?? null;
    if (u !== this.uid) { this.uid = u; this.loaded.clear(); this.keys.set(new Set()); }
    if (!u || this.loaded.has(type)) return;
    this.loaded.add(type);
    this.api.get<any[]>('favorites', { targetType: type }).subscribe({
      next: l => this.keys.update(s => { const n = new Set(s); l.forEach(f => n.add(type + ':' + f.targetId)); return n; }),
      error: () => this.loaded.delete(type)
    });
  }
  has(type: string, id: number | null) { return id != null && this.keys().has(type + ':' + id); }
  mark(type: string, id: number, on: boolean) {
    this.keys.update(s => { const n = new Set(s); if (on) n.add(type + ':' + id); else n.delete(type + ':' + id); return n; });
  }
}

@Component({
  selector: 'app-fav', standalone: true, imports: [CommonModule, IconComponent],
  template: `
    <button type="button" *ngIf="compact" class="fav-btn" [class.on]="on()" (click)="toggle($event)" [attr.aria-pressed]="on()" [attr.aria-label]="on() ? 'Retirer des favoris' : 'Ajouter aux favoris'" [disabled]="busy">
      <app-icon name="heart" [size]="18" [fill]="on()" />
    </button>
    <button type="button" *ngIf="!compact" class="btn secondary sm" [class.is-on]="on()" (click)="toggle($event)" [attr.aria-pressed]="on()" [disabled]="busy">
      <app-icon name="heart" [size]="16" [fill]="on()" /> {{ on() ? 'Dans mes favoris' : 'Ajouter aux favoris' }}
    </button>`
})
export class FavoriteButtonComponent implements OnChanges {
  private api = inject(Api); private auth = inject(AuthService); private toast = inject(ToastService); private store = inject(FavStore);
  @Input() type: 'PRODUCT' | 'SERVICE' | 'PROFILE' = 'PRODUCT'; @Input() targetId: number | null = null; @Input() compact = false;
  busy = false;
  on = computed(() => this.store.has(this.type, this.targetId));
  ngOnChanges() { this.store.ensure(this.type); }
  toggle(ev?: Event) {
    ev?.preventDefault(); ev?.stopPropagation();
    if (!this.auth.isAuth()) { this.toast.show('Connectez-vous pour utiliser les favoris.'); return; }
    if (this.targetId == null) return;
    const id = this.targetId; const was = this.on();
    this.busy = true;
    const call = was ? this.api.delete('favorites', { targetType: this.type, targetId: id }) : this.api.post('favorites', { targetType: this.type, targetId: id });
    call.subscribe({ next: () => { this.store.mark(this.type, id, !was); this.busy = false; }, error: e => { this.toast.error(Api.message(e)); this.busy = false; } });
  }
}

@Component({
  selector: 'app-report', standalone: true, imports: [CommonModule, FormsModule, IconComponent],
  template: `
    <button class="btn secondary sm" (click)="open.set(true)"><app-icon name="flag" [size]="16" /> Signaler</button>
    <div class="modal-back" *ngIf="open()" (click)="open.set(false)">
      <div class="modal" role="dialog" aria-modal="true" (click)="$event.stopPropagation()">
        <h3 class="modal-title">Signaler</h3>
        <label class="fld">Motif
          <select [(ngModel)]="reason"><option *ngFor="let r of reasons" [value]="r">{{ r }}</option></select>
        </label>
        <label class="fld">Description (facultatif)
          <textarea rows="3" [(ngModel)]="description" maxlength="2000"></textarea>
        </label>
        <div class="row end">
          <button class="btn ghost" (click)="open.set(false)">Annuler</button>
          <button class="btn danger" (click)="send()" [disabled]="busy">Envoyer le signalement</button>
        </div>
      </div>
    </div>`
})
export class ReportDialogComponent {
  private api = inject(Api); private auth = inject(AuthService); private toast = inject(ToastService);
  @Input() targetType = 'PRODUCT'; @Input() targetId: number | null = null;
  open = signal(false); busy = false; description = '';
  reasons = ['Contenu inapproprié', 'Arnaque ou fraude', 'Produit ou service interdit', 'Fausses informations', 'Harcèlement', 'Autre'];
  reason = this.reasons[0];
  send() {
    if (!this.auth.isAuth()) { this.toast.show('Connectez-vous pour signaler.'); return; }
    this.busy = true;
    this.api.post('reports', { targetType: this.targetType, targetId: this.targetId, reason: this.reason, description: this.description || null }).subscribe({
      next: () => { this.toast.ok('Merci, votre signalement a été transmis.'); this.open.set(false); this.busy = false; },
      error: e => { this.toast.error(Api.message(e)); this.busy = false; }
    });
  }
}

export const UI = [
  LabelPipe, TndPipe, DateTimePipe, DateOnlyPipe, SpinnerComponent, EmptyComponent, PaginationComponent, StarsComponent,
  ThumbComponent, GalleryComponent, UploadFieldComponent, BeforeAfterComponent, FavoriteButtonComponent, ReportDialogComponent, IconComponent
] as const;
