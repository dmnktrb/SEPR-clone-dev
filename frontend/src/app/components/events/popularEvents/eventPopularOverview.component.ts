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

  /**
   * Constructor of the component.
   * @param location Location used for navigation.
   * @param service EventService used for event related queries.
   * @param cdr ChangeDetectorRef to detect changes.
   * @param router Router used for navigation.
   * @param authService AuthService used for authentification.
   */
  constructor(
    private location: Location,
    private service: EventService,
    private cdr: ChangeDetectorRef,
    private router: Router,
    private authService: AuthService
  ) {}

  /**
   * Filter buttons to filter events by categories.
   */
  buttonsFilterCategoryPerformance = [
    { name: "All", clicked: true },
    { name: "Concert", clicked: false },
    { name: "Theater", clicked: false },
    { name: "Opera", clicked: false },
    { name: "Festival", clicked: false },
  ];

  /**
   * Flags for button, decide if chart or image is shown in the html page.
   */
  buttonsFilterPresentation = [
    { name: "Chart", clicked: true },
    { name: "Image", clicked: false },
  ];

  /**
   * Flag used to show loading animation.
   */
  isLoading: boolean = false;

  /**
   * Currently chosen month to look at events.
   */
  choosenMonth: any = "";

  /**
   * Indexes for the chosen peroformance and presentation
   */
  selectedIndexFilterCategoryPerformance = 0;
  selectedIndexFilterPresentation = 0;

  /**
   * Data for the chart/image, data is found via API
   */
  currentData: any = null;

  /**
   * Stores the last known vaild moth
   */
  lastMonth: any = "";

  /**
   * Flag used for input validation
   */
  validInput: boolean = true;

  /**
   * List of valid month names, used for validation
   */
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

  /**
   * Uses Router to navigate back to the homepage.
   */
  goToHomepage() {
    this.router.navigate(["/"]);
  }

  /**
   * Runs upon initialisation, sets the current month as the chosen month and fetched initial data.
   */
  ngOnInit() {
    this.setMonth();
    this.choosenMonth = this.lastMonth;
    this.fetchData(this.lastMonth);
  }

  /**
   * Sets the flag for loading animation to false.
   */
  setLoadingFalse() {
    this.isLoading = false;
  }

  /**
   * Sets the current month as the last valid month.
   */
  setMonth() {
    this.lastMonth = this.validMonths[new Date().getMonth()];
  }

  /**
   * Sets a new month as the current month based on user input.
   * Fetches the data for the newly selected month.
   *
   * @param event the input event of the user selecting a new month.
   */
  onMonthChange(event: any) {
    let selectedMonth = event.target.value;
    if (this.validateInput(selectedMonth)) {
      this.choosenMonth = selectedMonth;
      this.fetchData(selectedMonth);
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


  /**
   * Validates the input of a new month.
   * Checks it against the fixed list of predefined months.
   *
   * @param selectedMonth the month input from the user.
   */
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

  /**
   * Converts a string of a selected month into the corresponding number.
   *
   * @param selectedMonth the month selected.
   */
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

  /**
   * Fetches the data for the selected month from the backend.
   *
   * @param selectedMonth the month selected by the user.
   */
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
          this.cdr.detectChanges();
        },
        (error) => {
          console.error("Error fetching data:", error);
        }
      );
  }

  /**
   * Switches between showing the chart and the image in the html page.
   *
   * @param number the index of the event selected.
   */
  switchVisualization(number: number) {
    this.selectedIndexFilterPresentation = number;
    this.buttonsFilterPresentation.forEach((button, i) => {
      button.clicked = i === number;
    });
  }

  /**
   * Logic for button switching between categories.
   *
   * @param index the index of the category selected.
   */
  toggleButton(index: number) {
    this.selectedIndexFilterCategoryPerformance = index;
    this.buttonsFilterCategoryPerformance.forEach((button, i) => {
      button.clicked = i === index;
    });
    this.fetchData(this.choosenMonth);
  }

  /**
   * Naviagates back to the previouse page using location.
   */
  goBack(): void {
    this.location.back();
  }
}
