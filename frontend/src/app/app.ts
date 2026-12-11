import { Component, inject } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from './auth/auth.service';
import { describeApiError } from './core/content-api.service';
import { SiteSettingsService } from './core/site-settings.service';

interface NavigationItem {
  label: string;
  icon: string;
  route: string;
  exact?: boolean;
}

@Component({
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly siteSettings = inject(SiteSettingsService);
  private readonly router = inject(Router);
  protected menuOpen = false;
  protected authPage = this.isAuthPage(this.router.url);
  protected landingPage = this.isLandingPage(this.router.url);
  protected logoutError = '';
  protected settingsError = '';
  private settingsRequested = false;

  private readonly learningNavigation: NavigationItem[] = [
    { label: 'Tổng quan', icon: '⌂', route: '/dashboard', exact: true },
    { label: 'Từ vựng', icon: 'あ', route: '/vocabulary' },
    { label: 'Kanji', icon: '漢', route: '/kanji' },
    { label: 'Ngữ pháp', icon: '文', route: '/grammar' },
    { label: 'Tài khoản', icon: '人', route: '/account' },
  ];

  protected readonly adminNavigation: NavigationItem[] = [
    { label: 'Tổng quan', icon: '⌂', route: '/admin', exact: true },
    { label: 'Từ vựng', icon: 'あ', route: '/admin/content/vocabulary' },
    { label: 'Kanji', icon: '漢', route: '/admin/content/kanji' },
    { label: 'Ngữ pháp', icon: '文', route: '/admin/content/grammar' },
    { label: 'Người dùng', icon: '人', route: '/admin/users' },
    { label: 'Bài thi & câu hỏi', icon: '問', route: '/admin/quizzes' },
    { label: 'Cấp độ JLPT', icon: '級', route: '/admin/levels' },
    { label: 'Cài đặt website', icon: '⚙', route: '/admin/settings' },
  ];

  protected get adminMode(): boolean {
    return this.router.url.startsWith('/admin');
  }

  protected get navigation(): NavigationItem[] {
    if (this.adminMode) {
      return this.adminNavigation;
    }
    return this.auth.currentUser()?.roles.includes('ROLE_ADMIN')
      ? [...this.learningNavigation, { label: 'Quản lý website', icon: '⚙', route: '/admin' }]
      : this.learningNavigation;
  }

  protected get navigationTitle(): string {
    return this.adminMode ? 'QUẢN LÝ WEBSITE' : 'KHÔNG GIAN HỌC';
  }

  protected get breadcrumbTitle(): string {
    return this.adminMode ? 'Quản lý website' : this.siteSettings.current()?.siteName || 'Nihongo Master';
  }

  protected get adminPageTitle(): string {
    const url = this.router.url.split('?')[0];
    return [...this.adminNavigation].reverse().find((item) =>
      url === item.route || (item.route !== '/admin' && url.startsWith(`${item.route}/`)),
    )?.label ?? 'Tổng quan';
  }

  protected get brandTitle(): string {
    return this.siteSettings.current()?.siteName || 'Nihongo';
  }

  protected closeMenu(): void {
    this.menuOpen = false;
  }

  constructor() {
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((event) => {
        const url = (event as NavigationEnd).urlAfterRedirects;
        this.authPage = this.isAuthPage(url);
        this.landingPage = this.isLandingPage(url);
        if (!this.authPage) {
          this.loadSettings();
        }
      });
    if (!this.authPage) {
      this.loadSettings();
    }
  }

  private loadSettings(): void {
    if (this.settingsRequested) {
      return;
    }
    this.settingsRequested = true;
    this.siteSettings.loadPublic().subscribe({
      error: (error: unknown) => {
        this.settingsError = describeApiError(error);
      },
    });
  }

  protected logout(): void {
    this.logoutError = '';
    this.auth.logout().subscribe({
      next: () => void this.router.navigateByUrl('/login'),
      error: (error: unknown) => (this.logoutError = describeApiError(error)),
    });
  }

  private isAuthPage(url: string): boolean {
    const path = url.split('?')[0];
    return path === '/login' || path === '/register';
  }

  private isLandingPage(url: string): boolean {
    return url.split('?')[0] === '/';
  }
}
