import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Notifications } from './core/components/notifications/notifications';
import { AuthService } from './core/services/auth';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, Notifications],
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly auth = inject(AuthService);

  protected get username(): string | undefined {
    return this.auth.username;
  }

  protected hasRole(role: string): boolean {
    return this.auth.hasRole(role);
  }

  protected logout(): void {
    void this.auth.logout();
  }
}
