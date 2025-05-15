import { EventPopularOverviewComponent } from "./popularEvents/eventPopularOverview.component";
import { Component, ViewChild, ElementRef, AfterViewInit } from "@angular/core";
import { EventUpcomingOverviewComponent } from "./upcomingEvents/event-upcoming-overview.component";

@Component({
  selector: "app-total-overview",
  imports: [EventPopularOverviewComponent, EventUpcomingOverviewComponent],
  templateUrl: "./total-overview.component.html",
  styleUrls: ["./total-overview.component.css"],
})
export class TotalOverviewComponent {
  // ViewChild for the popular events component
  @ViewChild(EventUpcomingOverviewComponent) upcomingEvents!: ElementRef;

  //scrolls to the search bar
  scrollToSearch(): void {
    const element = document.getElementById("event-search");

    element.scrollIntoView({ behavior: "smooth" });
  }
}
