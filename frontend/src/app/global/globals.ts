import {Injectable} from '@angular/core';

@Injectable({
  providedIn: 'root'
})

/**
 * Globals service to manage environment-specific configurations
 * Provides the backend URL dynamically based on the application context.
 */
export class Globals {
  /**
   * Readonly property that holds the backend API URL.
   */
  readonly backendUri: string = this.findBackendUrl();

  /**
   * Determines the backend URL based on the current window location.
   * Returns a local development server URL if the app runs locally (port 4200),
   * otherwise, constructs the URL based on the deployed environment.
   *
   * @returns Backend URL as string.
   */
  private findBackendUrl(): string {
    if (window.location.port === '4200') {
      return 'http://localhost:8080/api/v1';
    } else {
      return window.location.protocol + '//' + window.location.host + window.location.pathname + 'api/v1';
    }
  }
}


