import { Component } from "@angular/core";
import { Location } from "@angular/common";
import { searchMyTicketsDto } from "src/app/dtos/ticketDto";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { TicketService } from "src/app/services/ticket.service";
import { AuthService } from "src/app/services/auth.service";
import { myTicketDto } from "src/app/dtos/ticketDto";
import { TicketContainerComponent } from "./ticketContainer/ticket-container.component";

@Component({
  selector: "app-searchbar",
  imports: [CommonModule, FormsModule, TicketContainerComponent],
  templateUrl: "./searchbar.component.html",
  styleUrl: "./searchbar.component.css",
})
export class SearchbarComponent {
  /**
   * DTO used to search for tickets belonging to the currently logged-in user.
   */
  searchMyTicketsDto: searchMyTicketsDto = {
    email: "",
    input: "",
    category: "",
  };

  /**
   * Button configuration for filtering tickets by category.
   */
  buttonsFilterCategoryPerformance = [
    { name: "ALL", clicked: true },
    { name: "PAYED", clicked: false },
    { name: "RESERVED", clicked: false },
    { name: "CANCELLED", clicked: false },
  ];

  /**
   * Index of the currently selected category filter button.
   */
  selectedIndexFilterCategory = 0;

  /**
   * Array containing the user's tickets returned from the backend.
   */
  myTicketsContainer: myTicketDto[] = [];

  /**
   * Constructor for the component.
   * @param location Location for navigation.
   * @param service TicketService for ticket related queries.
   * @param autService AuthService for authentication.
   */
  constructor(
    private location: Location,
    private service: TicketService,
    private autService: AuthService
  ) {}

  /**
   * Lifecycle hook that is called after component initialization.
   * It triggers the initial fetch of the user's tickets.
   */
  ngOnInit() {
    this.fetchTickets();
  }

  /**
   * Fetches the user's tickets based on the current search input and selected category.
   * It populates the `myTicketsContainer` array with the result.
   */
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
      });
  }

  /**
   * Handles clicking a category filter button.
   * @param index - The index of the selected category button.
   */
  toggleButton(index: number) {
    this.myTicketsContainer = [];
    this.selectedIndexFilterCategory = index;
    this.buttonsFilterCategoryPerformance.forEach((button, i) => {
      button.clicked = i === index;
    });
    this.fetchTickets();
  }

  /**
   * Called whenever the input field changes.
   * Triggers a new fetch with the updated input filter.
   */
  onInputChange() {
    this.fetchTickets();
  }

  /**
   * Navigates back to the previous page and refreshes the ticket list.
   */
  goBack() {
    this.location.back();
    this.fetchTickets();
  }
}
