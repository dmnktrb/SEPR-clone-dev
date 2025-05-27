import { Component } from "@angular/core";
import { SearchbarComponent } from "./searchbar/searchbar.component";

@Component({
  selector: "app-my-tickets",
  imports: [SearchbarComponent],
  templateUrl: "./my-tickets.component.html",
  styleUrl: "./my-tickets.component.css",
})
export class MyTicketsComponent {}
