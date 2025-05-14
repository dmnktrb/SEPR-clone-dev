import { Component } from "@angular/core";
import { SearchbarComponent } from "./searchbar/searchbar.component";

import { Location } from "@angular/common";

@Component({
  selector: "app-event-upcoming-overview",
  imports: [SearchbarComponent],
  templateUrl: "./event-upcoming-overview.component.html",
  styleUrl: "./event-upcoming-overview.component.css",
})
export class EventUpcomingOverviewComponent {
  //Constructor injects Angular's Location service.
  constructor(private location: Location) {}

  //Navigates back to the previous page using browser history.
  goBack(): void {
    this.location.back();
  }
}
