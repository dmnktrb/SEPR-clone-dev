import { Component, OnInit } from "@angular/core";
import { Events } from "../../dtos/events";

@Component({
  selector: "app-footer",
  templateUrl: "./footer.component.html",
  styleUrls: ["./footer.component.scss"],
  standalone: false,
})

export class FooterComponent implements OnInit {

  events: Events[] = [];

  /**
   * Angular lifecycle hook that initializes component state.
   * Sets the events array to an empty list when the component initializes.
   */
  ngOnInit() {
    this.events = [];
  }
}
