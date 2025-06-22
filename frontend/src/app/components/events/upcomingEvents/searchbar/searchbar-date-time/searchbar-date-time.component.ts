import { CommonModule } from "@angular/common";
import { Component, OnInit } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { FloorplanService } from "src/app/services/floorplan.service";

import { searchDateDto } from "src/app/dtos/performanceDto";
import { PerformanceService } from "src/app/services/performance.service";

@Component({
  selector: "app-searchbar-date-time",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "./searchbar-date-time.component.html",
  styleUrls: ["./searchbar-date-time.component.css"],
})

export class SearchbarDateTimeComponent implements OnInit {

  /**
   * Search input.
   */
  searchDateDto: searchDateDto = {
    startDate: null,
    endDate: null,
    price: null,
    hall: "Stadthalle A",
    title: null,
  };

  /**
   * Array containing hall suggestions.
   */
  hallSuggestions: string[] = ["Stadthalle A", "", "", "", ""];

  /**
   * Array containing the filtered results of hall suggestions.
   * */
  filteredHallSuggestions: string[] = [];

  /**
   * Flag to indicate if the input is currently in focus.
   */
  inputFocused: boolean = false;

  /**
   * Constructor for the component.
   *
   * @param service PerformanceService for performance related queries.
   * @param floorplanService FloorplanService for FloorPlan related queries.
   */
  constructor(
    private service: PerformanceService,
    private floorplanService: FloorplanService
  ) {
    this.filteredHallSuggestions = [...this.hallSuggestions];
  }

  /**
   * Lifecycle hook, runs upon initialization.
   * Fetches needed data from backend.
   */
  ngOnInit(): void {
    this.floorplanService.getAllFloorplans().subscribe({
      next: (floorplans) => {
        this.hallSuggestions = floorplans.map((fp) => fp.name);
      },
      error: (error) => {
        console.log(error)
      },
    });
  }

  /**
   * Filters the hall suggestions based on the user's input
   */
  filterHallSuggestions() {
    const query = this.searchDateDto.hall?.toLowerCase() || "";

    this.filteredHallSuggestions = query
      ? this.hallSuggestions.filter((s) => s.toLowerCase().includes(query))
      : [...this.hallSuggestions];
  }

  /**
   * Selects a suggestion from the dropdown list and closes the suggestions
   * @param suggestion - The hall name string selected by the user
   */
  selectHallSuggestion(suggestion: string) {
    this.searchDateDto.hall = suggestion;
    this.inputFocused = false;
  }

  /**
   * Activates the hall input field and displays suggestions
   */
  onFocusInputHall() {
    this.searchDateDto.hall = "";
    this.inputFocused = true;
    this.filterHallSuggestions();

    setTimeout(() => {
      console.log("Focus set, inputFocused:", this.inputFocused);
      console.log("Available suggestions:", this.filteredHallSuggestions);
    }, 100);
  }

  /**
   * Deactivates the hall input and hides suggestions with a delay
   */
  onBlurInputHall() {
    setTimeout(() => {
      this.inputFocused = false;
    }, 200);
  }

  /**
   * Validates if the entered hall value exists in the available options
   */
  isHallValid(): boolean {
    return this.hallSuggestions.includes(this.searchDateDto.hall);
  }

  /**
   * Validates if the entered price value is valid
   * @returns boolean - True if the price is null or a valid finite number
   */
  isPriceValid(): boolean {
    const price = this.searchDateDto.price;

    return (
      price === null || (typeof price === "number" && Number.isFinite(price))
    );
  }

  /**
   * Clears the date field when it gains focus
   */
  onFocusInputDate() {
    this.searchDateDto.startDate = null;
  }

  /**
   * Clears the price field when it gains focus
   */
  onFocusInputPrice() {
    this.searchDateDto.price = null;
  }

  /**
   * Clears the title field when it gains focus
   */
  onFocusInputTitle() {
    this.searchDateDto.title = "";
  }

  /**
   * Initiates a search for performances based on the current search criteria
   * @returns The API service call result
   */
  searchPerformances() {
    return this.service.getPerformancesByDate(this.searchDateDto);
  }

  /**
   * Resets the search parameters for a new search
   */
  reset() {
    this.searchDateDto = {
      startDate: null,
      endDate: null,
      price: null,
      hall: "Stadthalle A",
      title: null,
    };
  }
}
