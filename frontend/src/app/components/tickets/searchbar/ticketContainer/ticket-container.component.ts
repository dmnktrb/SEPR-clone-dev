import { myTicketDto } from "./../../../../dtos/myTicketDto";
import { Component } from "@angular/core";
import { Input } from "@angular/core";
import { CommonModule } from "@angular/common";

@Component({
  selector: "app-ticket-container",
  imports: [CommonModule],
  templateUrl: "./ticket-container.component.html",
  styleUrl: "./ticket-container.component.css",
})
export class TicketContainerComponent {
  @Input() myTicketsContainer: myTicketDto[] = [];
}
