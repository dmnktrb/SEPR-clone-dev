import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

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
  categories = ['Theater', 'Music', 'Sports', 'Conference', 'Exhibition'];
  templates = ['Theater template', 'Concert hall template', 'Stadium template'];
  selectedFile: File | null = null;
  fileName = 'No file chosen';

  constructor(private fb: FormBuilder) {
    this.eventForm = this.fb.group({
      title: ['', Validators.required],
      details: ['', Validators.required],
      venue: this.fb.group({
        location: [''],
        street: [''],
        city: [''],
        country: [''],
        plz: ['']
      }),
      tickets: this.fb.array([
        this.createTicketType('Premium Seat', 120),
        this.createTicketType('Standard Seat', 80),
        this.createTicketType('Economy Seat', 50),
        this.createTicketType('Standing Area', 30)
      ]),
      date: ['', Validators.required],
      category: ['Theater'],
      author: ['admin'],
      hallPlanTemplate: ['']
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
    return this.eventForm.get('tickets') as FormArray;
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

  publishEvent(): void {
    if (this.eventForm.valid) {
      // Here you would typically send the form data to your backend
      console.log('Event data:', this.eventForm.value);
      console.log('Image file:', this.selectedFile);
      // Additional logic for form submission
    } else {
      // Mark all form controls as touched to trigger validation errors
      this.markFormGroupTouched(this.eventForm);
    }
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

}
