import { Component } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { searchEventDto } from "src/app/dtos/searchEventDto";
import { Router } from "@angular/router";
import { EventService } from "src/app/services/event.service";

@Component({
  selector: "app-searchbar-events",
  imports: [CommonModule, FormsModule],
  templateUrl: "./searchbar-events.component.html",
  styleUrl: "./searchbar-events.component.css",
})
export class SearchbarEventsComponent {
  // The search input data object, initialized with default values
  searchEventDto: searchEventDto = {
    title: "",
    duration: null,
    type: "Concert",
    content: "",
  };

  // Tracks whether the "type" input field is currently focused
  inputFocused: boolean = false;

  // All possible type suggestions (e.g. for auto-completion)
  suggestions: string[] = ["Theater", "Opera", "Concert", "Festival"];

  // Filtered list of suggestions based on user input
  filteredSuggestions: string[] = [];

  constructor(private router: Router, private service: EventService) {
    // Initialize the filtered suggestions with all available suggestions
    this.filteredSuggestions = [...this.suggestions];
  }

  /**
   * Performs the event search and navigates to the search results.
   * The search parameters are appended to the URL.
   *
   * @returns Observable of events retrieved from the EventService.
   */
  searchEvents() {
    /*this.router.navigate([], {
      queryParams: {
        searchEvents: true,
        searchFilter: "events",
        title: this.searchEventDto.title,
        duration: this.searchEventDto.duration,
        type: this.searchEventDto.type,
        content: this.searchEventDto.content,
      },
      queryParamsHandling: "merge", // Retain other query parameters if needed
    });*/

    return this.service.getEventsByEvent(this.searchEventDto);
  }

  /**
   * Called when the title input field gains focus.
   * Clears the title field to encourage the user to enter a new value.
   */
  onFocusInputTitle() {
    this.searchEventDto.title = "";
  }

  /**
   * Called when the duration input field gains focus.
   * Sets the duration to null, allowing the user to input a new value.
   */
  onFocusInputDuration() {
    this.searchEventDto.duration = null;
  }

  /**
   * Called when the content input field gains focus.
   * Clears the content field for user input.
   */
  onFocusInputContent() {
    this.searchEventDto.content = "";
  }

  /**
   * Called when the "type" input field gains focus.
   * Clears the "type" field, shows suggestions, and sets the focus state to true.
   */
  onFocus() {
    this.searchEventDto.type = "";
    this.inputFocused = true;
    this.filterSuggestions();
  }

  /**
   * Called when the input field loses focus.
   * Delays setting the focus state to false, allowing the user time to select an item before hiding the suggestions.
   */
  onBlur() {
    setTimeout(() => (this.inputFocused = false), 150);
  }

  /**
   * Filters the suggestions list based on the current user input.
   * If the input is empty, all suggestions are shown.
   */
  filterSuggestions() {
    const query = this.searchEventDto.type.toLowerCase();
    this.filteredSuggestions = query
      ? this.suggestions.filter((s) => s.toLowerCase().includes(query))
      : [...this.suggestions];
  }

  /**
   * Selects a suggestion from the list and sets the "type" field to the selected suggestion.
   * Then hides the suggestions list.
   *
   * @param suggestion The selected suggestion.
   */
  selectSuggestion(suggestion: string) {
    this.searchEventDto.type = suggestion;
    this.inputFocused = false;
    this.filteredSuggestions = [];
  }

  /**
   * Checks if the value in the "type" input field is a valid suggestion.
   *
   * @returns `true` if the "type" value is valid, otherwise `false`.
   */
  isTypeValid(): boolean {
    return this.suggestions.includes(this.searchEventDto.type);
  }

  /**
   * Checks if the duration (in minutes) contains a valid value.
   * Only numbers and `null` are considered valid.
   *
   * @returns `true` if the duration is valid, otherwise `false`.
   */
  isDurationValid(): boolean {
    const duration = this.searchEventDto.duration;

    return (
      duration === null ||
      (typeof duration === "number" && Number.isFinite(duration))
    );
  }

  reset() {
    this.searchEventDto = {
      title: "",
      duration: null,
      type: "Concert",
      content: "",
    };
  }

  setEventData(searchEventDto: searchEventDto) {
    this.searchEventDto = searchEventDto;
  }
}
