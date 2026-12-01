import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'word-factory' },
  {
    path: 'word-factory',
    title: 'Word factory · English Dictionary',
    loadComponent: () =>
      import('./features/word-factory/word-factory').then((m) => m.WordFactory),
  },
  {
    path: 'word-factory/:id',
    title: 'Edit word · English Dictionary',
    loadComponent: () =>
      import('./features/word-factory/word-factory').then((m) => m.WordFactory),
  },
  {
    path: 'search',
    title: 'Search · English Dictionary',
    loadComponent: () => import('./features/search/search').then((m) => m.Search),
  },
  {
    path: 'word-types',
    title: 'Word types · English Dictionary',
    loadComponent: () =>
      import('./features/word-types/word-types').then((m) => m.WordTypes),
  },
  { path: 'add', redirectTo: 'word-factory' },
  { path: '**', redirectTo: 'word-factory' },
];
