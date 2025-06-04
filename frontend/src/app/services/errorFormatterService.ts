import {Injectable, SecurityContext} from '@angular/core';
import {DomSanitizer} from '@angular/platform-browser';

@Injectable({
  providedIn: 'root'
})
export class errorFormatterService {
  /**
   * Constructs the errorFormatterService with required dependencies.
   *
   * @param domSanitizer Angular DomSanitizer to safely sanitize HTML content.
   */
  constructor(private domSanitizer: DomSanitizer) {}

  /**
   * Formats a backend error object into a sanitized, user-friendly HTML string.
   * Supports various error structures and includes nested validation errors.
   *
   * @param error The error object returned from the backend.
   * @returns A formatted, safe HTML error message string.
   */
  format(error: any): string {
    if (!error || !error.error) {
      return 'An unknown error occurred.';
    }

    let message = '';
    const errorData = error.error;

    if (typeof errorData === 'object') {
      message =
        this.domSanitizer.sanitize(
          SecurityContext.HTML,
          errorData.detail || errorData.title || 'An error occurred'
        ) ?? '';
    }
    else if (typeof errorData === 'string') {
      message = errorData;
    }
    if (Array.isArray(errorData.errors)) {
      message += ':<ul>';
      for (const e of errorData.errors) {
        const sanE = this.domSanitizer.sanitize(SecurityContext.HTML, e);
        message += `<li>${sanE}</li>`;
      }
      message += '</ul>';
    } else {
      message += '.';
    }

    return message || 'An error occurred.';
  }
}
