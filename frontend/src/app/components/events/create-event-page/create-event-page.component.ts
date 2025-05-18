import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { SearchArtistDto } from 'src/app/dtos/searchArtistDto';
import { AuthService } from 'src/app/services/auth.service';
import { SearchArtistInputComponent } from 'src/app/components/events/create-event-page/search-artist-input/search-artist-input.component';
import { debounceTime, distinctUntilChanged } from 'rxjs';
import { VenueService } from 'src/app/services/venue.service';
import { SearchVenueDto } from 'src/app/dtos/searchVenueDto';
import { PerformanceCreateDto } from 'src/app/dtos/performanceCreateDto';
import { VenueMinimalDto } from 'src/app/dtos/venueMinimalDto';
import { EventService } from 'src/app/services/event.service';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { errorFormatterService } from 'src/app/services/errorFormatterService';

@Component({
  selector: 'app-create-event-page',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    SearchArtistInputComponent
  ],
  templateUrl: './create-event-page.component.html',
  styleUrl: './create-event-page.component.scss',
})
export class CreateEventPageComponent implements OnInit {
  eventForm: FormGroup;
  showPerformanceModal = false;
  currentPerformanceIndex: number | null = null;
  performanceForm: FormGroup;
  categories = ['Theater', 'Concert', 'Festival', 'Opera'];
  hallPlans = ['Theater template', 'Concert hall template', 'Stadium template'];
  selectedFile: File | null = null;
  fileName = 'No file chosen';
  performances: PerformanceCreateDto[] = [];
  nextPerformanceId = 1;

  selectedArtists: SearchArtistDto[] = [];
  showArtistSearch = false;

  venueSearchResults: VenueMinimalDto[] = [];
  isLoadingVenues = false;
  selectedVenue: VenueMinimalDto | null = null;
  ignoreNextVenueSearch = false;


  constructor(private fb: FormBuilder, private authService: AuthService, private venueService: VenueService, private eventService: EventService,  private router: Router, private notifcation: ToastrService, private errorFormatter: errorFormatterService) {
    this.eventForm = this.fb.group({
      title: ['', Validators.required],
      details: ['', Validators.required],
      category: ['Theater'],
      performances: this.fb.array([])
    });

    // Create the performance form with the dateTimeValidator
    this.performanceForm = this.fb.group({
      startDateTime: ['', Validators.required],
      endDateTime: ['', Validators.required],
      venue: ['', Validators.required],
      hallPlan: ['', Validators.required],
      tickets: this.fb.array([
        this.createTicketType('VIP Seat', 120),
        this.createTicketType('Standard Seat', 80),
        this.createTicketType('Economy Seat', 50),
        this.createTicketType('Standing Area', 30)
      ],  { validators: this.ticketCategoryValidator() })
    }, { validators: this.dateTimeValidator() });
  }

  ngOnInit(): void {
    this.performanceForm.get('venue')?.valueChanges
    .pipe(
      debounceTime(300),
      distinctUntilChanged()
    )
    .subscribe(value => {
      // If we should ignore this event, reset the flag and return
      if (this.ignoreNextVenueSearch) {
        this.ignoreNextVenueSearch = false;
        return;
      }
      
      // Otherwise proceed with normal search
      if (value && value.length >= 2) {
        this.searchVenues(value);
      } else {
        this.venueSearchResults = [];
      }
    });
  }

  searchVenues(query: string): void {
    const searchDto: SearchVenueDto = {
      name: query,
      street: "",
      city: "",
      country: "",
      zipCode: ""
    }
    this.isLoadingVenues = true;
    this.venueService.getVenuesBySearch(searchDto).subscribe({
      next: (results) => {
        this.venueSearchResults = results.map(venue => ({
          id: venue.id,
          name: venue.name
        }));
        this.isLoadingVenues = false;
      },
      error: (error) => {
        console.error('Error fetching venues:', error);
        this.isLoadingVenues = false;
        this.venueSearchResults = [];
      }
    });
  }

  selectVenue(venue: VenueMinimalDto): void {
    this.selectedVenue = venue;
  
    // Set flag to ignore the next valueChanges event
    this.ignoreNextVenueSearch = true;
    
    // Update form value
    this.performanceForm.patchValue({
      venue: venue.name
    });
    
    // Clear search results
    this.venueSearchResults = [];
  }

  createTicketType(name: string, price: number): FormGroup {
    return this.fb.group({
      name: [name, Validators.required],
      price: [price, [Validators.required, Validators.min(0)]]
    });
  }

  get ticketsArray(): FormArray {
    return this.performanceForm.get('tickets') as FormArray;
  }

  addTicketType(): void {
    const existingTypes = this.ticketsArray.controls.map(control => control.get('name')?.value);
    const availableTypes = [
      'VIP Seat', 
      'Standard Seat', 
      'Economy Seat', 
      'Standing Area'
    ].filter(type => !existingTypes.includes(type));
    
    if (availableTypes.length > 0) {
      this.ticketsArray.push(this.createTicketType(availableTypes[0], 0));
    }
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
      
      this.ticketsArray.push(this.createTicketType('VIP Seat', 120));
      this.ticketsArray.push(this.createTicketType('Standard Seat', 80));
      this.ticketsArray.push(this.createTicketType('Economy Seat', 50));
      this.ticketsArray.push(this.createTicketType('Standing Area', 30));
    }
    
