import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Course, CourseRequest, Page } from './models';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class CourseService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/courses`;

  list(page = 0, size = 10, includeDisabled = false, search = '', professorId?: number): Observable<Page<Course>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('includeDisabled', includeDisabled);
    if (search.trim()) params = params.set('search', search.trim());
    if (professorId != null) params = params.set('professorId', professorId);
    return this.http.get<Page<Course>>(this.base, { params });
  }

  get(id: number): Observable<Course> {
    return this.http.get<Course>(`${this.base}/${id}`);
  }

  create(payload: CourseRequest): Observable<Course> {
    return this.http.post<Course>(this.base, payload);
  }

  update(id: number, payload: CourseRequest): Observable<Course> {
    return this.http.put<Course>(`${this.base}/${id}`, payload);
  }

  softDelete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  restore(id: number): Observable<Course> {
    return this.http.post<Course>(`${this.base}/${id}/restore`, {});
  }
}
