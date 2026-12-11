import { Routes } from '@angular/router';
import { authGuard } from './auth/auth.guard';
import { adminGuard } from './admin/admin.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () =>
      import('./landing/landing.component').then((module) => module.LandingComponent),
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./auth/login.component').then((module) => module.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./auth/register.component').then((module) => module.RegisterComponent),
  },
  {
    path: 'account',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./account/account-page.component').then((module) => module.AccountPageComponent),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./dashboard/dashboard.component').then((module) => module.DashboardComponent),
  },
  {
    path: 'admin',
    canActivate: [adminGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./admin/admin-dashboard.component').then((module) => module.AdminDashboardComponent),
      },
      {
        path: 'users',
        loadComponent: () =>
          import('./admin/admin-users.component').then((module) => module.AdminUsersComponent),
      },
      {
        path: 'levels',
        loadComponent: () =>
          import('./admin/admin-levels.component').then((module) => module.AdminLevelsComponent),
      },
      {
        path: 'quizzes',
        loadComponent: () =>
          import('./admin/admin-quizzes.component').then((module) => module.AdminQuizzesComponent),
      },
      {
        path: 'settings',
        loadComponent: () =>
          import('./admin/admin-settings.component').then((module) => module.AdminSettingsComponent),
      },
      {
        path: 'content/:kind',
        data: { managementMode: true },
        loadComponent: () =>
          import('./content/content-page.component').then((module) => module.ContentPageComponent),
      },
    ],
  },
  {
    path: 'vocabulary',
    canActivate: [authGuard],
    data: { kind: 'vocabulary' },
    loadComponent: () =>
      import('./content/content-page.component').then((module) => module.ContentPageComponent),
  },
  {
    path: 'kanji',
    canActivate: [authGuard],
    data: { kind: 'kanji' },
    loadComponent: () =>
      import('./content/content-page.component').then((module) => module.ContentPageComponent),
  },
  {
    path: 'grammar',
    canActivate: [authGuard],
    data: { kind: 'grammar' },
    loadComponent: () =>
      import('./content/content-page.component').then((module) => module.ContentPageComponent),
  },
  { path: '**', redirectTo: '' },
];
