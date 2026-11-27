import { Injectable, inject } from '@angular/core';
import { Observable, map, of, shareReplay } from 'rxjs';
import { REFERENCE_PATHS, Row } from '../models/api';
import { Api } from './api.service';

export interface Option { id: number; label: string; raw: Row; }

/** Charge et met en cache les listes de référence (gouvernorats, villes, catégories…) et les listes « mine ». */
@Injectable({ providedIn: 'root' })
export class RefCache {
  private api = inject(Api);
  private cache = new Map<string, Observable<Option[]>>();

  static labelOf(r: Row): string {
    return String(r['name'] ?? r['title'] ?? r['displayName'] ?? r['label'] ?? ('#' + r['id']));
  }

  options(refPath: string, filter?: Record<string, any>): Observable<Option[]> {
    const isRef = REFERENCE_PATHS.includes(refPath);
    const path = isRef ? refPath : refPath + '/mine';
    const key = path + JSON.stringify(filter ?? {});
    if (!this.cache.has(key)) {
      this.cache.set(key, this.api.page(path, { size: isRef ? 500 : 100, sort: isRef ? undefined : undefined, ...(filter ?? {}) }).pipe(
        map(p => p.content.map(r => ({ id: r['id'], label: RefCache.labelOf(r), raw: r }))),
        shareReplay(1)
      ));
    }
    return this.cache.get(key)!;
  }

  invalidate() { this.cache.clear(); }

  none(): Observable<Option[]> { return of([]); }
}
