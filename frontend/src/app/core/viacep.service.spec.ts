import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { ViaCepService } from './viacep.service';

describe('ViaCepService', () => {
  let service: ViaCepService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(ViaCepService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should return null without calling HTTP for incomplete CEP', () => {
    let result: unknown = 'unset';
    service.lookup('01310').subscribe(res => (result = res));
    expect(result).toBeNull();
  });

  it('should map ViaCEP response fields cleanly', () => {
    let result: any;
    service.lookup('01310-200').subscribe(res => (result = res));

    const req = httpMock.expectOne('https://viacep.com.br/ws/01310200/json/');
    expect(req.request.method).toBe('GET');
    req.flush({ logradouro: 'Avenida Paulista', localidade: 'São Paulo', uf: 'SP' });

    expect(result).toEqual({
      street: 'Avenida Paulista',
      city: 'São Paulo',
      state: 'SP'
    });
  });

  it('should return null when ViaCEP responds with erro=true', () => {
    let result: unknown = 'unset';
    service.lookup('00000-000').subscribe(res => (result = res));

    const req = httpMock.expectOne('https://viacep.com.br/ws/00000000/json/');
    req.flush({ erro: true });

    expect(result).toBeNull();
  });
});
