import {
  Component,
  Input,
  type OnChanges,
  type SimpleChanges,
  type OnInit,
  type OnDestroy,
} from "@angular/core";
import { CommonModule } from "@angular/common"; // Add CommonModule import
import { Chart } from "chart.js/auto";

@Component({
  selector: "app-chart",
  templateUrl: "./chart.component.html",
  styleUrls: ["./chart.component.css"],
  imports: [CommonModule],
  standalone: true,
})
export class ChartComponente implements OnInit, OnChanges {
  @Input() currentData: any;

  chart: any;

  // Initializes the chart when the component is created
  ngOnInit() {
    this.createChart();
  }

  // Updates the chart when input data changes
  ngOnChanges(changes: SimpleChanges) {
    if (changes["currentData"] && changes["currentData"].currentValue) {
      if (this.chart) {
        this.updateChart();
      } else {
        this.createChart();
      }
    }
  }

  // Replaces dataset values and refreshes the chart
  updateChart() {
    this.chart.data.datasets[0].data = this.currentData.saleFigures;
    this.chart.update();
  }

  // Configures and creates a new bar chart using Chart.js
  createChart() {
    if (!this.currentData || !this.currentData.saleFigures) {
      return; // Prevent chart creation if data is not valid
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
              font: { family: "SF Pro", size: 12 },
            },
          },
          y: {
            grid: { display: true, color: "rgba(255, 255, 255, 0.3)" },
            border: { display: true, color: "rgba(255, 255, 255, 0.5)" },
            ticks: {
              display: true,
              color: "rgba(255, 255, 255, 0.7)",
              font: { family: "SF Pro", size: 12 },
            },
          },
        },
        plugins: {
          legend: {
            display: true,
            labels: {
              font: { family: "SF Pro", size: 14, weight: "normal" },
              color: "rgba(255, 255, 255, 0.7)",
            },
          },
        },
      },
    });
  }
}
