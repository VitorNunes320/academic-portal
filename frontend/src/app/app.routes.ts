import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login.component').then(m => m.LoginComponent)
  },
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'courses',
    canActivate: [authGuard],
    loadComponent: () => import('./features/courses/course-list.component').then(m => m.CourseListComponent)
  },
  {
    path: 'courses/new',
    canActivate: [authGuard],
    loadComponent: () => import('./features/courses/course-form.component').then(m => m.CourseFormComponent)
  },
  {
    path: 'courses/:id',
    canActivate: [authGuard],
    loadComponent: () => import('./features/courses/course-form.component').then(m => m.CourseFormComponent)
  },
  {
    path: 'students',
    canActivate: [authGuard],
    loadComponent: () => import('./features/students/student-list.component').then(m => m.StudentListComponent)
  },
  {
    path: 'students/new',
    canActivate: [authGuard],
    loadComponent: () => import('./features/students/student-form.component').then(m => m.StudentFormComponent)
  },
  {
    path: 'students/:id',
    canActivate: [authGuard],
    loadComponent: () => import('./features/students/student-form.component').then(m => m.StudentFormComponent)
  },
  {
    path: 'professors',
    canActivate: [authGuard],
    loadComponent: () => import('./features/professors/professor-list.component').then(m => m.ProfessorListComponent)
  },
  {
    path: 'professors/new',
    canActivate: [authGuard],
    loadComponent: () => import('./features/professors/professor-form.component').then(m => m.ProfessorFormComponent)
  },
  {
    path: 'professors/:id',
    canActivate: [authGuard],
    loadComponent: () => import('./features/professors/professor-form.component').then(m => m.ProfessorFormComponent)
  },
  { path: '**', redirectTo: 'dashboard' }
];
