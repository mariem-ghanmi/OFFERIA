import { Routes } from '@angular/router';

const list = () => import('./crud-list.page').then(m => m.CrudListPage);
const form = () => import('./crud-form.page').then(m => m.CrudFormPage);
const images = () => import('./images.page').then(m => m.ImagesPage);
export const table = () => import('./data-table.page').then(m => m.DataTablePage);

export interface ImgCfg { path: string; parentField: string; title: string; }

/** Routes CRUD génériques (liste, création, modification, photos) pour une entité d'ENTITY_META. */
export function crudRoutes(seg: string, base: string, key: string, scope: 'mine' | 'admin', title: string, img?: ImgCfg): Routes {
  const r: Routes = [
    { path: seg, loadComponent: list, data: { key, base: `${base}/${seg}`, scope, title, links: img ? [{ label: 'Photos', path: 'images' }] : [] } },
    { path: `${seg}/new`, loadComponent: form, data: { key, back: `${base}/${seg}` } },
    { path: `${seg}/:id`, loadComponent: form, data: { key, back: `${base}/${seg}` } }
  ];
  if (img) r.push({ path: `${seg}/:id/images`, loadComponent: images, data: { ...img, back: `${base}/${seg}` } });
  return r;
}
