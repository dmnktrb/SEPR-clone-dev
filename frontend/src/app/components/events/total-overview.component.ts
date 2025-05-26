import { EventPopularOverviewComponent } from "./popularEvents/eventPopularOverview.component";
import { Component, ViewChild, ElementRef, AfterViewInit } from "@angular/core";
import { EventUpcomingOverviewComponent } from "./upcomingEvents/event-upcoming-overview.component";
import { ActivatedRoute } from "@angular/router";
import { Subscription } from "rxjs";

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

  private queryParamsSub?: Subscription;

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
    this.queryParamsSub = this.route.queryParams.subscribe((params) => {
      if (params["id"]) {
        this.popularEventsComponent.setLoadingFalse();
        setTimeout(() => {
          window.scrollTo(0, window.innerHeight);
        }, 100);
      }

      if (params["event"]) {
        this.popularEventsComponent.setLoadingFalse();
        setTimeout(() => {
          window.scrollTo(0, window.innerHeight);
        }, 100);
      }
    });
  }

  ngOnDestroy(): void {
    this.queryParamsSub?.unsubscribe();
  }
}
