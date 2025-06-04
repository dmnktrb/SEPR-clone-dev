import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/**
 * AdminGuard is used to protect routes from unauthorized access.
 * Only allows navigation if the user is logged in and has the ADMIN role.
 */
@Injectable({
  providedIn: 'root',
})
export class AdminGuard {

  /**
   * Constructs the AdminGuard with dependencies.
   *
   * @param authService Service to check authentication and user roles.
   * @param router Angular router to navigate in case of unauthorized access.
   */
  constructor(private authService: AuthService, private router: Router) {}

  /**
   * Checks whether the route can be activated.
   * Allows access if the user is logged in and has the 'ADMIN' role.
   * Redirects to the home page otherwise.
   *
   * @returns boolean indicating whether the route activation is allowed.
   */
  canActivate(): boolean {
    if (
      this.authService.isLoggedIn() &&
      this.authService.getUserRole() === 'ADMIN'
    ) {
      return true;
    } else {
      this.router.navigate(['/']);
      return false;
    }
  }
}
