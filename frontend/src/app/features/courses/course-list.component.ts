import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';

import { CourseService } from '../../core/course.service';
import { AuthService } from '../../core/auth.service';
import { Course } from '../../core/models';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';

@Component({
  selector: 'app-course-list',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule,
    MatTableModule, MatButtonModule, MatIconModule,
    MatPaginatorModule, MatSlideToggleModule, MatProgressBarModule,
    MatFormFieldModule, MatInputModule
  ],
  template: `
    <div class="page-header">
      <h1>Turmas e Disciplinas</h1>
      <div class="header-actions">
        <mat-slide-toggle [(ngModel)]="includeDisabled" (change)="resetAndLoad()">
          Incluir desabilitadas
        </mat-slide-toggle>
        @if (auth.canManageAcademic()) {
          <a mat-flat-button color="primary" routerLink="/courses/new" style="margin-left: 16px;">
            <mat-icon>add</mat-icon>
            Nova turma
          </a>
        }
      </div>
    </div>

    <div class="card">
      <div class="filter-bar">
        <mat-form-field class="search-field" subscriptSizing="dynamic">
          <mat-label>Buscar por código, título ou semestre</mat-label>
          <mat-icon matPrefix>search</mat-icon>
          <input matInput [ngModel]="search" (ngModelChange)="onSearchChange($event)" placeholder="Ex: CS-301, Arquitetura, 2026.2">
          @if (search) {
            <button mat-icon-button matSuffix type="button" (click)="onSearchChange('')" aria-label="Limpar busca">
              <mat-icon>close</mat-icon>
            </button>
          }
        </mat-form-field>
      </div>

      @if (loading()) {
        <mat-progress-bar mode="indeterminate"></mat-progress-bar>
      }

      @if (data().length === 0 && !loading()) {
        <div class="empty-state">
          <mat-icon style="font-size: 48px; width: 48px; height: 48px; opacity: 0.4;">menu_book</mat-icon>
          <p>Nenhuma turma encontrada.</p>
        </div>
      } @else {
        <table mat-table [dataSource]="data()">
          <ng-container matColumnDef="code">
            <th mat-header-cell *matHeaderCellDef>Código</th>
            <td mat-cell *matCellDef="let c"><strong>{{ c.code }}</strong></td>
          </ng-container>
          <ng-container matColumnDef="title">
            <th mat-header-cell *matHeaderCellDef>Disciplina</th>
            <td mat-cell *matCellDef="let c">{{ c.title }}</td>
          </ng-container>
          <ng-container matColumnDef="professor">
            <th mat-header-cell *matHeaderCellDef>Professor</th>
            <td mat-cell *matCellDef="let c">{{ c.professorName || '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="semester">
            <th mat-header-cell *matHeaderCellDef>Semestre</th>
            <td mat-cell *matCellDef="let c">{{ c.semester }}</td>
          </ng-container>
          <ng-container matColumnDef="occupancy">
            <th mat-header-cell *matHeaderCellDef>Ocupação</th>
            <td mat-cell *matCellDef="let c">
              <div style="min-width: 110px;">
                <div style="font-size: 12px; margin-bottom: 4px;">
                  {{ c.enrolledCount }} / {{ c.maxCapacity }} ({{ c.occupancyRate }}%)
                </div>
                <mat-progress-bar mode="determinate" [value]="c.occupancyRate"></mat-progress-bar>
              </div>
            </td>
          </ng-container>
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let c">
              <span class="status-chip" [class.status-active]="c.status === 'ACTIVE'" [class.status-disable]="c.status === 'DISABLE'">
                {{ c.status === 'ACTIVE' ? 'Ativa' : 'Desabilitada' }}
              </span>
            </td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef class="actions-cell">Ações</th>
            <td mat-cell *matCellDef="let c" class="actions-cell">
              <a mat-icon-button [routerLink]="['/courses', c.id]" aria-label="Abrir turma">
                <mat-icon>{{ auth.canManageAcademic() ? 'edit' : 'visibility' }}</mat-icon>
              </a>
              @if (auth.isAdmin()) {
                @if (c.status === 'ACTIVE') {
                  <button mat-icon-button color="warn" (click)="onDelete(c)" aria-label="Desabilitar">
                    <mat-icon>block</mat-icon>
                  </button>
                } @else {
                  <button mat-icon-button color="primary" (click)="onRestore(c)" aria-label="Restaurar">
                    <mat-icon>restore</mat-icon>
                  </button>
                }
              }
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="columns"></tr>
          <tr mat-row *matRowDef="let row; columns: columns;"></tr>
        </table>

        <mat-paginator
          [length]="totalElements()"
          [pageSize]="pageSize()"
          [pageIndex]="pageIndex()"
          [pageSizeOptions]="[5, 10, 25]"
          (page)="onPage($event)"
          aria-label="Paginação">
        </mat-paginator>
      }
    </div>
  `,
  styles: [`
    .filter-bar { margin-bottom: 16px; }
    .search-field { width: 100%; max-width: 420px; }
  `]
})
export class CourseListComponent {
  private readonly service = inject(CourseService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  readonly columns = ['code', 'title', 'professor', 'semester', 'occupancy', 'status', 'actions'];
  readonly data = signal<Course[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(10);
  readonly loading = signal(false);
  includeDisabled = false;
  search = '';

  private readonly search$ = new Subject<string>();

  constructor() {
    this.search$.pipe(debounceTime(300), distinctUntilChanged()).subscribe(() => this.resetAndLoad());
    this.load();
  }

  onSearchChange(value: string) {
    this.search = value;
    this.search$.next(value);
  }

  resetAndLoad() {
    this.pageIndex.set(0);
    this.load();
  }

  load() {
    this.loading.set(true);
    this.service.list(this.pageIndex(), this.pageSize(), this.includeDisabled, this.search).subscribe({
      next: page => {
        this.data.set(page.content);
        this.totalElements.set(page.totalElements);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  onPage(event: PageEvent) {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.load();
  }

  onDelete(c: Course) {
    this.dialog.open(ConfirmDialogComponent, {
      data: {
        title: 'Desabilitar turma',
        message: `Desabilitar a turma "${c.code} - ${c.title}"?`,
        confirmLabel: 'Desabilitar'
      }
    }).afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.service.softDelete(c.id).subscribe(() => {
          this.snackBar.open('Turma desabilitada', 'OK', { duration: 3000 });
          this.load();
        });
      }
    });
  }

  onRestore(c: Course) {
    this.service.restore(c.id).subscribe(() => {
      this.snackBar.open('Turma restaurada', 'OK', { duration: 3000 });
      this.load();
    });
  }
}
