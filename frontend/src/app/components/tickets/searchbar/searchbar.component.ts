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
    { name: "All", clicked: true },
    { name: "Purchases", clicked: false },
    { name: "Reservations", clicked: false },
    { name: "Cancellations", clicked: false },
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

    this.myTicketsContainer = this.mockedData();

    this.service
      .getTicketsByNameAndCategory(this.searchMyTicketsDto)
      .subscribe((response) => {
        this.myTicketsContainer = response;
      });
  }

  toggleButton(index: number) {
    this.selectedIndexFilterCategory = index;
    this.buttonsFilterCategoryPerformance.forEach((button, i) => {
      button.clicked = i === index;
    });
  }

  onInputChange() {
    this.fetchTickets();
  }

  goBack() {
    this.location.back();
    this.fetchTickets();
  }

  mockedData() {
    return [
      {
        order: [
          {
            id: 201,
            seatColNumber: 3,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 202,
            seatColNumber: 4,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 201,
            seatColNumber: 3,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 202,
            seatColNumber: 4,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 201,
            seatColNumber: 3,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 202,
            seatColNumber: 4,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 201,
            seatColNumber: 3,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 202,
            seatColNumber: 4,
            seatRowNumber: 7,
            price: 45.0,
            seatCategory: "ECONOMICAL",
          },
        ],
        totalPriceOrder: 90.0,
        eventName: "Rock Festival 2025",
        paymentStatusEnum: "PAID",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 203,
            seatColNumber: 1,
            seatRowNumber: 2,
            price: 30.0,
            seatCategory: "VIP",
          },
        ],
        totalPriceOrder: 30.0,
        eventName: "Poetry Slam Night",
        paymentStatusEnum: "RESERVED",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 204,
            seatColNumber: 10,
            seatRowNumber: 15,
            price: 75.5,
            seatCategory: "VIP",
          },
          {
            id: 205,
            seatColNumber: 11,
            seatRowNumber: 15,
            price: 75.5,
            seatCategory: "VIP",
          },
          {
            id: 206,
            seatColNumber: 12,
            seatRowNumber: 15,
            price: 75.5,
            seatCategory: "VIP",
          },
        ],
        totalPriceOrder: 226.5,
        eventName: "Broadway Musical Tour",
        paymentStatusEnum: "PAID",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 207,
            seatColNumber: 2,
            seatRowNumber: 5,
            price: 60.0,
            seatCategory: "STANDING",
          },
          {
            id: 208,
            seatColNumber: 3,
            seatRowNumber: 5,
            price: 60.0,
            seatCategory: "STANDING",
          },
        ],
        totalPriceOrder: 120.0,
        eventName: "Jazz Nights Live",
        paymentStatusEnum: "PAID",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 209,
            seatColNumber: 8,
            seatRowNumber: 12,
            price: 40.0,
            seatCategory: "STANDARD",
          },
        ],
        totalPriceOrder: 40.0,
        eventName: "Comedy Club Special",
        paymentStatusEnum: "CANCELLED",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 210,
            seatColNumber: 6,
            seatRowNumber: 8,
            price: 55.0,
            seatCategory: "STANDARD",
          },
          {
            id: 211,
            seatColNumber: 7,
            seatRowNumber: 8,
            price: 55.0,
            seatCategory: "STANDARD",
          },
        ],
        totalPriceOrder: 110.0,
        eventName: "Electronic Beats Night",
        paymentStatusEnum: "PAID",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 212,
            seatColNumber: 1,
            seatRowNumber: 1,
            price: 100.0,
            seatCategory: "STANDARD",
          },
        ],
        totalPriceOrder: 100.0,
        eventName: "New Year’s Gala Concert",
        paymentStatusEnum: "PAID",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 213,
            seatColNumber: 5,
            seatRowNumber: 10,
            price: 35.0,
            seatCategory: "ECONOMICAL",
          },
          {
            id: 214,
            seatColNumber: 6,
            seatRowNumber: 10,
            price: 35.0,
            seatCategory: "VIP",
          },
        ],
        totalPriceOrder: 70.0,
        eventName: "Indie Film Screening",
        paymentStatusEnum: "RESERVED",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 215,
            seatColNumber: 9,
            seatRowNumber: 20,
            price: 65.0,
            seatCategory: "STANDING",
          },
        ],
        totalPriceOrder: 65.0,
        eventName: "Symphony Orchestra Live",
        paymentStatusEnum: "PAID",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
      {
        order: [
          {
            id: 216,
            seatColNumber: 13,
            seatRowNumber: 22,
            price: 80.0,
            seatCategory: "VIP",
          },
        ],
        totalPriceOrder: 80.0,
        eventName: "Tech Conference Keynote",
        paymentStatusEnum: "RESERVED",
        performanceDate: new Date("2023-10-15T20:00:00"),
      },
    ];
  }
}
