import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

interface ModalOptions {
  title?: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
  confirmColor?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ModalService {
  private modalResponse = new Subject<boolean>();
  public modalRequested = new Subject<ModalOptions>();

  confirm(options: ModalOptions): Promise<boolean> {
    this.modalRequested.next(options);
    return new Promise(resolve => {
      this.modalResponse.subscribe(result => resolve(result));
    });
  }

  resolve(result: boolean) {
    this.modalResponse.next(result);
  }
}
