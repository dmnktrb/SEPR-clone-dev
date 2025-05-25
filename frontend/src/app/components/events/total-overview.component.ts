import { EventPopularOverviewComponent } from "./popularEvents/eventPopularOverview.component";
import { Component, ViewChild, ElementRef, AfterViewInit } from "@angular/core";
import { EventUpcomingOverviewComponent } from "./upcomingEvents/event-upcoming-overview.component";
import { ActivatedRoute } from "@angular/router";

@Component({
  selector: "app-total-overview",
  imports: [EventPopularOverviewComponent, EventUpcomingOverviewComponent],
  templateUrl: "./total-overview.component.html",
  styleUrls: ["./total-overview.component.css"],
})
export class TotalOverviewComponent implements AfterViewInit {
  constructor(private route: ActivatedRoute) {}

  @ViewChild(EventUpcomingOverviewComponent) upcomingEvents!: ElementRef;

  @ViewChild(EventPopularOverviewComponent)
  popularEventsComponent!: EventPopularOverviewComponent;

  scrollToSearch(): void {
    console.log("scrollToSearch wurde aufgerufen");
    const element = document.getElementById("event-search");
    if (element) {
      element.scrollIntoView({ behavior: "auto" });
    } else {
      console.warn("Element mit ID event-search nicht gefunden.");
    }
  }

  ngAfterViewInit(): void {
    const params = this.route.snapshot.queryParams;
    if (params["id"]) {
      this.popularEventsComponent.setLoadingFalse();
      setTimeout(() => {
        window.scrollTo(0, window.innerHeight);
      }, 100); // 100ms warten, damit alles gerendert ist
    }
  }
}
