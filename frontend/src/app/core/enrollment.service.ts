import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Enrollment, EnrollmentStatus, Page } from './models';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class EnrollmentService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/enrollments`;

  list(courseId?: number, studentId?: number, status?: EnrollmentStatus, page = 0, size = 50): Observable<Page<Enrollment>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (courseId != null) params = params.set('courseId', courseId);
    if (studentId != null) params = params.set('studentId', studentId);
    if (status) params = params.set('status', status);
    return this.http.get<Page<Enrollment>>(this.base, { params });
  }

  enroll(studentId: number, courseId: number): Observable<Enrollment> {
    return this.http.post<Enrollment>(this.base, { studentId, courseId });
  }

  updateGrade(id: number, grade: number, status?: EnrollmentStatus): Observable<Enrollment> {
    return this.http.patch<Enrollment>(`${this.base}/${id}/grade`, { grade, status });
  }

  drop(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
