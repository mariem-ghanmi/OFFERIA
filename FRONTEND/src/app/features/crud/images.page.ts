import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Row } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService, EmptyComponent, SpinnerComponent, UploadFieldComponent } from '../../shared/ui';

/** Gestion des photos d'un élément parent (produit, service, demande, don, réalisation). */
@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, EmptyComponent, SpinnerComponent, UploadFieldComponent],
  template: `
  <div class="page-head"><h1>{{ title }}</h1><a class="btn ghost" [routerLink]="back">← Retour</a></div>
  <div class="card">
    <h3>Ajouter une photo</h3>
    <app-upload [value]="null" (valueChange)="add($event)" />
  </div>
  <app-spinner *ngIf="loading()" />
  <app-empty *ngIf="!loading() && !images().length" text="Aucune photo pour le moment." />
  <div class="grid imgs">
    <div class="card img-card" *ngFor="let i of images(); let idx = index">
      <img [src]="api.fileUrl(i['fileId'])" alt="">
      <div class="row">
        <button class="btn ghost sm" [disabled]="idx===0" (click)="move(i, -1)">↑</button>
        <button class="btn ghost sm" [disabled]="idx===images().length-1" (click)="move(i, 1)">↓</button>
        <button class="btn danger sm" (click)="remove(i)">Supprimer</button>
      </div>
    </div>
  </div>`
})
export class ImagesPage implements OnInit {
  api = inject(Api); private route = inject(ActivatedRoute); private toast = inject(ToastService); private confirm = inject(ConfirmService);
  title = ''; back = ''; path = ''; parentField = ''; parentId = 0;
  images = signal<Row[]>([]); loading = signal(true);
  ngOnInit() {
    const d = this.route.snapshot.data;
    this.title = d['title']; this.back = d['back']; this.path = d['path']; this.parentField = d['parentField'];
    this.parentId = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
  }
  load() {
    this.api.page(this.path, { [this.parentField]: this.parentId, size: 100, sort: 'sortOrder,asc' }).subscribe({
      next: p => { this.images.set(p.content); this.loading.set(false); },
      error: e => { this.toast.error(Api.message(e)); this.loading.set(false); }
    });
  }
  add(fileId: number | null) {
    if (!fileId) return;
    this.api.post(this.path, { [this.parentField]: this.parentId, fileId, sortOrder: this.images().length }).subscribe({
      next: () => { this.toast.ok('Photo ajoutée.'); this.load(); }, error: e => this.toast.error(Api.message(e))
    });
  }
  move(img: Row, delta: number) {
    const list = [...this.images()];
    const i = list.findIndex(x => x['id'] === img['id']);
    const j = i + delta;
    if (j < 0 || j >= list.length) return;
    [list[i], list[j]] = [list[j], list[i]];
    let pending = list.length;
    list.forEach((r, idx) => this.api.put(`${this.path}/${r['id']}`, { [this.parentField]: this.parentId, fileId: r['fileId'], sortOrder: idx })
      .subscribe({ next: () => { if (--pending === 0) this.load(); }, error: e => this.toast.error(Api.message(e)) }));
  }
  async remove(img: Row) {
    if (!(await this.confirm.ask('Supprimer cette photo ?'))) return;
    this.api.delete(`${this.path}/${img['id']}`).subscribe({ next: () => { this.toast.ok('Photo supprimée.'); this.load(); }, error: e => this.toast.error(Api.message(e)) });
  }
}
