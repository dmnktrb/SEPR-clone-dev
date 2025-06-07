import { Component } from "@angular/core";
import { Location } from "@angular/common";
import { searchMyTicketsDto } from "src/app/dtos/ticketDto";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { TicketService } from "src/app/services/ticket.service";
import { AuthService } from "src/app/services/auth.service";
import { myTicketDto } from "src/app/dtos/ticketDto";
import { TicketContainerComponent } from "./ticketContainer/ticket-container.component";
import { MerchContainerComponent } from "./merchContainer/merch-container.component";
import { MerchProductService } from "src/app/services/merchproduct.service";
import { myMerchandiseDto } from "src/app/dtos/merchProduct";

@Component({
  selector: "app-searchbar",
  imports: [
    CommonModule,
    FormsModule,
    TicketContainerComponent,
    MerchContainerComponent,
  ],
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

  isLoading = false;

  flagSearchMerchandise = false;

  //Array containing the user's tickets returned from the backend.
  myTicketsContainer: myTicketDto[] = [];
  myMerchandiseContainer: myMerchandiseDto[] = [];

  /**
   * Constructor for the component.
   * @param location Location for navigation.
   * @param service TicketService for ticket related queries.
   * @param autService AuthService for authentication.
   */
  constructor(
    private location: Location,
    private service: TicketService,
    private autService: AuthService,
    private serviceMerch: MerchProductService
  ) {}

  /**
   * Lifecycle hook that is called after component initialization.
   * It triggers the initial fetch of the user's tickets.
   */
  ngOnInit() {
    if (!this.flagSearchMerchandise) {
      this.fetchTickets();
    } else {
      this.fetchMerchandise();
    }
  }

  fetchTickets() {
    this.isLoading = true;
    this.searchMyTicketsDto.category =
      this.buttonsFilterCategoryPerformance[
        this.selectedIndexFilterCategory
      ].name;
    if (this.searchMyTicketsDto.category === "TICKETS") {
      this.searchMyTicketsDto.category = "ALL";
    }
    this.searchMyTicketsDto.input = this.searchMyTicketsDto.input.trim();
    this.searchMyTicketsDto.email = this.autService.getUserEmail();

    this.service
      .getTicketsOfUserByNameAndCategory(this.searchMyTicketsDto)
      .subscribe({
        next: (response) => {
          this.myTicketsContainer = response;
          this.isLoading = false;
        },
        error: () => {
          this.isLoading = false;
        },
      });
  }

  fetchMerchandise() {
    this.searchMyTicketsDto.input = this.searchMyTicketsDto.input.trim();
    this.searchMyTicketsDto.email = this.autService.getUserEmail();
    this.searchMyTicketsDto.category = "ALL";

    this.serviceMerch.getMerchandiseOfUser(this.searchMyTicketsDto).subscribe({
      next: (response) => {
        this.myMerchandiseContainer = response;
        this.isLoading = false;
        console.log(this.myMerchandiseContainer);
      },
      error: () => {
        this.isLoading = false;
      },
    });
  }

  /**
   * Handles clicking a category filter button.
   * @param index - The index of the selected category button.
   */
  toggleButton(index: number) {
    this.selectedIndexFilterCategory = index;
    this.buttonsFilterCategoryPerformance.forEach((button, i) => {
      button.clicked = i === index;
    });

    this.myTicketsContainer = [];
    this.myMerchandiseContainer = [];

    if (!this.flagSearchMerchandise) {
      this.fetchTickets();
    } else {
      this.fetchMerchandise();
    }
  }

  toggleButtonMerchandise() {
    this.flagSearchMerchandise = !this.flagSearchMerchandise;
    if (this.flagSearchMerchandise) {
      this.fetchMerchandise();
    }
  }

  /**
   * Called whenever the input field changes.
   * Triggers a new fetch with the updated input filter.
   */
  onInputChange() {
    if (!this.flagSearchMerchandise) {
      this.fetchTickets();
    } else {
      this.fetchMerchandise();
    }
  }

  /**
   * Navigates back to the previous page and refreshes the ticket list.
   */
  goBack() {
    this.location.back();
    if (!this.flagSearchMerchandise) {
      this.fetchTickets();
    } else {
      this.fetchMerchandise();
    }
  }
}
