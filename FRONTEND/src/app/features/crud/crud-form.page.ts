import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ENTITY_META, EntityMeta, FieldMeta } from '../../core/models/entity-meta';
import { label } from '../../core/models/api';
import { Api } from '../../core/services/api.service';
import { Option, RefCache } from '../../core/services/ref-cache.service';
import { ToastService } from '../../core/services/toast.service';
import { SpinnerComponent, UploadFieldComponent } from '../../shared/ui';

/** Formulaire générique (création / édition) piloté par ENTITY_META avec Reactive Forms. */
@Component({
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, SpinnerComponent, UploadFieldComponent],
  template: `
  <div class="page-head"><h1>{{ isNew ? 'Nouveau : ' : 'Modifier : ' }}{{ meta.label }}</h1><a class="btn ghost" [routerLink]="back">← Retour</a></div>
  <app-spinner *ngIf="loading()" />
  <form *ngIf="!loading()" [formGroup]="form" (ngSubmit)="submit()" class="card form" novalidate>
    <div class="alert" *ngIf="error()">{{ error() }}</div>
    <div class="fld" *ngFor="let f of fields" [class.wide]="f.kind==='textarea'">
      <label [attr.for]="f.name">{{ f.label }}<span class="req" *ngIf="f.required">*</span></label>
      <ng-container [ngSwitch]="f.kind">
        <textarea *ngSwitchCase="'textarea'" [id]="f.name" rows="5" [formControlName]="f.name"></textarea>
        <select *ngSwitchCase="'enum'" [id]="f.name" [formControlName]="f.name">
          <option [ngValue]="null">—</option>
          <option *ngFor="let v of f.values" [ngValue]="v">{{ lbl(v) }}</option>
        </select>
        <select *ngSwitchCase="'ref'" [id]="f.name" [formControlName]="f.name">
          <option [ngValue]="null">—</option>
          <option *ngFor="let o of options[f.name] || []" [ngValue]="o.id">{{ o.label }}</option>
        </select>
        <input *ngSwitchCase="'bool'" type="checkbox" [id]="f.name" [formControlName]="f.name">
        <input *ngSwitchCase="'int'" type="number" step="1" [id]="f.name" [formControlName]="f.name" [attr.min]="f.min" [attr.max]="f.max">
        <input *ngSwitchCase="'long'" type="number" step="1" [id]="f.name" [formControlName]="f.name">
        <input *ngSwitchCase="'decimal'" type="number" step="0.01" [id]="f.name" [formControlName]="f.name" [attr.min]="f.min">
        <input *ngSwitchCase="'date'" type="date" [id]="f.name" [formControlName]="f.name">
        <input *ngSwitchCase="'datetime'" type="datetime-local" [id]="f.name" [formControlName]="f.name">
        <app-upload *ngSwitchCase="'file'" [value]="form.get(f.name)?.value" (valueChange)="form.get(f.name)?.setValue($event)" />
        <input *ngSwitchDefault type="text" [id]="f.name" [formControlName]="f.name" [attr.maxlength]="f.maxLength">
      </ng-container>
      <small class="hint" *ngIf="f.createOnly && !isNew">Non modifiable après la création.</small>
      <small class="err" *ngIf="errText(f)">{{ errText(f) }}</small>
    </div>
    <div class="row end wide">
      <a class="btn ghost" [routerLink]="back">Annuler</a>
      <button class="btn" type="submit" [disabled]="busy()">{{ busy() ? 'Enregistrement…' : 'Enregistrer' }}</button>
    </div>
  </form>`
})
export class CrudFormPage implements OnInit {
  private route = inject(ActivatedRoute); private router = inject(Router); private fb = inject(FormBuilder);
  private api = inject(Api); private refs = inject(RefCache); private toast = inject(ToastService);
  meta!: EntityMeta; fields: FieldMeta[] = []; form!: FormGroup; isNew = true; id = ''; back = '';
  options: Record<string, Option[]> = {};
  loading = signal(true); busy = signal(false); error = signal('');
  serverErrors: Record<string, string> = {};
  lbl = label;

