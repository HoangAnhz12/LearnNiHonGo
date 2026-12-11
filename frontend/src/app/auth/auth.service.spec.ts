import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AuthService } from './auth.service';
import { AuthUser } from './auth.models';

describe('AuthService', () => {
  let auth: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('initializes CSRF protection before login and stores the authenticated user', () => {
    const user: AuthUser = {
      id: 7,
      email: 'learner@example.com',
      fullName: 'Người học',
      roles: ['ROLE_USER'],
    };
    let result: AuthUser | undefined;

    auth.login(user.email, 'password123').subscribe((value) => (result = value));

    const csrfRequest = http.expectOne('/api/auth/csrf');
    expect(csrfRequest.request.method).toBe('GET');
    csrfRequest.flush({
      success: true,
      message: 'OK',
      data: {},
      timestamp: '',
    });

    const loginRequest = http.expectOne('/api/auth/login');
    expect(loginRequest.request.method).toBe('POST');
    expect(loginRequest.request.body).toEqual({ email: user.email, password: 'password123' });
    loginRequest.flush({
      success: true,
      message: 'OK',
      data: user,
      timestamp: '',
    });

    expect(result).toEqual(user);
    expect(auth.currentUser()).toEqual(user);
  });

  it('restores a session with one current-user request', () => {
    const user: AuthUser = {
      id: 8,
      email: 'returning@example.com',
      fullName: 'Học viên',
      roles: ['ROLE_USER'],
    };
    let result: AuthUser | undefined;

    auth.loadCurrentUser().subscribe((value) => (result = value));

    const request = http.expectOne('/api/auth/me');
    expect(request.request.method).toBe('GET');
    request.flush({
      success: true,
      message: 'OK',
      data: user,
      timestamp: '',
    });

    expect(result).toEqual(user);
    expect(auth.currentUser()).toEqual(user);
  });
});
