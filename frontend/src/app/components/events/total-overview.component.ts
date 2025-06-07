import { EventPopularOverviewComponent } from "./popularEvents/eventPopularOverview.component";
import {Component, ViewChild, ElementRef, AfterViewInit, OnDestroy} from "@angular/core";
import { EventUpcomingOverviewComponent } from "./upcomingEvents/event-upcoming-overview.component";
import { ActivatedRoute } from "@angular/router";
import { Subscription } from "rxjs";

@Component({
  selector: "app-total-overview",
  imports: [EventPopularOverviewComponent, EventUpcomingOverviewComponent],
  templateUrl: "./total-overview.component.html",
  styleUrls: ["./total-overview.component.css"],
})
export class TotalOverviewComponent implements AfterViewInit, OnDestroy {

  /**
   * Constructor for the component.
   *
   * @param route ActivatedRoute for query parameters.
   */
  constructor(private route: ActivatedRoute) {}

  /**
   * Reference to the upcoming events child component
   */
  @ViewChild(EventUpcomingOverviewComponent)
  upcomingEvents!: ElementRef;

  /**
   * Reference to the popular events child component to control its loading state
   */
  @ViewChild(EventPopularOverviewComponent)
  popularEventsComponent!: EventPopularOverviewComponent;

  /**
   * Subscription object to later unsubscribe from query parameter changes
   */
  private queryParamsSub?: Subscription;

  /**
   * Smoothly scrolls the viewport to the element with id "event-search".
   * Can be triggered by buttons or links to focus the search section.
   */
  scrollToSearch(): void {
    const el = document.getElementById("event-search");
    if (el) {
      el.scrollIntoView({ behavior: "smooth", block: "start" });
    }
  }

  /**
   * Lifecycle hook called after Angular has fully initialized the component’s view.
   * Subscribes to query parameter changes to check for "id" or "event" flags.
   * When either parameter is present, it disables loading on the popular events component
   * and scrolls the window down by one viewport height.
   */
  ngAfterViewInit(): void {
    this.queryParamsSub = this.route.queryParams.subscribe((params) => {
      if (params["id"]) {
        this.popularEventsComponent.setLoadingFalse();
        setTimeout(() => {
          window.scrollTo(20, window.innerHeight);
        }, 100);
      }

      if (params["event"]) {
        this.popularEventsComponent.setLoadingFalse();
        setTimeout(() => {
          window.scrollTo(20, window.innerHeight);
        }, 100);
      }
    });
  }

  /**
   * Lifecycle hook called just before Angular destroys the component.
   * Ensures the query parameter subscription is properly unsubscribed to avoid memory leaks.
   */
  ngOnDestroy(): void {
    this.queryParamsSub?.unsubscribe();
  }
}
