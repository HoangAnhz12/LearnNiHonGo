import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { adminGuard } from './admin.guard';

describe('adminGuard', () => {
  const route = {} as ActivatedRouteSnapshot;
  const state = { url: '/admin' } as RouterStateSnapshot;

  it('allows administrators', () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { currentUser: () => ({ roles: ['ROLE_ADMIN'] }) } },
      ],
    });

    expect(TestBed.runInInjectionContext(() => adminGuard(route, state))).toBe(true);
  });

  it('redirects learners away from the management area', () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { currentUser: () => ({ roles: ['ROLE_USER'] }) } },
      ],
    });
    const router = TestBed.inject(Router);

    const result = TestBed.runInInjectionContext(() => adminGuard(route, state));
    expect(result instanceof UrlTree ? router.serializeUrl(result) : result).toBe('/');
  });
});
