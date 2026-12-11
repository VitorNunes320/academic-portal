import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';

import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);

  // Only attach Bearer token to internal API requests (skip external calls like ViaCEP)
  if (!req.url.startsWith('/api') || req.url.includes('/api/v1/auth/login') || req.url.includes('/api/v1/auth/register') || req.url.includes('/api/v1/auth/refresh')) {
    return next(req);
  }

  const token = auth.getAccessToken();
  const authReq = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(authReq).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401 && auth.getRefreshToken()) {
        return auth.refresh().pipe(
          switchMap(res => {
            const retried = req.clone({ setHeaders: { Authorization: `Bearer ${res.accessToken}` } });
            return next(retried);
          }),
          catchError(refreshErr => {
            auth.logout(true);
            return throwError(() => refreshErr);
          })
        );
      }
      if (err.status === 401) {
        auth.logout(true);
      }
      return throwError(() => err);
    })
  );
};
