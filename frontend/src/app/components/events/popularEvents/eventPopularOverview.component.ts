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
    EventUpcomingOverviewComponent,
  ],
  templateUrl: "./eventPopularOverview.component.html",
  styleUrls: ["./eventPopularOverview.component.css"],
})
export class EventPopularOverviewComponent implements OnInit {
  //Constructor injects Angular's Location service.
  constructor(
    private location: Location,
    private service: EventService,
    private cdr: ChangeDetectorRef
  ) {}

  //buttons for filtering categories
  buttonsFilterCategoryPerformance = [
    { name: "All", clicked: true },
    { name: "Concert", clicked: false },
    { name: "Theater", clicked: false },
    { name: "Opera", clicked: false },
    { name: "Festival", clicked: false },
  ];

  //buttons for filtering presentation
  buttonsFilterPresentation = [
    { name: "Chart", clicked: true },
    { name: "Image", clicked: false },
  ];

  choosenMonth: any = "";

  //selected index for the category/presentation
  selectedIndexFilterCategoryPerformance = 0;
  selectedIndexFilterPresentation = 0;

  //data for the selected category
  currentData: any = [0, 0, 0, 0, 0, 0, 0, 0, 0, 0];
  //data for all categories
  totalData: any;

  //saved as String (January, February, ...)
  lastMonth: any = "";

  validInput: boolean = true;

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
    "All",
  ];
  // initialization of the component eventOverview
  ngOnInit() {
    this.setMonth();
    this.fetchData(this.lastMonth);
  }

  // Method to determine the current month
  setMonth() {
    this.lastMonth = this.validMonths[new Date().getMonth()];
  }

  // Method called when the month changes
  onMonthChange(event: any) {
    let selectedMonth = event.target.value;

    if (this.validateInput(selectedMonth)) {
      this.fetchData(selectedMonth);
    }
  }

  // This method validates the input month
  validateInput(selectedMonth: any): boolean {
    this.validInput = true;

    if (!selectedMonth) {
      selectedMonth = this.lastMonth;
    }

    if (!this.validMonths.includes(selectedMonth)) {
      this.validInput = false;
    }

    const currentMonth = new Date().getMonth();

    if (this.getMonthInNumbers(selectedMonth) > currentMonth) {
      this.validInput = false;
    }

    return this.validInput;
  }

  //this method converts the month from String to number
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
  // this method fetches the data for all categories and the selected category
  fetchData(selectedMonth: any) {
    this.service.getTop10EventsByMonth(selectedMonth).subscribe(
      (data) => {
        this.totalData = data;
        this.currentData =
          this.totalData[this.selectedIndexFilterCategoryPerformance];
        console.log(this.currentData);
        this.cdr.detectChanges();
      },
      (error) => {
        console.error("Error fetching data:", error);
      }
    );
  }

  // this method switches the visualization of the data
  switchVisualization(number: number) {
    this.selectedIndexFilterPresentation = number;
    this.buttonsFilterPresentation.forEach((button, i) => {
      button.clicked = i === number;
    });
  }

  // this method switches the category of the data
  toggleButton(index: number) {
    this.selectedIndexFilterCategoryPerformance = index;
    this.buttonsFilterCategoryPerformance.forEach((button, i) => {
      button.clicked = i === index;
    });
    this.currentData = this.totalData[index];
  }

  //Navigates back to the previous page using browser history.
  goBack(): void {
    this.location.back();
  }
}
