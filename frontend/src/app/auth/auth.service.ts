import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, map, switchMap, tap } from 'rxjs';
import { AuthEnvelope, AuthUser } from './auth.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly userState = signal<AuthUser | null>(null);
  readonly currentUser = this.userState.asReadonly();

  loadCurrentUser(): Observable<AuthUser> {
    return this.http.get<AuthEnvelope<AuthUser>>('/api/auth/me').pipe(
      map((response) => this.unwrap(response)),
      tap((user) => this.userState.set(user)),
    );
  }

  login(email: string, password: string): Observable<AuthUser> {
    return this.initializeCsrf().pipe(
      switchMap(() =>
        this.http.post<AuthEnvelope<AuthUser>>('/api/auth/login', { email, password }),
      ),
      map((response) => this.unwrap(response)),
      tap((user) => this.userState.set(user)),
    );
  }

  register(fullName: string, email: string, password: string): Observable<AuthUser> {
    return this.initializeCsrf().pipe(
      switchMap(() =>
        this.http.post<AuthEnvelope<AuthUser>>('/api/auth/register', {
          fullName,
          email,
          password,
        }),
      ),
      map((response) => this.unwrap(response)),
      tap((user) => this.userState.set(user)),
    );
  }

  logout(): Observable<void> {
    return this.initializeCsrf().pipe(
      switchMap(() => this.http.post<AuthEnvelope<Record<string, never>>>('/api/auth/logout', {})),
      map((response) => {
        this.unwrap(response);
        this.userState.set(null);
      }),
    );
  }

  clearCurrentUser(): void {
    this.userState.set(null);
  }

  updateCurrentUser(user: AuthUser): void {
    this.userState.set(user);
  }

  private initializeCsrf(): Observable<void> {
    return this.http.get<AuthEnvelope<Record<string, never>>>('/api/auth/csrf').pipe(
      map((response) => {
        this.unwrap(response);
      }),
    );
  }

  private unwrap<T>(response: AuthEnvelope<T>): T {
    if (!response.success) {
      throw new Error(response.message || 'Yêu cầu không thành công.');
    }
    return response.data;
  }
}
