import { Router } from "@angular/router";

import {
  Component,
  Input,
  type OnChanges,
  type SimpleChanges,
  type OnInit,
} from "@angular/core";
import { CommonModule } from "@angular/common";
import { Chart } from "chart.js/auto";

@Component({
  selector: "app-chart",
  templateUrl: "./chart.component.html",
  styleUrls: ["./chart.component.css"],
  imports: [CommonModule],
  standalone: true,
})
export class ChartComponente implements OnInit, OnChanges {
  // Input property to receive data from a parent component
  @Input() currentData: any;

  // Holds the Chart.js instance
  chart: any;

  constructor(private router: Router) {}

  /**
   * Lifecycle hook that runs once after the component is initialized.
   * Creates the chart for the first time
   */
  ngOnInit() {
    this.createChart();
  }

  /**
   * Lifecycle hook that runs when the input properties change.
   * It normalizes incoming data and updates or creates the chart.
   */
  ngOnChanges(changes: SimpleChanges) {
    if (changes["currentData"]) {
      let data = changes["currentData"].currentValue || {};

      // Normalize saleFigures to exactly 10 values
      if (!data.saleFigures || data.saleFigures.length === 0) {
        data.saleFigures = Array(10).fill(0);
      } else if (data.saleFigures.length < 10) {
        data.saleFigures = [
          ...data.saleFigures,
          ...Array(10 - data.saleFigures.length).fill(0),
        ];
      }

      // Normalize titles to exactly 10 values
      if (!data.titles || data.titles.length === 0) {
        data.titles = Array(10).fill("No data available");
      } else if (data.titles.length < 10) {
        data.titles = [
          ...data.titles,
          ...Array(10 - data.titles.length).fill("No data available"),
        ];
      }

      this.currentData = data;

      // If chart exists, update it; otherwise, create a new one
      if (this.chart) {
        this.updateChart();
      } else {
        this.createChart();
      }
    }
  }

  /**
   * Updates the existing chart's dataset with new data.
   * Useful when only the data changes, not the structure.
   */
  updateChart() {
    this.chart.data.datasets[0].data = this.currentData.saleFigures;
    this.chart.update();
  }
  /**
   * Lifecycle hook that runs when the component is destroyed.
   * Destroys the Chart.js instance to free up resources.
   */
  ngOnDestroy() {
    if (this.chart) {
      this.chart.destroy();
    }
  }

  /**
   * Initializes and creates a new bar chart using Chart.js.
   * If a chart already exists, it is destroyed first.
   */
  createChart() {
    if (this.chart) {
      this.chart.destroy();
    }

    if (!this.currentData || !this.currentData.saleFigures) {
      return; // Should not occur due to earlier fallback
    }

    this.chart = new Chart("MyChart", {
      type: "bar",
      data: {
        labels: [
          "TOP1",
          "TOP2",
          "TOP3",
          "TOP4",
          "TOP5",
          "TOP6",
          "TOP7",
          "TOP8",
          "TOP9",
          "TOP10",
        ],
        datasets: [
          {
            label: "TicketLine Performance",
            data: this.currentData.saleFigures,
            backgroundColor: "#5249d0",
            borderRadius: 10,
          },
        ],
      },
      options: {
        aspectRatio: 2.2,
        maintainAspectRatio: true,
        scales: {
          x: {
            grid: { display: false },
            border: { display: true, color: "rgba(255, 255, 255, 0.5)" },
            ticks: {
              display: true,
              color: "rgba(255, 255, 255, 0.7)",
              font: { family: "Open Sans", size: 12 },
            },
          },
          y: {
            grid: { display: true, color: "rgba(255, 255, 255, 0.3)" },
            border: { display: true, color: "rgba(255, 255, 255, 0.5)" },
            ticks: {
              display: true,
              color: "rgba(255, 255, 255, 0.7)",
              font: { family: "Open Sans", size: 12 },
            },
          },
        },
        plugins: {
          legend: {
            display: true,
            labels: {
              font: { family: "Open Sans", size: 14, weight: "normal" },
              color: "rgba(255, 255, 255, 0.7)",
            },
          },
        },
      },
    });
  }

  top10Indices = Array.from({ length: 10 }, (_, i) => i);

  navigateTo(index: number): void {
    const id = this.currentData?.eventIds?.[index];
    // Für Hash-Routing (Angular default mit useHash: true)
    window.location.href = `/#/events?id=${id}`;
  }
}
