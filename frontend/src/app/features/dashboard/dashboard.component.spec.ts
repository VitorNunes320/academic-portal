import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { of } from 'rxjs';

import { DashboardComponent } from './dashboard.component';
import { DashboardService } from '../../core/dashboard.service';
import { AuthService } from '../../core/auth.service';
import { DashboardSummary } from '../../core/models';

describe('DashboardComponent', () => {
  const mockSummary: DashboardSummary = {
    activeStudents: 5,
    totalStudents: 6,
    activeProfessors: 3,
    activeCourses: 4,
    activeEnrollments: 8,
    averageOccupancyRate: 12.5,
    averageGrade: 8.89,
    topCourses: [
      {
        id: 1,
        code: 'CS-301',
        title: 'Arquitetura de Software Moderna',
        professorName: 'Dr. Ricardo Mendes',
        enrolledCount: 3,
        maxCapacity: 30,
        occupancyRate: 10
      }
    ]
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        { provide: DashboardService, useValue: { getSummary: () => of(mockSummary) } },
        { provide: AuthService, useValue: { canManageAcademic: () => true } }
      ]
    }).compileComponents();
  });

  it('should render KPI values and course occupancy list', () => {
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    const text = fixture.nativeElement.textContent as string;

    expect(text).toContain('Dashboard Acadêmico');
    expect(text).toContain('CS-301');
    expect(text).toContain('Dr. Ricardo Mendes');
  });
});