  ngOnInit() {
    const d = this.route.snapshot.data;
    this.meta = ENTITY_META[d['key']];
    this.back = d['back'];
    this.id = this.route.snapshot.paramMap.get('id') ?? 'new';
    this.isNew = this.id === 'new';
    this.fields = this.meta.fields.filter(f => !f.readOnly);
    const group: Record<string, any> = {};
    for (const f of this.fields) {
      const v: any[] = [];
      if (f.required && f.kind !== 'bool') v.push(Validators.required);
      if (f.min !== undefined && (f.kind === 'int' || f.kind === 'decimal')) v.push(Validators.min(f.min));
      if (f.max !== undefined && f.kind === 'int') v.push(Validators.max(f.max));
      if (f.maxLength) v.push(Validators.maxLength(f.maxLength));
      group[f.name] = [f.kind === 'bool' ? false : null, v];
    }
    this.form = this.fb.group(group);
    for (const f of this.fields.filter(x => x.kind === 'ref' && x.refPath)) {
      if (f.dependsOn) {
        this.form.get(f.dependsOn)?.valueChanges.subscribe(val => {
          this.form.get(f.name)?.setValue(null);
          this.loadOptions(f, val);
        });
      } else this.loadOptions(f, null);
    }
    if (this.isNew) { this.loading.set(false); return; }
    this.api.get(`${this.meta.path}/${this.id}`).subscribe({
      next: row => {
        const patch: Record<string, any> = {};
        for (const f of this.fields) {
          let v = row[f.name];
          if (f.kind === 'datetime' && typeof v === 'string') v = v.slice(0, 16);
          patch[f.name] = v ?? (f.kind === 'bool' ? false : null);
        }
        this.form.patchValue(patch, { emitEvent: false });
        for (const f of this.fields.filter(x => x.kind === 'ref' && x.dependsOn)) this.loadOptions(f, patch[f.dependsOn!]);
        for (const f of this.fields.filter(x => x.createOnly)) this.form.get(f.name)?.disable();
        this.loading.set(false);
      },
      error: e => { this.error.set(Api.message(e)); this.loading.set(false); }
    });
  }

  private loadOptions(f: FieldMeta, parentVal: any) {
    if (f.dependsOn && !parentVal) { this.options[f.name] = []; return; }
    const filter = f.dependsOn ? { [f.dependsOn]: parentVal } : undefined;
    this.refs.options(f.refPath!, filter).subscribe(o => this.options[f.name] = o);
  }

  errText(f: FieldMeta): string {
    if (this.serverErrors[f.name]) return this.serverErrors[f.name];
    const c = this.form.get(f.name);
    if (!c || !(c.touched || c.dirty) || !c.errors) return '';
    if (c.errors['required']) return 'Ce champ est obligatoire.';
    if (c.errors['min']) return 'Valeur trop petite.';
    if (c.errors['max']) return 'Valeur trop grande.';
    if (c.errors['maxlength']) return 'Texte trop long.';
    return 'Valeur invalide.';
  }

  private payload(): Record<string, any> {
    const out: Record<string, any> = {};
    for (const f of this.fields) {
      let v = this.form.get(f.name)?.value;
      if (v === '' || v === undefined) v = null;
      if (v !== null && ['int', 'long', 'decimal'].includes(f.kind)) v = Number(v);
      if (v !== null && f.kind === 'datetime' && typeof v === 'string' && v.length === 16) v += ':00';
      if (f.kind === 'bool') v = !!v;
      out[f.name] = v;
    }
    if (!this.isNew) for (const f of this.fields.filter(x => x.createOnly)) out[f.name] = this.form.getRawValue()[f.name];
    return out;
  }

  submit() {
    this.serverErrors = {}; this.error.set('');
    this.form.markAllAsTouched();
    if (this.form.invalid) { this.error.set('Veuillez corriger les champs signalés.'); return; }
    this.busy.set(true);
    const body = this.payload();
    const call = this.isNew ? this.api.post(this.meta.path, body) : this.api.put(`${this.meta.path}/${this.id}`, body);
    call.subscribe({
      next: () => { this.toast.ok('Enregistré avec succès.'); this.refs.invalidate(); this.busy.set(false); this.router.navigateByUrl(this.back); },
      error: e => { this.serverErrors = Api.fieldErrors(e); this.error.set(Api.message(e)); this.busy.set(false); }
    });
  }
}
