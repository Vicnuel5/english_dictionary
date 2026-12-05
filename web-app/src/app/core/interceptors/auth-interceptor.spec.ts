import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { AuthService } from '../services/auth';
import { authInterceptor } from './auth-interceptor';

const authMock = {
  getToken: vi.fn(),
};

describe('authInterceptor', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    vi.clearAllMocks();
    authMock.getToken.mockReturnValue(of('access-token'));

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: authMock },
      ],
    });

    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('should add the access token to API requests', () => {
    const httpClient = TestBed.inject(HttpClient);

    httpClient.post('/api/word-search', {}).subscribe();

    const request = http.expectOne('/api/word-search');

    expect(request.request.headers.get('Authorization')).toBe('Bearer access-token');
    expect(authMock.getToken).toHaveBeenCalledOnce();

    request.flush([]);
  });

  it('should not add the token to non-API requests', () => {
    const httpClient = TestBed.inject(HttpClient);

    httpClient.get('/assets/config.json').subscribe();

    const request = http.expectOne('/assets/config.json');

    expect(request.request.headers.has('Authorization')).toBe(false);
    expect(authMock.getToken).not.toHaveBeenCalled();

    request.flush({});
  });

  it('should preserve an existing Authorization header', () => {
    const httpClient = TestBed.inject(HttpClient);

    httpClient
      .post('/api/word-search', {}, { headers: { Authorization: 'Bearer external-token' } })
      .subscribe();

    const request = http.expectOne('/api/word-search');

    expect(request.request.headers.get('Authorization')).toBe('Bearer external-token');
    expect(authMock.getToken).not.toHaveBeenCalled();

    request.flush([]);
  });

  it('should propagate errors when no token can be obtained', () => {
    const httpClient = TestBed.inject(HttpClient);
    const error = new Error('No access token available.');
    authMock.getToken.mockReturnValueOnce(throwError(() => error));

    let received: unknown;
    httpClient.post('/api/word-search', {}).subscribe({
      error: (value) => (received = value),
    });

    expect(received).toBe(error);
    http.expectNone('/api/word-search');
  });
});
