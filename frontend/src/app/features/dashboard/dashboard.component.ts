import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { CommonModule, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import { DashboardService } from '../../core/dashboard.service';
import { AuthService } from '../../core/auth.service';
import { DashboardSummary } from '../../core/models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, DecimalPipe, RouterLink, MatIconModule, MatButtonModule, MatProgressBarModule],
  template: `
    <div class="page-header">
      <div>
        <h1>Dashboard Acadêmico</h1>
        <p class="subtitle">Visão geral em tempo real de alunos, professores, turmas e matrículas</p>
      </div>
      @if (auth.canManageAcademic()) {
        <a mat-flat-button color="primary" routerLink="/courses/new">
          <mat-icon>add</mat-icon>
          Nova turma
        </a>
      }
    </div>

    @if (loading()) {
      <mat-progress-bar mode="indeterminate" style="margin-bottom: 16px;"></mat-progress-bar>
    }

    @if (summary(); as s) {
      <div class="kpi-grid">
        <div class="kpi-card card">
          <div class="kpi-icon blue"><mat-icon>group</mat-icon></div>
          <div>
            <div class="kpi-value">{{ s.activeStudents }}</div>
            <div class="kpi-label">Estudantes ativos ({{ s.totalStudents }} total)</div>
          </div>
        </div>
        <div class="kpi-card card">
          <div class="kpi-icon indigo"><mat-icon>school</mat-icon></div>
          <div>
            <div class="kpi-value">{{ s.activeProfessors }}</div>
            <div class="kpi-label">Professores ativos</div>
          </div>
        </div>
        <div class="kpi-card card">
          <div class="kpi-icon teal"><mat-icon>menu_book</mat-icon></div>
          <div>
            <div class="kpi-value">{{ s.activeCourses }}</div>
            <div class="kpi-label">Turmas ativas</div>
          </div>
        </div>
        <div class="kpi-card card">
          <div class="kpi-icon amber"><mat-icon>assignment_turned_in</mat-icon></div>
          <div>
            <div class="kpi-value">{{ s.activeEnrollments }}</div>
            <div class="kpi-label">Matrículas ativas</div>
          </div>
        </div>
        <div class="kpi-card card">
          <div class="kpi-icon green"><mat-icon>pie_chart</mat-icon></div>
          <div>
            <div class="kpi-value">{{ s.averageOccupancyRate | number:'1.1-1' }}%</div>
            <div class="kpi-label">Ocupação média das turmas</div>
          </div>
        </div>
        <div class="kpi-card card">
          <div class="kpi-icon purple"><mat-icon>grade</mat-icon></div>
          <div>
            <div class="kpi-value">{{ s.averageGrade | number:'1.2-2' }}</div>
            <div class="kpi-label">Média geral de notas</div>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="section-header">
          <h2>Ocupação das Turmas</h2>
          <a mat-stroked-button routerLink="/courses">Ver todas as turmas</a>
        </div>

        @if (s.topCourses.length === 0) {
          <div class="empty-state">Nenhuma turma ativa cadastrada.</div>
        } @else {
          <div class="occupancy-list">
            @for (c of s.topCourses; track c.id) {
              <div class="occupancy-row">
                <div class="course-meta">
                  <a [routerLink]="['/courses', c.id]" class="course-link">
                    <strong>{{ c.code }}</strong> — {{ c.title }}
                  </a>
                  <span class="prof-name">{{ c.professorName }}</span>
                </div>
                <div class="occupancy-bar-wrap">
                  <div class="bar-labels">
                    <span>{{ c.enrolledCount }} / {{ c.maxCapacity }} vagas</span>
                    <strong>{{ c.occupancyRate | number:'1.0-1' }}%</strong>
                  </div>
                  <mat-progress-bar mode="determinate" [value]="c.occupancyRate"></mat-progress-bar>
                </div>
              </div>
            }
          </div>
        }
      </div>
    }
  `,
  styles: [`
    .subtitle {
      margin: 4px 0 0;
      color: rgba(0, 0, 0, 0.54);
      font-size: 14px;
    }
    .kpi-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
      gap: 16px;
      margin-bottom: 16px;
    }
    .kpi-card {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 0;
      padding: 20px;
    }
    .kpi-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      &.blue { background: #e3f2fd; color: #1565c0; }
      &.indigo { background: #e8eaf6; color: #283593; }
      &.teal { background: #e0f2f1; color: #00695c; }
      &.amber { background: #fff8e1; color: #ef6c00; }
      &.green { background: #e8f5e9; color: #2e7d32; }
      &.purple { background: #f3e5f5; color: #6a1b9a; }
    }
    .kpi-value {
      font-size: 28px;
      font-weight: 500;
      line-height: 1.1;
    }
    .kpi-label {
      font-size: 13px;
      color: rgba(0, 0, 0, 0.6);
      margin-top: 4px;
    }
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      h2 { margin: 0; font-size: 18px; font-weight: 500; }
    }
    .occupancy-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .occupancy-row {
      display: grid;
      grid-template-columns: 1fr 260px;
      gap: 16px;
      align-items: center;
      padding-bottom: 12px;
      border-bottom: 1px solid rgba(0, 0, 0, 0.06);
    }
    .course-meta {
      display: flex;
      flex-direction: column;
      gap: 4px;
    }
    .course-link {
      color: inherit;
      text-decoration: none;
      &:hover { text-decoration: underline; }
    }
    .prof-name {
      font-size: 12px;
      color: rgba(0, 0, 0, 0.54);
    }
    .bar-labels {
      display: flex;
      justify-content: space-between;
      font-size: 12px;
      margin-bottom: 6px;
    }
    @media (max-width: 680px) {
      .occupancy-row { grid-template-columns: 1fr; }
    }
  `]
})
export class DashboardComponent {
  private readonly dashboardService = inject(DashboardService);
  readonly auth = inject(AuthService);

  readonly summary = signal<DashboardSummary | null>(null);
  readonly loading = signal(false);

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.dashboardService.getSummary().subscribe({
      next: data => {
        this.summary.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
