import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { AuthService } from 'src/app/services/auth.service';

interface Performance {
  id: number;
  startDateTime: string;
  endDateTime: string;
  hallPlan: string;
  tickets: TicketType[];
}

interface TicketType {
  name: string;
  price: number;
}

@Component({
  selector: 'app-create-event-page',
  imports: [
    CommonModule,
    ReactiveFormsModule
  ],
  templateUrl: './create-event-page.component.html',
  styleUrl: './create-event-page.component.scss'
})
export class CreateEventPageComponent implements OnInit {
  eventForm: FormGroup;
  showPerformanceModal = false;
  currentPerformanceIndex: number | null = null;
  performanceForm: FormGroup;
  categories = ['Theater', 'Music', 'Sports', 'Conference', 'Exhibition'];
  hallPlans = ['Theater template', 'Concert hall template', 'Stadium template'];
  selectedFile: File | null = null;
  fileName = 'No file chosen';
  performances: Performance[] = [];
  nextPerformanceId = 1;

  constructor(private fb: FormBuilder, private authService: AuthService) {
    this.eventForm = this.fb.group({
      title: ['', Validators.required],
      details: ['', Validators.required],
      isDraft: [true],
      category: ['Theater'],
      author: ['admin'],
      performances: this.fb.array([])
    });

    // Create the performance form with the dateTimeValidator
    this.performanceForm = this.fb.group({
      startDateTime: ['', Validators.required],
      endDateTime: ['', Validators.required],
      hallPlan: ['', Validators.required],
      tickets: this.fb.array([
        this.createTicketType('Premium Seat', 120),
        this.createTicketType('Standard Seat', 80),
        this.createTicketType('Economy Seat', 50),
        this.createTicketType('Standing Area', 30)
      ])
    }, { validators: this.dateTimeValidator() });
  }

  ngOnInit(): void {
  }

  createTicketType(name: string, price: number): FormGroup {
    return this.fb.group({
      name: [name],
      price: [price, [Validators.required, Validators.min(0)]]
    });
  }

  get ticketsArray(): FormArray {
    return this.performanceForm.get('tickets') as FormArray;
  }

  addTicketType(): void {
    this.ticketsArray.push(this.createTicketType('', 0));
  }

  removeTicketType(index: number): void {
    if (this.ticketsArray.length > 1) {
      this.ticketsArray.removeAt(index);
    }
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length) {
      this.selectedFile = input.files[0];
      this.fileName = this.selectedFile.name;
    }
  }

  openPerformanceModal(index?: number): void {
    this.performanceForm.setErrors(null);
    
    if (index !== undefined) {
      this.currentPerformanceIndex = index;
      const performance = this.performances[index];
      
      while (this.ticketsArray.length) {
        this.ticketsArray.removeAt(0);
      }
      
      // Set form values - making sure to format the date-time strings correctly
      this.performanceForm.patchValue({
        startDateTime: this.formatDateTimeForInput(performance.startDateTime),
        endDateTime: this.formatDateTimeForInput(performance.endDateTime),
        hallPlan: performance.hallPlan
      });
      
      performance.tickets.forEach(ticket => {
        this.ticketsArray.push(this.createTicketType(ticket.name, ticket.price));
      });
    } else {
      this.currentPerformanceIndex = null;
      this.performanceForm.reset();
      
      while (this.ticketsArray.length) {
        this.ticketsArray.removeAt(0);
      }
      
      this.ticketsArray.push(this.createTicketType('Premium Seat', 120));
      this.ticketsArray.push(this.createTicketType('Standard Seat', 80));
      this.ticketsArray.push(this.createTicketType('Economy Seat', 50));
      this.ticketsArray.push(this.createTicketType('Standing Area', 30));
    }
    
    this.showPerformanceModal = true;
  }

  // Helper method to format ISO date strings for datetime-local inputs
  formatDateTimeForInput(dateTimeString: string): string {
    if (!dateTimeString) return '';
    const date = new Date(dateTimeString);
    
    // Get local date components
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    
    // Format as YYYY-MM-DDThh:mm (datetime-local format)
    return `${year}-${month}-${day}T${hours}:${minutes}`;
  }

  closePerformanceModal(): void {
    this.showPerformanceModal = false;
  }

  savePerformance(): void {
    if (this.performanceForm.valid) {
      const formValue = this.performanceForm.value;
      
      const performance: Performance = {
        id: this.currentPerformanceIndex !== null ? 
          this.performances[this.currentPerformanceIndex].id : 
          this.nextPerformanceId++,
        startDateTime: new Date(formValue.startDateTime).toISOString(),
        endDateTime: new Date(formValue.endDateTime).toISOString(),
        hallPlan: formValue.hallPlan,
        tickets: formValue.tickets
      };
      
      if (this.currentPerformanceIndex !== null) {
        // Update existing performance
        this.performances[this.currentPerformanceIndex] = performance;
      } else {
        // Add new performance
        this.performances.push(performance);
      }
      
      this.closePerformanceModal();
    } else {
      // Mark all form controls as touched to show validation errors
      this.markFormGroupTouched(this.performanceForm);
    }
  }

  removePerformance(index: number): void {
    this.performances.splice(index, 1);
  }

  publishEvent(): void {
    if (this.eventForm.valid && this.performances.length > 0) {
      const eventData = {
        ...this.eventForm.value,
        performances: this.performances,
        image: this.selectedFile
      };
      
      console.log('Event data:', eventData);
      // Additional logic for form submission
    } else {
      // Mark all form controls as touched to show validation errors
      this.markFormGroupTouched(this.eventForm);
    }
  }

  // Use this to display in summary in performance list
  getHighestPrice(performance: Performance): number {
    return Math.max(...performance.tickets.map(ticket => ticket.price));
  }

  // Helper method to mark all controls in a form group as touched
  private markFormGroupTouched(formGroup: FormGroup): void {
    Object.values(formGroup.controls).forEach(control => {
      control.markAsTouched();

      if (control instanceof FormGroup) {
        this.markFormGroupTouched(control);
      }
    });
  }

  backToEvents(): void {
    // Navigation logic to go back to events page
    console.log('Navigating back to events');
  }

  formatDateTime(dateTimeString: string): string {
    if (!dateTimeString) return '';
    const date = new Date(dateTimeString);
    return date.toLocaleString('en-US', {
      weekday: 'short',
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  private dateTimeValidator(): ValidatorFn {
    return (group: FormGroup): ValidationErrors | null => {
      const start = group.get('startDateTime')?.value;
      const end = group.get('endDateTime')?.value;
      
      if (start && end && new Date(start) >= new Date(end)) {
        return { dateTimeRangeInvalid: true };
      }
      return null;
    };
  }

  removeImage(): void {
    this.selectedFile = null;
    this.fileName = 'No file chosen';
    // If you want to also clear the file input value:
    const fileInput = document.getElementById('file-upload') as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin();
  }
}