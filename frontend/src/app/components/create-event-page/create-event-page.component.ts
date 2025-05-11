import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from 'src/app/services/auth.service';

interface Performance {
  id: number;
  date: string;
  time: string;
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
  styleUrl: './create-event-page.component.css'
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

    this.performanceForm = this.fb.group({
      date: ['', Validators.required],
      time: ['', Validators.required],
      hallPlan: ['', Validators.required],
      tickets: this.fb.array([
        this.createTicketType('Premium Seat', 120),
        this.createTicketType('Standard Seat', 80),
        this.createTicketType('Economy Seat', 50),
        this.createTicketType('Standing Area', 30)
      ])
    });
  }

  ngOnInit(): void {
  }

  createTicketType(name: string, price: number): FormGroup {
    return this.fb.group({
      name: [name],
      price: [price]
    });
  }

  get ticketsArray(): FormArray {
    return this.performanceForm.get('tickets') as FormArray;
  }

  addTicketType(): void {
    this.ticketsArray.push(this.createTicketType('', 0));
  }

  removeTicketType(index: number): void {
    this.ticketsArray.removeAt(index);
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length) {
      this.selectedFile = input.files[0];
      this.fileName = this.selectedFile.name;
    }
  }

  openPerformanceModal(index?: number): void {
    if (index !== undefined) {
      // Edit existing performance
      this.currentPerformanceIndex = index;
      const performance = this.performances[index];
      
      // Clear previous ticket types
      while (this.ticketsArray.length) {
        this.ticketsArray.removeAt(0);
      }
      
      // Set form values
      this.performanceForm.patchValue({
        date: performance.date,
        time: performance.time,
        hallPlan: performance.hallPlan
      });
      
      // Add ticket types
      performance.tickets.forEach(ticket => {
        this.ticketsArray.push(this.createTicketType(ticket.name, ticket.price));
      });
    } else {
      // New performance
      this.currentPerformanceIndex = null;
      this.performanceForm.reset();
      
      // Reset ticket types to default values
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
        date: formValue.date,
        time: formValue.time,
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
    if (this.eventForm.valid) {
      // Here you would typically send the form data and performances to your backend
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

  // Get the highest ticket price for display in the summary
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
    // You would typically use the Router service here
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-US', {
      weekday: 'short',
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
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
