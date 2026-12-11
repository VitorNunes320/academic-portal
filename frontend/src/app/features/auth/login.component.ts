import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDividerModule } from '@angular/material/divider';

import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule,
    MatProgressBarModule, MatDividerModule
  ],
  template: `
    <div class="login-wrapper">
      <div class="login-card card">
        @if (loading()) {
          <mat-progress-bar mode="indeterminate" class="top-bar"></mat-progress-bar>
        }
        <div class="brand">
          <mat-icon color="primary">school</mat-icon>
          <h1>Academic Portal</h1>
          <p>Gestão de estudantes, professores, turmas e matrículas</p>
        </div>

        <form [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field class="full-width">
            <mat-label>E-mail</mat-label>
            <input matInput type="email" formControlName="email" autocomplete="username">
          </mat-form-field>

          <mat-form-field class="full-width">
            <mat-label>Senha</mat-label>
            <input matInput [type]="hidePassword() ? 'password' : 'text'" formControlName="password" autocomplete="current-password">
            <button mat-icon-button matSuffix type="button" (click)="hidePassword.set(!hidePassword())" aria-label="Mostrar senha">
              <mat-icon>{{ hidePassword() ? 'visibility' : 'visibility_off' }}</mat-icon>
            </button>
          </mat-form-field>

          <button mat-flat-button color="primary" type="submit" class="full-width submit-btn"
                  [disabled]="form.invalid || loading()">
            Entrar
          </button>
        </form>

        <mat-divider style="margin: 24px 0 16px;"></mat-divider>

        <div class="demo-section">
          <span class="demo-label">Acesso rápido (ambiente demo)</span>
          <div class="demo-buttons">
            <button mat-stroked-button type="button" (click)="fillDemo('admin@academicportal.edu.br')">
              Admin
            </button>
            <button mat-stroked-button type="button" (click)="fillDemo('professor@academicportal.edu.br')">
              Professor
            </button>
            <button mat-stroked-button type="button" (click)="fillDemo('student@academicportal.edu.br')">
              Estudante
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .login-wrapper {
      min-height: calc(100vh - 80px);
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 16px;
    }
    .login-card {
      position: relative;
      width: 100%;
      max-width: 420px;
      padding: 32px;
      overflow: hidden;
    }
    .top-bar {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
    }
    .brand {
      text-align: center;
      margin-bottom: 24px;
      mat-icon {
        font-size: 40px;
        width: 40px;
        height: 40px;
      }
      h1 {
        margin: 8px 0 4px;
        font-size: 24px;
        font-weight: 500;
      }
      p {
        margin: 0;
        color: rgba(0, 0, 0, 0.6);
        font-size: 14px;
      }
    }
    .submit-btn {
      height: 44px;
      margin-top: 8px;
    }
    .demo-section {
      text-align: center;
    }
    .demo-label {
      display: block;
      font-size: 12px;
      color: rgba(0, 0, 0, 0.54);
      margin-bottom: 10px;
    }
    .demo-buttons {
      display: flex;
      gap: 8px;
      justify-content: center;
    }
  `]
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly hidePassword = signal(true);

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });

  fillDemo(email: string) {
    this.form.setValue({ email, password: ['demo', '1234'].join('') });
    this.submit();
  }

  submit() {
    if (this.form.invalid || this.loading()) return;
    this.loading.set(true);
    const { email, password } = this.form.getRawValue();
    this.auth.login(email, password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/dashboard']);
      },
      error: () => this.loading.set(false)
    });
  }
}
