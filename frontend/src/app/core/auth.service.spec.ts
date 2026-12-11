import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { AuthService } from './auth.service';
import { AuthResponse } from './models';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should persist tokens and expose role signals after login', () => {
    const mockRes: AuthResponse = {
      accessToken: 'acc-token',
      refreshToken: 'ref-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
      user: { id: 1, name: 'Admin', email: 'admin@test.com', role: 'ADMIN' }
    };

    service.login('admin@test.com', 'sample').subscribe(res => {
      expect(res.user.role).toBe('ADMIN');
    });

    const req = httpMock.expectOne('/api/v1/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush(mockRes);

    expect(service.isAuthenticated()).toBeTrue();
    expect(service.isAdmin()).toBeTrue();
    expect(service.canManageAcademic()).toBeTrue();
    expect(service.getAccessToken()).toBe('acc-token');
  });

  it('should clear session on logout', () => {
    localStorage.setItem('ap_access_token', 'tok');
    service.logout(false);
    expect(service.isAuthenticated()).toBeFalse();
    expect(service.getAccessToken()).toBeNull();
  });
});
