import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { App } from './app';
import { AuthService } from './core/services/auth';

const authMock = {
  username: 'alice' as string | undefined,
  isAuthenticated: true,
  init: vi.fn().mockResolvedValue(undefined),
  login: vi.fn().mockResolvedValue(undefined),
  logout: vi.fn().mockResolvedValue(undefined),
  getToken: vi.fn().mockResolvedValue('access-token'),
};

describe('App', () => {
  beforeEach(async () => {
    vi.clearAllMocks();
    authMock.username = 'alice';

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), { provide: AuthService, useValue: authMock }],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render the navigation bar', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    const links = compiled.querySelectorAll('nav a');

    expect(links.length).toBe(3);
    expect(links[0].textContent).toContain('Word factory');
    expect(links[1].textContent).toContain('Search');
    expect(links[2].textContent).toContain('Word types');
  });

  it('should show the signed-in user', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.account__user')?.textContent).toContain('alice');
  });

  it('should log out when the sign-out button is clicked', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    compiled.querySelector<HTMLButtonElement>('.account__logout')?.click();

    expect(authMock.logout).toHaveBeenCalledOnce();
  });
});
