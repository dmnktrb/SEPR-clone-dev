import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

interface ModalOptions {
  title?: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
  confirmColor?: string;
}

/**
 * Service to manage modal dialog interactions such as confirmations.
 * Uses RxJS Subjects to request and respond to modal dialogs.
 */
@Injectable({
  providedIn: 'root'
})

export class ModalService {

  /**
   * Subject to emit user's response to the modal dialog.
   */
  private modalResponse = new Subject<boolean>();

  /**
   * Subject to emit a request to show a modal with given options.
   */
  public modalRequested = new Subject<ModalOptions>();

  /**
   * Triggers a modal confirmation dialog and waits for the user response.
   *
   * @param options Modal configuration options (title, message, etc.).
   * @returns A promise resolving to true (confirmed) or false (cancelled).
   */
  confirm(options: ModalOptions): Promise<boolean> {
    this.modalRequested.next(options);
    return new Promise(resolve => {
      this.modalResponse.subscribe(result => resolve(result));
    });
  }

  /**
   * Resolves the modal with the user's response.
   *
   * @param result The user's response: true for confirm, false for cancel.
   */
  resolve(result: boolean) {
    this.modalResponse.next(result);
  }
}

/**
 * Interface representing the options that can be passed to a modal.
 */
interface ModalOptions {
  title?: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
  confirmColor?: string;
}
