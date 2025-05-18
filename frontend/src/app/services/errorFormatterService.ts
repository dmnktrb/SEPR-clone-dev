import {Injectable, SecurityContext} from '@angular/core';
import {DomSanitizer} from '@angular/platform-browser';

@Injectable({
  providedIn: 'root'
})
export class errorFormatterService {

  constructor(
    private domSanitizer: DomSanitizer,
  ) { }

  format(error: any): string {
    if (!error || !error.error) {
      return 'An unknown error occurred.';
    }
  
    let message = '';
  
    const errorData = error.error;
  
    // Check for Problem Details format
    if (typeof errorData === 'object') {
      message = this.domSanitizer.sanitize(SecurityContext.HTML, errorData.detail || errorData.title || 'An error occurred') ?? '';
    } else if (typeof errorData === 'string') {
      message = errorData;
    }
  
    // Optional: Handle list of sub-errors if present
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