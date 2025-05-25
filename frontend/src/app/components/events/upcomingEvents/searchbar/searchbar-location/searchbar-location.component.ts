import { Component, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Router } from "@angular/router";

import { SearchVenueDto } from "src/app/dtos/searchVenueDto";
import { EventService } from "src/app/services/event.service";
import { VenueService } from "../../../../../services/venue.service";
import { PerformanceService } from "../../../../../services/performance.service";

@Component({
  selector: "app-searchbar-location",
  standalone: true, // if you're using standalone components
  imports: [CommonModule, FormsModule],
  templateUrl: "./searchbar-location.component.html",
  styleUrl: "./searchbar-location.component.css",
})
export class SearchbarLocationComponent implements OnInit {
  // Holds the values entered by the user for venue search
  searchVenueDto: SearchVenueDto = {
    name: "",
    street: "",
    city: "",
    country: "",
    zipCode: "",
  };

  // List of all available countries from the API
  countrySuggestions: string[] = null;

  // Filtered suggestions based on the user's input
  filteredCountrySuggestions: string[] = [];

  // Indicates if the country input field is currently focused
  countryInputFocused = false;

  constructor(
    private router: Router,
    private eventService: EventService,
    private venueService: VenueService,
    private performanceService: PerformanceService
  ) {}

  /**
   * On component initialization, fetch available countries for suggestions
   */
  ngOnInit(): void {
    this.eventService.getAllCountries().subscribe({
      next: (data: string[]) => {
        this.countrySuggestions = data;
      },
      error: (err) => {
        console.error("Error loading countries:", err);
      },
    });
  }

  /**
   * Clears the field's current value when it receives focus
   * @param field The name of the SearchVenueDto field to clear
   */
  onFocus(field: keyof SearchVenueDto): void {
    (this.searchVenueDto[field] as string) = "";
  }

  /**
   * Triggers venue search using form values and navigates with query parameters
   */
  search() {
    this.router.navigate([], {
      queryParams: {
        searchEvents: false,
        searchFilter: "venue",
        name: this.searchVenueDto.name,
        street: this.searchVenueDto.street,
        city: this.searchVenueDto.city,
        country: this.searchVenueDto.country,
        zipCode: this.searchVenueDto.zipCode,
      },
      queryParamsHandling: "merge", // Keeps other existing query parameters
    });

    return this.venueService.getVenuesBySearch(this.searchVenueDto);
  }

  /**
   * Searches for events based on a specific venue ID
   * @param id The ID of the venue
   */
  searchByLocation(id: number) {
    this.router.navigate([], {
      queryParams: {
        searchEvents: true,
        searchFilter: "venue",
        name: this.searchVenueDto.name,
        street: this.searchVenueDto.street,
        city: this.searchVenueDto.city,
        country: this.searchVenueDto.country,
        zipCode: this.searchVenueDto.zipCode,
      },
      queryParamsHandling: "merge",
    });

    // TODO: Improve error handling here
    return this.performanceService.getPerformancesByVenue(id);
  }

  /**
   * Called when the country input receives focus
   */
  onCountryFocus() {
    this.countryInputFocused = true;
    this.filterCountrySuggestions();
  }

  /**
   * Called when the country input loses focus —
   * waits shortly to allow suggestion selection
   */
  onCountryBlur() {
    setTimeout(() => {
      this.countryInputFocused = false;
    }, 200);
  }

  /**
   * Filters the full list of country suggestions based on user input
   */
  filterCountrySuggestions() {
    const input = this.searchVenueDto.country?.toLowerCase() || "";
    this.filteredCountrySuggestions = this.countrySuggestions.filter(
      (country) => country.toLowerCase().includes(input)
    );
  }

  /**
   * Sets the selected suggestion into the input field and closes suggestions
   * @param suggestion The selected country name
   */
  selectCountrySuggestion(suggestion: string) {
    this.searchVenueDto.country = suggestion;
    this.filteredCountrySuggestions = [];
    this.countryInputFocused = false;
  }

  /**
   * Validates whether the entered country is in the list of suggestions
   * (Austria is always considered valid by default)
   */
  isCountryValid(): boolean {
    if (this.searchVenueDto.country === "Austria") {
      return true;
    }
    return this.searchVenueDto.country
      ? Array.isArray(this.countrySuggestions) &&
          this.countrySuggestions.includes(this.searchVenueDto.country)
      : true;
  }

  reset() {
    this.searchVenueDto = {
      name: "",
      street: "",
      city: "",
      country: "",
      zipCode: "",
    };
  }
}
