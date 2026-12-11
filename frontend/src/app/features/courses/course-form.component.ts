import { Component, OnInit, inject, input, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import { CourseService } from '../../core/course.service';
import { ProfessorService } from '../../core/professor.service';
import { StudentService } from '../../core/student.service';
import { EnrollmentService } from '../../core/enrollment.service';
import { AuthService } from '../../core/auth.service';
import { Course, CourseRequest, Enrollment, Professor, Student } from '../../core/models';

@Component({
  selector: 'app-course-form',
  standalone: true,
  imports: [
    CommonModule, FormsModule, ReactiveFormsModule, RouterLink,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatTableModule, MatProgressBarModule
  ],
  template: `
    <div class="page-header">
      <h1>{{ isEdit() ? 'Detalhes da Turma' : 'Nova Turma' }}</h1>
      <a mat-stroked-button routerLink="/courses">
        <mat-icon>arrow_back</mat-icon>
        Voltar
      </a>
    </div>

    <div class="card">
      @if (loading()) {
        <mat-progress-bar mode="indeterminate" style="margin-bottom: 16px;"></mat-progress-bar>
      }
      <form [formGroup]="form" (ngSubmit)="save()">
        <div class="form-grid">
          <mat-form-field>
            <mat-label>Código</mat-label>
            <input matInput formControlName="code" maxlength="30" placeholder="CS-301">
          </mat-form-field>

          <mat-form-field>
            <mat-label>Semestre</mat-label>
            <input matInput formControlName="semester" maxlength="20" placeholder="2026.2">
          </mat-form-field>

          <mat-form-field class="span-2">
            <mat-label>Título da disciplina</mat-label>
            <input matInput formControlName="title" maxlength="160">
          </mat-form-field>

          <mat-form-field>
            <mat-label>Créditos</mat-label>
            <input matInput type="number" formControlName="credits" min="1" max="20">
          </mat-form-field>

          <mat-form-field>
            <mat-label>Capacidade máxima</mat-label>
            <input matInput type="number" formControlName="maxCapacity" min="1" max="500">
          </mat-form-field>

          <mat-form-field class="span-2">
            <mat-label>Professor responsável</mat-label>
            <mat-select formControlName="professorId">
              <mat-option [value]="null">Sem professor atribuído</mat-option>
              @for (p of professors(); track p.id) {
                <mat-option [value]="p.id">{{ p.name }} ({{ p.emailAddress }})</mat-option>
              }
            </mat-select>
          </mat-form-field>

          <mat-form-field class="span-2">
            <mat-label>Ementa / Descrição</mat-label>
            <textarea matInput formControlName="description" rows="3" maxlength="500"></textarea>
          </mat-form-field>
        </div>

        @if (auth.canManageAcademic()) {
          <div class="form-actions">
            <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || saving()">
              <mat-icon>save</mat-icon>
              {{ isEdit() ? 'Salvar alterações' : 'Criar turma' }}
            </button>
          </div>
        }
      </form>
    </div>

    @if (isEdit() && course(); as c) {
      <div class="card">
        <div class="section-header">
          <div>
            <h2>Matrículas ({{ c.enrolledCount }} / {{ c.maxCapacity }})</h2>
            <p class="subtitle">Vagas disponíveis: {{ c.availableSeats }}</p>
          </div>

          <div class="enroll-bar">
            <mat-form-field subscriptSizing="dynamic" style="min-width: 260px;">
              <mat-label>Selecionar estudante</mat-label>
              <mat-select [(ngModel)]="selectedStudentId">
                @for (s of students(); track s.id) {
                  <mat-option [value]="s.id">{{ s.name }} ({{ s.studentNumber }})</mat-option>
                }
              </mat-select>
            </mat-form-field>
            <button mat-flat-button color="primary" type="button"
                    [disabled]="!selectedStudentId || c.availableSeats <= 0"
                    (click)="enrollStudent()">
              <mat-icon>person_add</mat-icon>
              Matricular
            </button>
          </div>
        </div>

        @if (enrollments().length === 0) {
          <div class="empty-state">Nenhum estudante matriculado nesta turma.</div>
        } @else {
          <table mat-table [dataSource]="enrollments()">
            <ng-container matColumnDef="student">
              <th mat-header-cell *matHeaderCellDef>Estudante</th>
              <td mat-cell *matCellDef="let e">
                <strong>{{ e.studentName }}</strong>
                <div style="font-size: 12px; color: rgba(0,0,0,0.54);">{{ e.studentNumber }}</div>
              </td>
            </ng-container>
            <ng-container matColumnDef="status">
              <th mat-header-cell *matHeaderCellDef>Status</th>
              <td mat-cell *matCellDef="let e">
                <span class="status-chip"
                      [class.status-active]="e.status !== 'DROPPED'"
                      [class.status-disable]="e.status === 'DROPPED'">
                  {{ e.status }}
                </span>
              </td>
            </ng-container>
            <ng-container matColumnDef="grade">
              <th mat-header-cell *matHeaderCellDef>Nota (0–10)</th>
              <td mat-cell *matCellDef="let e">
                @if (auth.canManageAcademic() && e.status !== 'DROPPED') {
                  <div class="grade-inline">
                    <input type="number" min="0" max="10" step="0.1"
                           [ngModel]="gradeDrafts[e.id] ?? e.grade"
                           (ngModelChange)="gradeDrafts[e.id] = $event"
                           class="grade-input">
                    <button mat-icon-button color="primary" type="button" (click)="saveGrade(e)" aria-label="Salvar nota">
                      <mat-icon>check</mat-icon>
                    </button>
                  </div>
                } @else {
                  {{ e.grade != null ? (e.grade | number:'1.1-2') : '—' }}
                }
              </td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef class="actions-cell">Ações</th>
              <td mat-cell *matCellDef="let e" class="actions-cell">
                @if (auth.canManageAcademic() && e.status !== 'DROPPED') {
                  <button mat-icon-button color="warn" type="button" (click)="dropEnrollment(e)" aria-label="Trancar matrícula">
                    <mat-icon>person_remove</mat-icon>
                  </button>
                }
              </td>
            </ng-container>

            <tr mat-header-row *matHeaderRowDef="enrollmentColumns"></tr>
            <tr mat-row *matRowDef="let row; columns: enrollmentColumns;"></tr>
          </table>
        }
      </div>
    }
  `,
  styles: [`
    .form-grid {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 16px;
    }
    .span-2 { grid-column: span 2; }
    .form-actions {
      display: flex;
      justify-content: flex-end;
      margin-top: 16px;
    }
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 16px;
      margin-bottom: 16px;
      h2 { margin: 0; font-size: 18px; font-weight: 500; }
      .subtitle { margin: 4px 0 0; font-size: 13px; color: rgba(0, 0, 0, 0.54); }
    }
    .enroll-bar {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    .grade-inline {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }
    .grade-input {
      width: 72px;
      padding: 6px 8px;
      border: 1px solid rgba(0, 0, 0, 0.24);
      border-radius: 4px;
      font-size: 14px;
    }
  `]
})
export class CourseFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);
  private readonly courseService = inject(CourseService);
  private readonly professorService = inject(ProfessorService);
  private readonly studentService = inject(StudentService);
  private readonly enrollmentService = inject(EnrollmentService);
  readonly auth = inject(AuthService);

  readonly id = input<string>();
  readonly isEdit = signal(false);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly course = signal<Course | null>(null);
  readonly professors = signal<Professor[]>([]);
  readonly students = signal<Student[]>([]);
  readonly enrollments = signal<Enrollment[]>([]);

  readonly enrollmentColumns = ['student', 'status', 'grade', 'actions'];
  selectedStudentId: number | null = null;
  gradeDrafts: Record<number, number | undefined> = {};

  readonly form = this.fb.nonNullable.group({
    code: ['', [Validators.required, Validators.maxLength(30)]],
    title: ['', [Validators.required, Validators.maxLength(160)]],
    description: [''],
    credits: [4, [Validators.required, Validators.min(1), Validators.max(20)]],
    maxCapacity: [30, [Validators.required, Validators.min(1), Validators.max(500)]],
    semester: ['2026.2', [Validators.required, Validators.maxLength(20)]],
    professorId: [null as number | null]
  });

  ngOnInit() {
    if (!this.auth.canManageAcademic()) {
      this.form.disable();
    }

    this.professorService.list(0, 100, false).subscribe(p => this.professors.set(p.content));

    const idVal = this.id();
    if (idVal) {
      this.isEdit.set(true);
      this.studentService.list(0, 100, false).subscribe(s => this.students.set(s.content));
      this.loadCourse(Number(idVal));
    }
  }

  loadCourse(courseId: number) {
    this.loading.set(true);
    this.courseService.get(courseId).subscribe({
      next: c => {
        this.course.set(c);
        this.form.patchValue({
          code: c.code,
          title: c.title,
          description: c.description ?? '',
          credits: c.credits,
          maxCapacity: c.maxCapacity,
          semester: c.semester,
          professorId: c.professorId ?? null
        });
        this.loading.set(false);
        this.loadEnrollments(courseId);
      },
      error: () => this.loading.set(false)
    });
  }

  loadEnrollments(courseId: number) {
    this.enrollmentService.list(courseId).subscribe(page => this.enrollments.set(page.content));
  }

  save() {
    if (this.form.invalid || this.saving()) return;
    this.saving.set(true);
    const payload = this.form.getRawValue() as CourseRequest;
    const obs = this.isEdit()
      ? this.courseService.update(Number(this.id()), payload)
      : this.courseService.create(payload);

    obs.subscribe({
      next: saved => {
        this.saving.set(false);
        this.snackBar.open(this.isEdit() ? 'Turma atualizada' : 'Turma criada', 'OK', { duration: 3000 });
        if (!this.isEdit()) {
          this.router.navigate(['/courses', saved.id]);
        } else {
          this.course.set(saved);
        }
      },
      error: () => this.saving.set(false)
    });
  }

  enrollStudent() {
    const c = this.course();
    if (!c || !this.selectedStudentId) return;
    this.enrollmentService.enroll(this.selectedStudentId, c.id).subscribe(() => {
      this.snackBar.open('Estudante matriculado na turma', 'OK', { duration: 3000 });
      this.selectedStudentId = null;
      this.loadCourse(c.id);
    });
  }

  saveGrade(e: Enrollment) {
    const grade = this.gradeDrafts[e.id] ?? e.grade;
    if (grade == null || grade < 0 || grade > 10) {
      this.snackBar.open('Informe uma nota entre 0 e 10', 'OK', { duration: 3000 });
      return;
    }
    this.enrollmentService.updateGrade(e.id, Number(grade), 'COMPLETED').subscribe(() => {
      this.snackBar.open('Nota atualizada', 'OK', { duration: 2500 });
      const c = this.course();
      if (c) this.loadEnrollments(c.id);
    });
  }

  dropEnrollment(e: Enrollment) {
    this.enrollmentService.drop(e.id).subscribe(() => {
      this.snackBar.open('Matrícula trancada', 'OK', { duration: 3000 });
      const c = this.course();
      if (c) this.loadCourse(c.id);
    });
  }
}
