import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';

const { keycloakMock } = vi.hoisted(() => ({
  keycloakMock: {
    init: vi.fn().mockResolvedValue(true),
    login: vi.fn().mockResolvedValue(undefined),
    logout: vi.fn().mockResolvedValue(undefined),
    updateToken: vi.fn().mockResolvedValue(false),
    authenticated: true as boolean | undefined,
    token: 'access-token' as string | undefined,
    tokenParsed: {
      preferred_username: 'alice',
      realm_access: { roles: ['user', 'linguist'] },
    } as Record<string, unknown> | undefined,
  },
}));

vi.mock('keycloak-js', () => ({
  default: vi.fn(function () {
    return keycloakMock;
  }),
}));

import { AuthService } from './auth';

describe('AuthService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({});
    vi.clearAllMocks();
    keycloakMock.authenticated = true;
    keycloakMock.token = 'access-token';
    keycloakMock.tokenParsed = {
      preferred_username: 'alice',
      realm_access: { roles: ['user', 'linguist'] },
    };
  });

  it('should initialize Keycloak with login-required and PKCE S256', async () => {
    const service = TestBed.inject(AuthService);

    await service.init();

    expect(keycloakMock.init).toHaveBeenCalledWith({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  });

  it('should expose the authenticated user', () => {
    const service = TestBed.inject(AuthService);

    expect(service.isAuthenticated).toBe(true);
    expect(service.username).toBe('alice');
  });

  it('should expose the Keycloak realm roles', () => {
    const service = TestBed.inject(AuthService);

    expect(service.roles).toEqual(['user', 'linguist']);
    expect(service.hasRole('linguist')).toBe(true);
    expect(service.hasRole('admin')).toBe(false);
  });

  it('should return no roles when the token has no realm roles', () => {
    keycloakMock.tokenParsed = { preferred_username: 'alice' };
    const service = TestBed.inject(AuthService);

    expect(service.roles).toEqual([]);
    expect(service.hasRole('user')).toBe(false);
  });

  it('should refresh the access token before returning it', async () => {
    const service = TestBed.inject(AuthService);

    await expect(service.getToken()).resolves.toBe('access-token');
    expect(keycloakMock.updateToken).toHaveBeenCalledWith(30);
  });
});
