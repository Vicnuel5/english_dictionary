import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';

const KEYCLOAK_URL = 'http://localhost:8080';
const KEYCLOAK_REALM = 'english_dictionary';
const KEYCLOAK_CLIENT_ID = 'english-dictionary-client';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = new Keycloak({
    url: KEYCLOAK_URL,
    realm: KEYCLOAK_REALM,
    clientId: KEYCLOAK_CLIENT_ID,
  });

  private initialization: Promise<void> | null = null;

  /**
   * Initializes Keycloak before the Angular app boots.
   *
   * `login-required` redirects unauthenticated users to the Keycloak login
   * page immediately, so every route is protected.
   */
  init(): Promise<void> {
    this.initialization ??= this.initialize();
    return this.initialization;
  }

  get isAuthenticated(): boolean {
    return this.keycloak.authenticated ?? false;
  }

  get username(): string | undefined {
    return this.keycloak.tokenParsed?.['preferred_username'] as string | undefined;
  }

  get roles(): string[] {
    const realmAccess = this.keycloak.tokenParsed?.['realm_access'] as
      | { roles?: unknown }
      | undefined;

    return Array.isArray(realmAccess?.roles)
      ? realmAccess.roles.filter((role): role is string => typeof role === 'string')
      : [];
  }

  hasRole(role: string): boolean {
    return this.roles.includes(role);
  }

  async login(): Promise<void> {
    await this.keycloak.login({ redirectUri: window.location.href });
  }

  async logout(): Promise<void> {
    await this.keycloak.logout({ redirectUri: window.location.origin });
  }

  /**
   * Returns a valid access token, refreshing it when it is about to expire.
   * Useful for an HTTP interceptor when the API starts validating tokens.
   */
  async getToken(): Promise<string> {
    await this.keycloak.updateToken(30);

    if (!this.keycloak.token) {
      throw new Error('No access token available.');
    }

    return this.keycloak.token;
  }

  private async initialize(): Promise<void> {
    await this.keycloak.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  }
}
