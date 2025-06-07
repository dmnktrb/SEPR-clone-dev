import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { SearchArtistDto } from 'src/app/dtos/artist';
import { AuthService } from 'src/app/services/auth.service';
import { SearchArtistInputComponent } from 'src/app/components/events/create-event-page/search-artist-input/search-artist-input.component';
import { debounceTime, distinctUntilChanged } from 'rxjs';
import { VenueService } from 'src/app/services/venue.service';
import { SearchVenueDto } from 'src/app/dtos/venueDto';
import { PerformanceCreateDto } from 'src/app/dtos/performanceDto';
import { VenueDto } from 'src/app/dtos/venueDto';
import { EventService } from 'src/app/services/event.service';
import { FloorplanService } from 'src/app/services/floorplan.service';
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

  /**
   * Form of the event, used for validation.
   */
  eventForm: FormGroup;

  /**
   * Flag used to indicate if a modal regarding performances is being shown.
   */
  showPerformanceModal = false;

  /**
   * Index of the currently selected performance.
   */
  currentPerformanceIndex: number | null = null;

  /**
   * Form of a performance, used for validation.
   */
  performanceForm: FormGroup;

  /**
   * Categories an event can be.
   */
  categories = ['Theater', 'Concert', 'Festival', 'Opera'];

  /**
   * Hall plans of different venues. Used for displaying the seating arrangements.
   */
  hallPlans: string[] = [];

  /**
   * File used for image upload.
   */
  selectedFile: File | null = null;

  /**
   * Name of the image file.
   */
  fileName = 'No file chosen';

  /**
   * List of performances associated with the event.
   */
  performances: PerformanceCreateDto[] = [];

  /**
   * Id used for adding new performances to the event.
   */
  nextPerformanceId = 1;

  /**
   * Flag used to indicate if a search for an artist is ongoing.
   */
  showArtistSearch = false;

  /**
   * List of artists associated with the event.
   */
  selectedPerformanceArtists: SearchArtistDto[] = [];

  /**
   * Dto used to query the backend for venues matching the input.
   */
  venueSearchResults: VenueDto[] = [];

  /**
   * Flag used to indicate if venues are currently being searched.
   */
  isLoadingVenues = false;

  /**
   * Venue selected for the event.
   */
  selectedVenue: VenueDto | null = null;

  /**
   * Flag used to indicate if the next venue search will be ignored as a venue is already selected.
   */
  ignoreNextVenueSearch = false;

  /**
   * Constructor for the create-event-page component.
   * Creates the form components for the events and performances.
   * @param fb FormBuilder used to build the event and performance form for validation.
   * @param authService AuthService used to authenticate the user.
   * @param venueService VenueService used for venue related queries.
   * @param eventService EventService used for operations related to events.
   * @param router Router used for navigation.
   * @param notification ToastrService used to display success, info and error messages.
   * @param errorFormatter errorFormatterService used to correctly format errors for displaying them.
   * @param floorplanService FloorplanService used for FloorPlan related operations.
   */
  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private venueService: VenueService,
    private eventService: EventService,
    private router: Router,
    private notification: ToastrService,
    private errorFormatter: errorFormatterService,
    private floorplanService: FloorplanService
  ) {
    this.eventForm = this.fb.group({
      title: ['', Validators.required],
      details: ['', Validators.required],
      category: ['Theater']
    });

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

  /**
   * ngOnInit Method runs when the component is initialized.
   *
   * Retrieves the list of floorplans from the backend.
   *
   * Subscribes to changes in the 'venue' form field:
   * Debounces input to wait for 300ms of inactivity before reacting.
   * Ignores duplicate consecutive inputs.
   * Triggers a venue search if the input has at least 2 characters.
   * Clears search results if input is too short.
   * Skips search once if `ignoreNextVenueSearch` is true.
   */
  ngOnInit(): void {
    this.floorplanService.getAllFloorplans().subscribe({
      next: (floorplans) => {
        this.hallPlans = floorplans.map(fp => fp.name);
      },
      error: (error) => {
        this.notification.error('Failed to load hall plans', 'Error');
        this.hallPlans = ['Stage0', 'Stage1', 'Stage2'];
      }
    });

    this.performanceForm.get('venue')?.valueChanges
    .pipe(
      debounceTime(300),
      distinctUntilChanged()
    )
    .subscribe(value => {
      if (this.ignoreNextVenueSearch) {
        this.ignoreNextVenueSearch = false;
        return;
      }
      if (value && value.length >= 2) {
        this.searchVenues(value);
      } else {
        this.venueSearchResults = [];
      }
    });
  }

  /**
   * Searches for venues based on an input string.
   * The input is matched to the venues name.
   * Sets isLoadingVenues to true and after completing the search to false.
   * Uses the venueService to query venues from the backend, maps the result to venueSearchResults.
   *
   * @param query the input used for the search.
   */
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
        this.notification.error(error)
        this.isLoadingVenues = false;
        this.venueSearchResults = [];
      }
    });
  }

  /**
   * Selects one venue of venueSearchResults filled by method searchVenues.
   * Sets the flag ignoreNextVenueSearch to true to make sure changes to the search don't alter the result anymore.
   * Adds the venue to the performanceForm and clears the search results.
   *
   * @param venue the VenuesDto of the venue being selected.
   */
  selectVenue(venue: VenueDto): void {
    this.selectedVenue = venue;

    this.ignoreNextVenueSearch = true;
    this.performanceForm.patchValue({
      venue: venue.name
    });

    this.venueSearchResults = [];
  }

  /**
   * Used to create TicketTypes for a performance.
   *
   * @param name the name of the new TicketType.
   * @param price the price of the new TicketType.
   */
  createTicketType(name: string, price: number): FormGroup {
    return this.fb.group({
      name: [name, Validators.required],
      price: [price, [Validators.required, Validators.min(0)]]
    });
  }

  /**
   * Returns all TicketTypes of the performanceForm.
   */
  get ticketsArray(): FormArray {
    return this.performanceForm.get('tickets') as FormArray;
  }

  /**
   * Used to add a new TicketType to the ticketsArray.
   */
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

  /**
   * Used to remove a TicketType from the ticketsArray.
   *
   * @param index the index of the TicketType being removed.
   */
  removeTicketType(index: number): void {
    if (this.ticketsArray.length > 1) {
      this.ticketsArray.removeAt(index);
    }
  }

  /**
   * Method used to add an image to the Event.
   * Saves both the file and the name of the file to storage.
   *
   * @param event the input event where the user selects the new image.
   */
  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length) {
      this.selectedFile = input.files[0];
      this.fileName = this.selectedFile.name;
    }
  }

  /**
   * Opens the performanceModal to add a new Performance to the event.
   * Sets template for performance creation to start value and adds hardcoded TicketTypes to the ticketArray as default.
   *
   * @param index the index of the perforamnce being added to the array. The index is the position of the performance in the array of linked performances of this event.
   */
  openPerformanceModal(index?: number): void {
    this.performanceForm.setErrors(null);
    this.showArtistSearch = false;

    if (index !== undefined) {
      this.currentPerformanceIndex = index;
      const performance = this.performances[index];

      while (this.ticketsArray.length) {
        this.ticketsArray.removeAt(0);
      }

      this.performanceForm.patchValue({
        startDateTime: this.formatDateTimeForInput(performance.startDateTime),
        endDateTime: this.formatDateTimeForInput(performance.endDateTime),
        hallPlan: performance.hallPlan
      });

      performance.tickets.forEach(ticket => {
        this.ticketsArray.push(this.createTicketType(ticket.name, ticket.price));
      });

      this.selectedVenue = performance.venue;

      this.selectedPerformanceArtists = performance.artists ? [...performance.artists] : [];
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

      this.selectedVenue = null;
      this.selectedPerformanceArtists = [];
    }

    this.showPerformanceModal = true;
  }

  /**
   * Returns the provided date-time string, or an empty string if the input is null, undefined, or empty.
   *
   * @param dateTimeString - The date-time string to format for use as an input value.
   * @returns A non-null string suitable for an input element; returns an empty string if the input is falsy.
   */
  formatDateTimeForInput(dateTimeString: string): string {
    return dateTimeString || '';
  }

  /**
   * Sets the flag showPerformanceModal to false.
   * This closes the performanceModal.
   */
  closePerformanceModal(): void {
    this.showPerformanceModal = false;
  }

  /**
   * Saves a new performance for this event
   * Checks if the form of the performance is valid, adds the inpout given and resets the form so a new performance can be added.
   */
  savePerformance(): void {
    if (this.performanceForm.valid && this.selectedVenue) {
      if (this.selectedPerformanceArtists.length === 0) {
        alert('Please add at least one artist to the performance');
        return;
      }

      const formValue = this.performanceForm.value;

      const performance: PerformanceCreateDto = {
        id: this.currentPerformanceIndex !== null ?
          this.performances[this.currentPerformanceIndex].id :
          this.nextPerformanceId++,
        startDateTime: formValue.startDateTime,
        endDateTime: formValue.endDateTime,
        hallPlan: formValue.hallPlan,
        venue: this.selectedVenue,
        tickets: formValue.tickets,
        artists: [...this.selectedPerformanceArtists]
      };

      if (this.currentPerformanceIndex !== null) {
        this.performances[this.currentPerformanceIndex] = performance;
      } else {
        this.performances.push(performance);
      }

      this.selectedVenue = null;
      this.closePerformanceModal();
    } else {
      this.markFormGroupTouched(this.performanceForm);
    }
  }

  /**
   * Removes a performance from the event.
   *
   * @param index the index of the performance to remove. The index is given via the performances Array of the event.
   */
  removePerformance(index: number): void {
    this.performances.splice(index, 1);
  }

  /**
   * Method to save a completed event.
   * Checks if the form is valid and all performances are valid.
   * Sets the values of the event to the input values.
   * Uses the eventService to send and save the event to the backend.
   */
  publishEvent(): void {
    if (this.eventForm.valid && this.performances.length > 0) {
      const hasPerformancesWithoutArtists = this.performances.some(p => !p.artists || p.artists.length === 0);
      const hasPerformancesWithoutVenue = this.performances.some(p => !p.venue);

      if (hasPerformancesWithoutArtists) {
        this.notification.error('All performances must have atlease one artist', "Error");
        return;
      }
      if (hasPerformancesWithoutVenue) {
        this.notification.error('All performances must have a Venue', "Error");
        return;
      }

      const eventData = {
        title: this.eventForm.value.title,
        details: this.eventForm.value.details,
        category: this.eventForm.value.category,
        performances: this.performances.map(performance => {
          return {
            ...performance,
            venueId: performance.venue.id,
            artistIds: performance.artists.map(artist => artist.id),
          };
        }),
      };

      this.eventService.createEvent(eventData, this.selectedFile || undefined)
        .subscribe({
          next: (response) => {
            this.notification.success('Event created successfully', "Success");
            this.backToEvents();
          },
          error: (error) => {
            this.notification.error(this.errorFormatter.format(error), "Error");
          }
        });
    } else {
      this.markFormGroupTouched(this.eventForm);
      if (this.performances.length === 0) {
        alert('Please add at least one performance');
      }
    }
  }

  /**
   * Returns the price of the highest priced ticket of the performance.
   *
   * @param performance the performance we want the ticket price from.
   * @return the price of the highest priced ticket of the performance.
   */
  getHighestPrice(performance: PerformanceCreateDto): number {
    return Math.max(...performance.tickets.map(ticket => ticket.price));
  }

  /**
   * Helper method used to mark all element of a FormGroup as touched.
   *
   * @param formGroup the FormGroup where we want to mark all elemts as touched.
   */
  markFormGroupTouched(formGroup: FormGroup): void {
    Object.values(formGroup.controls).forEach(control => {
      control.markAsTouched();

      if (control instanceof FormGroup) {
        this.markFormGroupTouched(control);
      }
    });
  }

  /**
   * Used to return to the event page.
   */
  backToEvents(): void {
    this.router.navigate(['/events']);
  }

  /**
   * Method used to format a time string from ISO format into a more readable format: DD.MM.YYYY, HH:mm.
   *
   * @param dateTimeString - The ISO date-time string to format (e.g., "2025-05-31T14:30").
   * @returns A formatted date-time string in "DD.MM.YYYY, HH:mm" format, or an empty string if input is falsy.
   */
  formatDateTime(dateTimeString: string): string {
    if (!dateTimeString) return '';

    const [datePart, timePart] = dateTimeString.split('T');
    const [year, month, day] = datePart.split('-');
    const [hours, minutes] = timePart.split(':');

    return `${day}.${month}.${year}, ${hours}:${minutes}`;
  }

  /**
   * Validator to ensure that the start date/time is strictly before the end date/time within a reactive form group.
   * Assumes both dates are in ISO string format "YYYY-MM-DDTHH:mm".
   *
   * @returns A ValidatorFn for a FormGroup that compares 'startDateTime' and 'endDateTime'.
   */
  private dateTimeValidator(): ValidatorFn {
    return (group: FormGroup): ValidationErrors | null => {
      const start = group.get('startDateTime')?.value;
      const end = group.get('endDateTime')?.value;

      if (start && end) {
        if (start >= end) {
          return { dateTimeRangeInvalid: true };
        }
      }
      return null;
    };
  }

  /**
   * Validator to ensure there are no duplicate ticket category names within a FormArray of ticket category groups.
   *
   * @returns A ValidatorFn for a FormArray that checks for duplicate 'name' values.
   */
  private ticketCategoryValidator(): ValidatorFn {
    return (control: FormArray): ValidationErrors | null => {
      const ticketTypes = control.controls.map(group => group.get('name')?.value);
      const seen = new Set<string>();

      for (const type of ticketTypes) {
        if (seen.has(type)) {
          return { duplicateTicketCategory: true };
        }
        seen.add(type);
      }
      return null;
    };
  }

  /**
   * Determines whether a given ticket type option should be disabled in a select/dropdown based on whether another control in the FormArray already has that same value.
   *
   * @param option The ticket type option to check (e.g., "VIP", "General Admission").
   * @param currentIndex The index of the current FormArray control for which we are checking.
   * @returns true if any other control in the FormArray already has the same name value as option, otherwise false.
   */
  isTicketTypeDisabled(option: string, currentIndex: number): boolean {
    const ticketsArray = this.performanceForm.get('tickets') as FormArray;
    return ticketsArray.controls.some((control, index) =>
      index !== currentIndex && control.get('name')?.value === option
    );
  }

  /**
   * Clears the currently selected image file from the component state and resets the file-input element in the DOM (if it exists).
   * Also resets `fileName` to a default placeholder.
   */
  removeImage(): void {
    this.selectedFile = null;
    this.fileName = 'No file chosen';
    const fileInput = document.getElementById('file-upload') as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }

  /**
   * Getter to check if the currently authenticated user has admin privileges.
   *
   * @returns true if the current user is an admin, otherwise false.
   */
  get isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  /**
   * Toggles the boolean flag that controls whether the performance-artist search UI is visible or hidden.
   */
  togglePerformanceArtistSearch(): void {
    this.showArtistSearch = !this.showArtistSearch;
  }

  /**
   * Handler invoked when the user selects an artist from the performance-artist search.
   * Adds the given artist to selectedPerformanceArtists if not already present.
   * Closes the search UI afterward.
   *
   * @param artist The SearchArtistDto representing the selected artist.
   */
  onPerformanceArtistSelected(artist: SearchArtistDto): void {
    const exists = this.selectedPerformanceArtists.some(a =>
      (a.id && a.id === artist.id) ||
      (a.artistname === artist.artistname && a.firstname === artist.firstname && a.lastname === artist.lastname)
    );

    if (!exists) {
      this.selectedPerformanceArtists.push(artist);
    }

    this.showArtistSearch = false;
  }

  /**
   * Removes a performance artist from the selectedPerformanceArtists array at the specified index.
   *
   * @param index The zero-based index of the artist to remove.
   */
  removePerformanceArtist(index: number): void {
    this.selectedPerformanceArtists.splice(index, 1);
  }

  /**
   * Computes a display name string for a given artist object.
   * If artistname is present, returns that;
   * otherwise, concatenates firstname and lastname.
   *
   * @param artist The SearchArtistDto containing artist details.
   * @returns A string to display for the artist (stage name or full name).
   */
  getArtistDisplayName(artist: SearchArtistDto): string {
    if (artist.artistname) {
      return artist.artistname;
    }
    return `${artist.firstname} ${artist.lastname}`.trim();
  }

  /**
   * Retrieves a user-friendly display of the venue for a given performance.
   * If the venue.name exists, returns that; otherwise, returns No venue.
   *
   * @param performance The PerformanceCreateDto containing venue information.
   * @returns The venue name or No venue if unavailable.
   */
  getVenueDisplay(performance: PerformanceCreateDto): string {
    return performance.venue.name || 'No venue';
  }

  /**
   * Returns the number of artists associated with a given performance.
   * If the artists array exists, returns its length; otherwise returns 0.
   *
   * @param performance - The PerformanceCreateDto to inspect.
   * @returns The count of artists, or 0 if none are set.
   */
  getArtistCount(performance: PerformanceCreateDto): number {
    return performance.artists ? performance.artists.length : 0;
  }

}