    this.showPerformanceModal = true;
  }

  formatDateTimeForInput(dateTimeString: string): string {
    return dateTimeString || '';
  }

  closePerformanceModal(): void {
    this.showPerformanceModal = false;
  }

  savePerformance(): void {
    if (this.performanceForm.valid) {
      const formValue = this.performanceForm.value;
      
      const performance: PerformanceCreateDto = {
        id: this.currentPerformanceIndex !== null ? 
          this.performances[this.currentPerformanceIndex].id : 
          this.nextPerformanceId++,
        startDateTime: formValue.startDateTime,
        endDateTime: formValue.endDateTime,
        hallPlan: formValue.hallPlan,
        venue: this.selectedVenue,
        tickets: formValue.tickets
      };
      
      
      if (this.currentPerformanceIndex !== null) {
        // Update existing performance
        this.performances[this.currentPerformanceIndex] = performance;
      } else {
        // Add new performance
        this.performances.push(performance);
      }

      this.selectedVenue = null; // Reset the selected venue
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
      if (this.selectedArtists.length === 0) {
        alert('Please add at least one artist');
        return;
      }
      
      const eventData = {
        title: this.eventForm.value.title,
        details: this.eventForm.value.details,
        category: this.eventForm.value.category,
        performances: this.performances.map(performance => {      
          // Add the venueId to the performance object
          return {
            ...performance,
            venueId: performance.venue.id,
          };
        }),
        artists: this.selectedArtists
      };
      
      
      this.eventService.createEvent(eventData, this.selectedFile || undefined)
        .subscribe({
          next: (response) => {
            console.log('Event created successfully:', response);
            this.notifcation.success('Event created successfully', "Success");
            this.backToEvents();

          },
          error: (error) => {
            console.error('Error creating event:', error);
            // Show error message to user
            this.notifcation.error(this.errorFormatter.format(error), "Error");
          }
        });
    } else {
      // Mark all form controls as touched to show validation errors
      this.markFormGroupTouched(this.eventForm);
      
      if (this.performances.length === 0) {
        alert('Please add at least one performance');
      }
    }
  }

  // Use this to display in summary in performance list
  getHighestPrice(performance: PerformanceCreateDto): number {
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
    this.router.navigate(['/events']);
  }

  formatDateTime(dateTimeString: string): string {
    if (!dateTimeString) return '';
    
    const [datePart, timePart] = dateTimeString.split('T');
    const [year, month, day] = datePart.split('-');
    const [hours, minutes] = timePart.split(':');
    
    return `${day}.${month}.${year}, ${hours}:${minutes}`;
  }

  private dateTimeValidator(): ValidatorFn {
    return (group: FormGroup): ValidationErrors | null => {
      const start = group.get('startDateTime')?.value;
      const end = group.get('endDateTime')?.value;
      
      if (start && end) {
        // Compare as simple strings (works if format is always YYYY-MM-DDTHH:mm)
        if (start >= end) {
          return { dateTimeRangeInvalid: true };
        }
      }
      return null;
    };
  }

  private ticketCategoryValidator(): ValidatorFn {
    return (control: FormArray): ValidationErrors | null => {
      const ticketTypes = control.controls.map(group => group.get('name')?.value);
      const seen = new Set();
      
      for (const type of ticketTypes) {
        if (seen.has(type)) {
          return { duplicateTicketCategory: true };
        }
        seen.add(type);
      }
      return null;
    };
  }

  isTicketTypeDisabled(option: string, currentIndex: number): boolean {
    const ticketsArray = this.performanceForm.get('tickets') as FormArray;
    return ticketsArray.controls.some((control, index) => 
      index !== currentIndex && control.get('name')?.value === option
    );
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

  toggleArtistSearch(): void {
    this.showArtistSearch = !this.showArtistSearch;
  }

  onArtistSelected(artist: SearchArtistDto): void {
    // Check if artist is already in the list
    const exists = this.selectedArtists.some(a => 
      (a.id && a.id === artist.id) || 
      (a.artistname === artist.artistname && a.firstname === artist.firstname && a.lastname === artist.lastname)
    );
    
    if (!exists) {
      this.selectedArtists.push(artist);
    }
    
    this.showArtistSearch = false;
  }

  removeArtist(index: number): void {
    this.selectedArtists.splice(index, 1);
  }

  getArtistDisplayName(artist: SearchArtistDto): string {
    if (artist.artistname) {
      return artist.artistname;
    }
    return `${artist.firstname} ${artist.lastname}`.trim();
  }
  getVenueDisplay(performance: PerformanceCreateDto): string {
    return performance.venue.name || 'No venue';
  }
}