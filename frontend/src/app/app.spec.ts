import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { LandingComponent } from './landing/landing.component';

describe('LandingComponent', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LandingComponent],
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
    })
      .compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('renders the public landing page and uses it for the root route', async () => {
    const fixture = TestBed.createComponent(LandingComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.landing-page')).not.toBeNull();
    expect(compiled.querySelector('.primary-cta')?.getAttribute('href')).toBe('/register');
    expect(compiled.querySelector('.login-link')?.getAttribute('href')).toBe('/login');

    const rootRoute = routes.find((route) => route.path === '');
    expect(rootRoute?.pathMatch).toBe('full');
    expect(await rootRoute?.loadComponent?.()).toBe(LandingComponent);
  });
});
