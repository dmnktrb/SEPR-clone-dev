import { Component, type OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { MatDatepickerModule } from "@angular/material/datepicker";
import { MatInputModule } from "@angular/material/input";
import { MatNativeDateModule } from "@angular/material/core";
import { MatFormFieldModule } from "@angular/material/form-field";
import { ChartComponente } from "./chart/chart.component";
import { ImageComponent } from "./image/image.component";
import { last } from "lodash";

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
  ],
  templateUrl: "./eventPopularOverview.component.html",
  styleUrls: ["./eventPopularOverview.component.css"],
})
export class EventPopularOverviewComponent implements OnInit {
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

  //selected index for the category/presentation
  selectedIndexFilterCategoryPerformance = 0;
  selectedIndexFilterPresentation = 0;

  //data for the selected category
  currentData: any;
  //data for all categories
  totalData: any;

  //saved as String (January, February, ...)
  lastMonth: any = "";

  // initialization of the component eventOverview
  ngOnInit() {
    this.setMonth();
    this.fetchData(this.lastMonth);
  }

  // Method to determine the current month
  setMonth() {
    const months = [
      "None",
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

    this.lastMonth = months[new Date().getMonth()];
  }

  // Method called when the month changes
  onMonthChange(event: any) {
    let selectedMonth = event.target.value;

    if (!selectedMonth) {
      selectedMonth = this.lastMonth;
    }

    this.fetchData(selectedMonth);
  }

  // this method fetches the data for all categories and the selected category
  fetchData(selectedMonth: any) {
    const data = [
      {
        concertNames: [
          "ad",
          "Simon",
          "Jakobn",
          "Name",
          "Wtf",
          "Simon2",
          "MagNiemanden",
          "Wtf",
          "Simon2",
          "MagNiemanden",
        ],
        soldValues: [467, 576, 572, 79, 92, 574, 573, 576, 700, 800],
        images: [
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All1",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All2",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All3",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All4",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All5",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All6",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All7",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All8",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All9",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=All10",
        ],
      },
      {
        concertNames: [
          "Affe",
          "Simon",
          "Jakobn",
          "Name",
          "Wtf",
          "Simon2",
          "MagNiemanden",
          "Wtf",
          "Simon2",
          "MagNiemanden",
        ],
        soldValues: [467, 5, 572, 79, 92, 574, 44, 22, 22, 333],
        images: [
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert1",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert2",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert3",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert4",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert5",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert6",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert7",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert8",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert9",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=concert10",
        ],
      },
      {
        concertNames: [
          "Affe",
          "Simon",
          "Jakobn",
          "Name",
          "Wtf",
          "Simon2",
          "MagNiemanden",
          "Wtf",
          "Simon2",
          "MagNiemanden",
        ],
        soldValues: [467, 1, 21, 64, 45, 574, 5, 4, 3, 2],
        images: [
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater1",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater2",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater3",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater4",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater5",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater6",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater7",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater8",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater9",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Theater10",
        ],
      },
      {
        concertNames: [
          "Affe",
          "Simon",
          "Jakobn",
          "Name",
          "Wtf",
          "Simon2",
          "MagNiemanden",
          "Wtf",
          "Simon2",
          "MagNiemanden",
        ],
        soldValues: [100, 200, 300, 400, 500, 600, 700, 800, 900, 1000],
        images: [
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera1",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera2",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera3",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera4",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera5",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera6",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera7",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera8",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera9",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Opera10",
        ],
      },
      {
        concertNames: [
          "Affe",
          "Simon",
          "Jakobn",
          "Name",
          "Wtf",
          "Simon2",
          "MagNiemanden",
          "Wtf",
          "Simon2",
          "MagNiemanden",
        ],
        soldValues: [10, 20, 30, 40, 50, 60, 70, 80, 90, 100],
        images: [
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival1",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival2",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival3",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival4",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival5",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival6",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival7",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival8",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival9",
          "https://dummyimage.com/1200x600/24506e/2b3be6.png&text=Festival10",
        ],
      },
    ];

    this.totalData = data;
    this.currentData = data[this.selectedIndexFilterCategoryPerformance];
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
}
