import { inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '../auth/auth.service';

export const adminGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const adminOrHome = () => auth.currentUser()?.roles.includes('ROLE_ADMIN')
    ? true
    : router.createUrlTree(['/']);

  if (auth.currentUser()) {
    return adminOrHome();
  }

  return auth.loadCurrentUser().pipe(
    map(() => adminOrHome()),
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        return of(router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } }));
      }
      throw error;
    }),
  );
};
