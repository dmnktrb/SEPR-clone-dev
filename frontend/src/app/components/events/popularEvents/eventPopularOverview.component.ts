import { Component, type OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { MatDatepickerModule } from "@angular/material/datepicker";
import { MatInputModule } from "@angular/material/input";
import { MatNativeDateModule } from "@angular/material/core";
import { MatFormFieldModule } from "@angular/material/form-field";
import { ChartComponente } from "./chart/chart.component";
import { ImageComponent } from "./image/image.component";
import { last } from "lodash";
import { Location } from "@angular/common";
import { EventService } from "src/app/services/event.service";
import { NgForm } from "@angular/forms";
import { EventUpcomingOverviewComponent } from "../upcomingEvents/event-upcoming-overview.component";
import { ChangeDetectorRef } from "@angular/core";
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner";
import {Router, RouterModule} from "@angular/router";
import {AuthService} from "../../../services/auth.service";

@Component({
  selector: "app-event-popular-overview",
  standalone: true,
  imports: [
    CommonModule,
    MatDatepickerModule,
    MatInputModule,
    MatNativeDateModule,
    MatFormFieldModule,
    ChartComponente,
    ImageComponent,
    MatProgressSpinnerModule,
    RouterModule
  ],
  templateUrl: "./eventPopularOverview.component.html",
  styleUrls: ["./eventPopularOverview.component.css"],
})
export class EventPopularOverviewComponent implements OnInit {
  // Constructor injects services: Location for navigation,
  // EventService for API calls, and ChangeDetectorRef for manual change detection
  constructor(
    private location: Location,
    private service: EventService,
    private cdr: ChangeDetectorRef,
    private router: Router,
    private authService: AuthService
  ) {}

  // Category filter buttons (e.g., All, Concert, Theater, etc.)
  buttonsFilterCategoryPerformance = [
    { name: "All", clicked: true },
    { name: "Concert", clicked: false },
    { name: "Theater", clicked: false },
    { name: "Opera", clicked: false },
    { name: "Festival", clicked: false },
  ];

  // Presentation style filter buttons (Chart or Image view)
  buttonsFilterPresentation = [
    { name: "Chart", clicked: true },
    { name: "Image", clicked: false },
  ];

  // Flag to show/hide loading spinner
  isLoading: boolean = false;

  // Currently selected month (e.g., "January")
  choosenMonth: any = "";

  // Index of selected category and presentation type
  selectedIndexFilterCategoryPerformance = 0;
  selectedIndexFilterPresentation = 0;

  // Data for the chart/image (from API)
  currentData: any = null;

  // Stores the last known valid month
  lastMonth: any = "";

  // Input validation state
  validInput: boolean = true;

  // Valid month names
  validMonths = [
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December",
  ];

  goToHomepage() {
    this.router.navigate(["/"]);
  }

  // Lifecycle method runs once after component is initialized
  ngOnInit() {
    this.setMonth(); // Set the current month
    this.choosenMonth = this.lastMonth; // Save it as chosen month
    this.fetchData(this.lastMonth); // Fetch initial data
  }

  setLoadingFalse() {
    this.isLoading = false; // Method to set loading state to false
  }

  // Sets the current month based on the system date
  setMonth() {
    this.lastMonth = this.validMonths[new Date().getMonth()];
  }

  // Triggered when the user selects a new month from input
  onMonthChange(event: any) {
    let selectedMonth = event.target.value;
    if (this.validateInput(selectedMonth)) {
      this.choosenMonth = selectedMonth;
      this.fetchData(selectedMonth); // Refetch data for new month
    }
  }

  /**
   * Checks if the current user is an admin.
   *
   * @return true if user has admin role
   */
  isAdmin(): boolean {
    console.log(this.authService.getUserRole());
    return this.authService.getUserRole() === "ADMIN" && this.authService.isLoggedIn();;
  }


  // Validates whether the selected month is one of the predefined valid months
  validateInput(selectedMonth: any): boolean {
    this.validInput = true;

    if (!selectedMonth) {
      selectedMonth = this.lastMonth;
    }

    if (!this.validMonths.includes(selectedMonth)) {
      this.validInput = false;
    }

    return this.validInput;
  }

  // Converts a month name string (e.g. "March") to its corresponding number (e.g. 3)
  getMonthInNumbers(selectedMonth: string): number {
    let month = 0;

    switch (selectedMonth) {
      case "January":
        month = 1;
        break;
      case "February":
        month = 2;
        break;
      case "March":
        month = 3;
        break;
      case "April":
        month = 4;
        break;
      case "May":
        month = 5;
        break;
      case "June":
        month = 6;
        break;
      case "July":
        month = 7;
        break;
      case "August":
        month = 8;
        break;
      case "September":
        month = 9;
        break;
      case "October":
        month = 10;
        break;
      case "November":
        month = 11;
        break;
      case "December":
        month = 12;
        break;
      case "All":
        month = 0;
        break;
    }

    return month;
  }

  // Fetches event data for the selected month and category
  fetchData(selectedMonth: any) {
    this.isLoading = true;

    this.service
      .getTop10EventsByMonth(
        selectedMonth,
        this.buttonsFilterCategoryPerformance[
          this.selectedIndexFilterCategoryPerformance
        ].name
      )
      .subscribe(
        (data) => {
          this.currentData = data;
          this.isLoading = false;

          // Detect and apply changes manually (necessary if async updates)
          this.cdr.detectChanges();
        },
        (error) => {
          console.error("Error fetching data:", error);
        }
      );
  }

  // Switches visualization type (e.g. from chart to image view)
  switchVisualization(number: number) {
    this.selectedIndexFilterPresentation = number;
    this.buttonsFilterPresentation.forEach((button, i) => {
      button.clicked = i === number;
    });
  }

  // Switches event category (e.g. from Concert to Theater) and fetches data
  toggleButton(index: number) {
    this.selectedIndexFilterCategoryPerformance = index;
    this.buttonsFilterCategoryPerformance.forEach((button, i) => {
      button.clicked = i === index;
    });
    this.fetchData(this.choosenMonth);
  }

  // Navigates back to the previous page in browser history
  goBack(): void {
    this.location.back();
  }
}
