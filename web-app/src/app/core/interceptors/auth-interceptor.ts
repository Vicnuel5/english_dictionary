import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { AuthService } from '../services/auth';

/**
 * Adds the Keycloak access token to every backend request.
 *
 * The token is refreshed when it is about to expire, so long-lived pages keep
 * working without forcing the user to sign in again.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);

  if (!request.url.startsWith('/api') || request.headers.has('Authorization')) {
    return next(request);
  }

  return from(auth.getToken()).pipe(
    switchMap((token) =>
      next(
        request.clone({
          setHeaders: { Authorization: `Bearer ${token}` },
        }),
      ),
    ),
  );
};
