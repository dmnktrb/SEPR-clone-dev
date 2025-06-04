import {Injectable} from '@angular/core';
import { Router } from '@angular/router';
import {AuthService} from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
/**
 * AuthGuard is used to protect routes from unauthenticated users.
 * Only allows navigation if the user is logged in.
 */
@Injectable({
  providedIn: 'root',
})
export class AuthGuard {

  /**
   * Constructs the AuthGuard with dependencies.
   *
   * @param authService Service to check user authentication.
   * @param router Angular router to redirect if authentication fails.
   */
  constructor(private authService: AuthService, private router: Router) {}

  /**
   * Determines whether the route can be activated.
   * Grants access if the user is logged in; otherwise, redirects to login page.
   *
   * @returns boolean indicating if the user is authorized to access the route.
   */
  canActivate(): boolean {
    if (this.authService.isLoggedIn()) {
      return true;
    } else {
      this.router.navigate(['/login']);
      return false;
    }
  }
}
