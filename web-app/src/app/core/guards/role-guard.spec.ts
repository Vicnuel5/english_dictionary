import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { vi } from 'vitest';
import { AuthService } from '../services/auth';
import { roleGuard } from './role-guard';

const authMock = {
  hasRole: vi.fn(),
};

const route = {} as ActivatedRouteSnapshot;
const state = {} as RouterStateSnapshot;

describe('roleGuard', () => {
  beforeEach(() => {
    vi.clearAllMocks();

    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthService, useValue: authMock }],
    });
  });

  function run(role: string): boolean | UrlTree {
    return TestBed.runInInjectionContext(() => roleGuard(role)(route, state)) as boolean | UrlTree;
  }

  it('should allow a user with the required role', () => {
    authMock.hasRole.mockImplementation((role: string) => role === 'linguist');

    expect(run('linguist')).toBe(true);
  });

  it('should send a user to Word factory when the linguist role is missing', () => {
    authMock.hasRole.mockImplementation((role: string) => role === 'user');

    const result = run('linguist');

    expect(result instanceof UrlTree).toBe(true);
    expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/word-factory');
  });

  it('should send a linguist to Word types when the user role is missing', () => {
    authMock.hasRole.mockImplementation((role: string) => role === 'linguist');

    const result = run('user');

    expect(result instanceof UrlTree).toBe(true);
    expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/word-types');
  });

  it('should send an account without roles to the access-denied page', () => {
    authMock.hasRole.mockReturnValue(false);

    const result = run('user');

    expect(result instanceof UrlTree).toBe(true);
    expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/no-access');
  });
});
