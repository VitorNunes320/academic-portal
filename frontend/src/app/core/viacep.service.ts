import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

export interface ViaCepResult {
  street: string;
  city: string;
  state: string;
}

interface ViaCepRaw {
  logradouro?: string;
  localidade?: string;
  uf?: string;
  erro?: boolean;
}

@Injectable({ providedIn: 'root' })
export class ViaCepService {
  private readonly http = inject(HttpClient);

  lookup(zipCode: string): Observable<ViaCepResult | null> {
    const digits = zipCode.replace(/\D/g, '');
    if (digits.length !== 8) {
      return of(null);
    }
    return this.http.get<ViaCepRaw>(`https://viacep.com.br/ws/${digits}/json/`).pipe(
      map(res => {
        if (!res || res.erro) return null;
        return {
          street: res.logradouro ?? '',
          city: res.localidade ?? '',
          state: res.uf ?? ''
        };
      }),
      catchError(() => of(null))
    );
  }
}
