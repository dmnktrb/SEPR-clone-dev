import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * A reusable confirmation modal component.
 * Displays a modal with customizable title, message, and buttons.
 * Emits a boolean indicating whether the user confirmed or canceled.
 */
@Component({
  selector: 'app-confirmation-modal',
  templateUrl: './confirmation-modal.component.html',
  imports: [CommonModule],
  standalone: true
})

export class ConfirmationModalComponent {

  /**
   * Title text displayed at the top of the modal
   */
  @Input() title = 'Confirm';

  /**
   * Main message displayed in the modal
   */
  @Input() message = 'Are you sure?';

  /**
   * Text for the confirm button
   */
  @Input() confirmText = 'Yes';

  /**
   * Text for the cancel button
   */
  @Input() cancelText = 'Cancel';

  /**
   * Tailwind CSS classes to style the confirm button
   */
  @Input() confirmColor = 'bg-red-600 hover:bg-red-700';

  /**
   * Emits true if user confirms, false if user cancels
   */
  @Output() confirmed = new EventEmitter<boolean>();

  /**
   * Called when the user clicks the confirm button.
   * Emits 'true' to the parent component.
   */
  confirm(): void {
    this.confirmed.emit(true);
  }

  /**
   * Called when the user clicks the cancel button.
   * Emits 'false' to the parent component.
   */
  cancel(): void {
    this.confirmed.emit(false);
  }
}
