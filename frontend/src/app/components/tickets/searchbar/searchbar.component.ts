import { Component } from "@angular/core";
import { Location } from "@angular/common";
import { searchMyTicketsDto } from "src/app/dtos/searchMyTicketsDto";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { EventService } from "src/app/services/event.service";
import { TicketService } from "src/app/services/ticket.service";
import { AuthService } from "src/app/services/auth.service";
import { myTicketDto } from "src/app/dtos/myTicketDto";
import { TicketContainerComponent } from "./ticketContainer/ticket-container.component";

@Component({
  selector: "app-searchbar",
  imports: [CommonModule, FormsModule, TicketContainerComponent],
  templateUrl: "./searchbar.component.html",
  styleUrl: "./searchbar.component.css",
})
export class SearchbarComponent {
  searchMyTicketsDto: searchMyTicketsDto = {
    email: "",
    input: "",
    category: "",
  };

  //buttons for filtering categories
  buttonsFilterCategoryPerformance = [
    { name: "ALL", clicked: true },
    { name: "PAYED", clicked: false },
    { name: "RESERVED", clicked: false },
    { name: "CANCELLED", clicked: false },
  ];

  selectedIndexFilterCategory = 0;

  myTicketsContainer: myTicketDto[] = [];

  constructor(
    private location: Location,
    private service: TicketService,
    private autService: AuthService
  ) {}

  ngOnInit() {
    this.fetchTickets();
  }

  fetchTickets() {
    this.searchMyTicketsDto.category =
      this.buttonsFilterCategoryPerformance[
        this.selectedIndexFilterCategory
      ].name;
    this.searchMyTicketsDto.input = this.searchMyTicketsDto.input.trim();

    this.searchMyTicketsDto.email = this.autService.getUserEmail();

    this.service
      .getTicketsOfUserByNameAndCategory(this.searchMyTicketsDto)
      .subscribe((response) => {
        this.myTicketsContainer = response;
        console.log(this.myTicketsContainer);
      });
  }

  toggleButton(index: number) {
    this.myTicketsContainer = [];
    this.selectedIndexFilterCategory = index;
    this.buttonsFilterCategoryPerformance.forEach((button, i) => {
      button.clicked = i === index;
    });
    this.fetchTickets();
  }

  onInputChange() {
    this.fetchTickets();
  }

  goBack() {
    this.location.back();
    this.fetchTickets();
  }
}
