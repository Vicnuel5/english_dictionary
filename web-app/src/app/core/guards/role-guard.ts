import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';

/**
 * Allows navigation only when the signed-in user has the given realm role.
 *
 * Users with the other application role are sent to their own home page and
 * users without any application role are sent to the access-denied page.
 */
export function roleGuard(role: string): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (auth.hasRole(role)) {
      return true;
    }

    if (auth.hasRole('user')) {
      return router.createUrlTree(['/word-factory']);
    }

    if (auth.hasRole('linguist')) {
      return router.createUrlTree(['/word-types']);
    }

    return router.createUrlTree(['/no-access']);
  };
}
