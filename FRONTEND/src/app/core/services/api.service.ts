import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FileDto, Page, Row } from '../models/api';

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  readonly base = environment.apiUrl;

  private params(p?: Record<string, any>): HttpParams {
    let hp = new HttpParams();
    if (p) for (const [k, v] of Object.entries(p)) {
      if (v === null || v === undefined || v === '') continue;
      hp = hp.set(k, String(v));
    }
    return hp;
  }
  get<T = any>(path: string, p?: Record<string, any>): Observable<T> { return this.http.get<T>(`${this.base}/${path}`, { params: this.params(p) }); }
  page<T = Row>(path: string, p?: Record<string, any>): Observable<Page<T>> { return this.get<Page<T>>(path, p); }
  post<T = any>(path: string, body: any = {}): Observable<T> { return this.http.post<T>(`${this.base}/${path}`, body); }
  put<T = any>(path: string, body: any = {}): Observable<T> { return this.http.put<T>(`${this.base}/${path}`, body); }
  patch<T = any>(path: string, body: any = {}): Observable<T> { return this.http.patch<T>(`${this.base}/${path}`, body); }
  delete<T = any>(path: string, p?: Record<string, any>): Observable<T> { return this.http.delete<T>(`${this.base}/${path}`, { params: this.params(p) }); }
  blob(path: string, p?: Record<string, any>): Observable<Blob> { return this.http.get(`${this.base}/${path}`, { params: this.params(p), responseType: 'blob' }); }

  /** URL d'un fichier public (par identifiant de fichier ou nom stocké). */
  fileUrl(idOrUrl: number | string | null | undefined): string {
    if (idOrUrl === null || idOrUrl === undefined || idOrUrl === '') return '';
    if (typeof idOrUrl === 'string' && idOrUrl.startsWith('/')) return environment.fileBase + idOrUrl;
    return `${environment.fileBase}/api/files/${idOrUrl}`;
  }

  upload(file: File, purpose = 'image', visibility: 'PUBLIC' | 'PRIVATE' = 'PUBLIC'): Observable<FileDto> {
    const fd = new FormData();
    fd.append('file', file);
    fd.append('purpose', purpose);
    fd.append('visibility', visibility);
    return this.http.post<FileDto>(`${this.base}/files`, fd);
  }

  /** Extrait un message lisible d'une erreur HTTP de l'API. */
  static message(e: any): string {
    const b = e?.error;
    if (b?.message) return b.message;
    if (e?.status === 0) return 'Le serveur OFFERIA ne répond pas. Vérifiez que le Back-End est démarré.';
    return 'Une erreur est survenue.';
  }
  static fieldErrors(e: any): Record<string, string> { return e?.error?.fieldErrors ?? {}; }
}
