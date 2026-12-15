import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { roleGuard } from './core/guards/role-guard';
import { AuthService } from './core/services/auth';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: () => {
      const auth = inject(AuthService);

      if (auth.hasRole('user')) {
        return 'word-factory';
      }

      if (auth.hasRole('linguist')) {
        return 'word-types';
      }

      return 'no-access';
    },
  },
  {
    path: 'word-factory',
    title: 'Word factory · English Dictionary',
    canActivate: [roleGuard('user')],
    loadComponent: () =>
      import('./features/word-factory/word-factory').then((m) => m.WordFactory),
  },
  {
    path: 'word-factory/edit',
    title: 'Edit word · English Dictionary',
    canActivate: [roleGuard('user')],
    data: { edit: true },
    loadComponent: () =>
      import('./features/word-factory/word-factory').then((m) => m.WordFactory),
  },
  {
    path: 'word-factory/copy',
    title: 'Copy word · English Dictionary',
    canActivate: [roleGuard('user')],
    data: { copy: true },
    loadComponent: () =>
      import('./features/word-factory/word-factory').then((m) => m.WordFactory),
  },
  {
    path: 'word-search',
    title: 'Search · English Dictionary',
    canActivate: [roleGuard('user')],
    loadComponent: () => import('./features/search/search').then((m) => m.Search),
  },
  {
    path: 'word-types',
    title: 'Word types · English Dictionary',
    canActivate: [roleGuard('linguist')],
    loadComponent: () =>
      import('./features/word-types/word-types').then((m) => m.WordTypes),
  },
  {
    path: 'no-access',
    title: 'No access · English Dictionary',
    loadComponent: () =>
      import('./features/access-denied/access-denied').then((m) => m.AccessDenied),
  },
  { path: 'add', redirectTo: 'word-factory' },
  { path: '**', redirectTo: '' },
];
