import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatButtonModule, MatIconModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (auth.isAuthenticated()) {
      <mat-toolbar color="primary">
        <mat-icon>school</mat-icon>
        <span class="brand-title">Academic Portal</span>
        <a mat-button routerLink="/dashboard" routerLinkActive="active-link">
          <mat-icon>dashboard</mat-icon>
          Dashboard
        </a>
        <a mat-button routerLink="/courses" routerLinkActive="active-link">
          <mat-icon>menu_book</mat-icon>
          Turmas
        </a>
        <a mat-button routerLink="/students" routerLinkActive="active-link">
          <mat-icon>group</mat-icon>
          Estudantes
        </a>
        <a mat-button routerLink="/professors" routerLinkActive="active-link">
          <mat-icon>school</mat-icon>
          Professores
        </a>
        <span class="spacer"></span>
        @if (auth.user(); as u) {
          <span class="user-badge">{{ u.name }} ({{ u.role }})</span>
        }
        <button mat-icon-button (click)="auth.logout()" aria-label="Sair">
          <mat-icon>logout</mat-icon>
        </button>
      </mat-toolbar>
    }
    <main class="app-container">
      <router-outlet></router-outlet>
    </main>
  `,
  styles: [`
    .brand-title {
      margin: 0 16px 0 10px;
      font-weight: 500;
    }
    .active-link {
      background-color: rgba(255, 255, 255, 0.16);
    }
    mat-toolbar a {
      margin-left: 4px;
    }
    .user-badge {
      font-size: 13px;
      margin-right: 8px;
      opacity: 0.9;
    }
  `]
})
export class AppComponent {
  readonly auth = inject(AuthService);
}
