import { Component, OnInit, AfterViewInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { CommonModule } from '@angular/common';
import {SeatDto, SeatInfoDto} from 'src/app/dtos/SeatDto';
import {PerformanceService} from "../../services/performance.service";
import {userDataDto} from "../../dtos/applicationUser";
import {ActivatedRoute, Router} from "@angular/router";
import { PerformanceSeatingSelectionInfoDto } from 'src/app/dtos/SeatDto';
import {CreateTicketDto, mapTicketsToCreateDtos, ReserveTicketDto, ticketDto} from "../../dtos/ticketDto";
import {TicketService} from "../../services/ticket.service";
import {toRelativeImport} from "@angular/compiler-cli";
import {ToastrService} from "ngx-toastr";
import { ModalService } from '../../services/modal.service';
import { Location } from "@angular/common";


@Component({
  selector: 'app-seatselection',
  templateUrl: './seatselection.component.html',
  styleUrls: ['./seatselection.component.scss'],
  standalone: true,
  imports: [CommonModule]
})
export class SeatSelectionComponent implements OnInit, AfterViewInit {

  /**
   * List of seats selected.
   */
  public selectedSeats: SeatDto[] = [];

  /**
   * Flag to indicate if the seats are being shown right now.
   */
  showSeats: boolean = false;

  /**
   * Information about the performance selected.
   */
  performanceInfo: PerformanceSeatingSelectionInfoDto | null = null;

  /**
   * Flag to indicate if the venue has standing tickets.
   */
  hasStanding: boolean = true;

  /**
   * Map of prices to seat categories.
   */
  seatPrices: { [key: string]: number } = {
    'VIP': null,
    'STANDARD': null,
    'Eco': null,
    'STANDING': null,
  };

  /**
   * Rows of the venue saved as a number.
   */
  rows = 0;

  /**
   * Columns of the venue saved as a number.
   */
  cols = 0;

  /**
   * Array containing all columns of seats of the venue.
   */
  aisleCols: number[] = [];

  /**
   * 2D-Array of seats representing the seats.
   */
  seats: (SeatDto | null)[][] = [];

  /**
   * Array of seats for stand-only tickets.
   */
  standingSeats: SeatDto[] = [];

  /**
   * Set containing all seats of the performance.
   */
  seatSet: Set<string> = new Set<string>();

  /**
   * The Id of the performance currenlty selected.
   */
  performanceId: number = 0;

  /**
   * The price of the selected seats.
   */
  price = 0;

  /**
   * The HTML element containing the seats.
   */
  private seatContainer: HTMLElement | null = null;

  /**
   * The HTML element containing the summary.
   */
  summaryElement: HTMLElement | null = null;

  /**
   * The HTMl element containing the total price.
   */
  totalElement: HTMLElement | null = null;

  /**
   * Flag to indicate if a modal is currenlty open.
   */
  isModalOpen = false;

  /**
   * Percentage of seats still available.
   */
  availablePercentage: number = 0;

  /**
   * Flag to indicate if the request is being submitted right now.
   */
  isSubmitting: boolean = false;

  /**
   * Wether or not the performande is already over
   */
  isOver: boolean = false;

  /**
   * Constructor for the component.
   * @param authService AuthService for authentication.
   * @param performanceService PerformanceService for performance related queries.
   * @param router Router for navigation.
   * @param route ActivatedRoute for route parameters.
   * @param ticketService TicketService for ticket related queries.
   * @param notification ToastrService for success, info and error display.
   * @param modalService ModalService for modal display.
   * @param location Location for navigation.
   */
  constructor(public authService: AuthService,
              public performanceService: PerformanceService,
              public router: Router,
              private route: ActivatedRoute,
              public  ticketService: TicketService,
              private notification: ToastrService,
              private modalService: ModalService,
              private location: Location
  ) { }

  /**
   * Lifecycle hook, runs upon initialisation.
   * Loads performance info.
   */
  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = Number(params.get('performanceId'));
      if (!id) {
        this.router.navigate(['/']);
        return;
      }
      this.resetComponentState();

      this.performanceId = id;
      this.loadPerformanceData();
    });
  }

  /**
   * Removes a selected seat, resets its state, updates pricing and UI.
   * @param selectedSeat The seat to be removed.
   */
  removeSeat(selectedSeat: SeatDto): void {
    if (selectedSeat.type === "STANDING"){
      this.selectedSeats = this.selectedSeats.filter(s => s !== selectedSeat);
      this.standingSeats.push(selectedSeat);
      this.updateStandingAreaDisplay();
      this.price -= this.seatPrices[selectedSeat.type];
      return;
    }
    this.selectedSeats = this.selectedSeats.filter(s => s !== selectedSeat);

    for (let row of this.seats) {
      for (let seat of row) {
        if (!seat) continue;
        if (seat === selectedSeat) {
          seat.selected = false;
        }
      }
    }
    this.price -= this.seatPrices[selectedSeat.type];

    this.renderSeats();
  }

  /**
   * Calculates the availability percentage based on total and unoccupied seats.
   */
  private calculateAvailability(): void {
    let totalSeats = 0;
    let availableSeats = 0;

    this.seats.forEach(row => {
      row.forEach(seat => {
        if (seat) {
          totalSeats++;
          if (!seat.occupied) {
            availableSeats++;
          }
        }
      });
    });

    this.availablePercentage = totalSeats > 0 ? Math.round((availableSeats / totalSeats) * 100) : 0;
  }


  /**
   * Selects a standing seat if available, updates pricing and UI.
   */
  onStandingClick(): void {
    if (this.standingSeats.length > 0) {
      const curr = this.standingSeats.pop();
      this.selectedSeats.push(curr);
      this.price += this.seatPrices[curr.type];
    }
    this.updateStandingAreaDisplay();
  }


  /**
   * Generates a unique string key for a seat based on its row and column.
   * @param seat The seat info.
   * @returns A string key in the format "row-col".
   */
  makeSeatKey(seat: SeatInfoDto): string {
    return `${seat.rowNr}-${seat.colNr}`;
  }

  /**
   * Resets all component state including seat selection, layout, and pricing.
   */
  private resetComponentState(): void {
    this.selectedSeats = [];
    this.showSeats = false;
    this.performanceInfo = null;
    this.seats = [];
    this.seatSet = new Set<string>();
    this.price = 0;
  }

  /**
   * Loads performance-related data and sets up seat layout and prices.
   */
  private loadPerformanceData(): void {
    this.performanceService.getPerformanceSeatingSelectionInformation(this.performanceId).subscribe({
      next: (data: PerformanceSeatingSelectionInfoDto) => {
        if (data) {
          this.performanceInfo = data;

          this.rows = this.performanceInfo.numberOfRows;
          this.cols = this.performanceInfo.numberOfCols;
          this.aisleCols = this.calculateAislePositions(this.cols);

          this.setupSeatPrices(this.performanceInfo);
          this.loadSeatInformation();
          this.isOver = this.checkIsOver();
        } else {
          console.error('No performance seating selection information found');
          this.router.navigate(['/']);
        }
      },
      error: (error) => {
        console.error('Error loading performance seating selection information', error);
        this.router.navigate(['/']);
      }
    });
  }

  /**
   * Loads seating info for the performance and renders the seat grid.
   */
  private loadSeatInformation(): void {
    this.performanceService.getPerformanceSeatingInformation(this.performanceId).subscribe({
      next: (data: SeatInfoDto[]) => {
        console.log('Received seat data:', data);

        for (const seat of data) {
          const seatKey = this.makeSeatKey(seat);
          this.seatSet.add(seatKey);
        }
        console.log('Unique seat keys:', this.seatSet);

        this.seats = Array.from({ length: this.rows }, (_, row: number) =>
          Array.from({ length: this.cols + this.aisleCols.length }, (_, col: number): SeatDto | null => {
            if (this.aisleCols.includes(col)) return null;

            const offset = this.aisleCols.filter(aisleCol => aisleCol < col).length;
            const realCol = col - offset;

            const oneBasedRow = row + 1;
            const oneBasedCol = realCol + 1;

            return {
              row: oneBasedRow,
              col: oneBasedCol,
              selected: false,
              occupied: this.seatSet.has(`${oneBasedRow}-${oneBasedCol}`),
              type: this.determineSeatType(row),
            };
          })
        );

        this.calculateAvailability();
        this.renderSeats();
      },
      error: (error) => {
        console.error('Error loading seat data', error);
        this.router.navigate(['/']);
      }
    });
  }

  /**
   * Determines positions of aisle columns based on total columns.
   * @param totalCols Total columns including seating sections.
   * @returns Array of aisle column indexes.
   */
  private calculateAislePositions(totalCols: number): number[] {
    const sideSize = Math.floor(totalCols / 3);
    const middleSize = totalCols - (2 * sideSize);

    const firstAisle = sideSize;
    const secondAisle = sideSize + 1 + middleSize;

    console.log(`Sections: Left=${sideSize}, Middle=${middleSize}, Right=${sideSize}`);
    console.log(`Aisles at positions: ${firstAisle}, ${secondAisle}`);

    return [firstAisle, secondAisle];
  }

  /**
   * Maps a row index to a seat category type (VIP, STANDARD, etc.).
   * @param row Row index.
   * @returns The type of the seat.
   */
  private determineSeatType(row: number): SeatDto['type'] {
    if (row <= this.performanceInfo!.endVipRow) {
      return 'VIP';
    } else if (row <= this.performanceInfo!.endStandardRow) {
      return 'STANDARD';
    } else if (row <= this.performanceInfo!.endEconomicalRow) {
      return 'Eco';
    } else {
      return 'STANDING';
    }
  }

  /**
   * Handles reservation flow: verifies selection, shows confirmation modal, creates reservation.
   */
  async onReserveTickets() {
    if (this.selectedSeats.length <= 0) {
      this.notification.error("You need to add Seats to reserve tickets");
      return;
    } else if (this.selectedSeats.length >= 5) {
      this.notification.error("You cannot reserve more than 4 seats")
      return;
    }

    const confirmed = await this.modalService.confirm({
      message: 'Do you really want to reserve these seat?',
      title: 'Confirm Reservation',
      confirmText: 'Reserve',
      cancelText: 'Cancel',
      confirmColor: 'bg-green-600 hover:bg-green-700'
    });

    if (!confirmed) {
      return;
    }

    let toCreate: ticketDto[] = [];

    for (const seat of this.selectedSeats) {
      const seatAsTicket: ticketDto = {
        performanceId: Number(this.route.snapshot.paramMap.get('performanceId')),
        seatRowNumber: seat.row,
        seatColNumber: seat.col,
        seatCategory: seat.type,
        price: this.seatPrices[seat.type],
      };
      toCreate.push(seatAsTicket);
    }

    if (toCreate.length === 0) {
      console.log("Error, creating tickets failed");
      return;
    }

    sessionStorage.setItem('tickets', JSON.stringify(toCreate));
    sessionStorage.setItem('type', 'reserve');
    sessionStorage.setItem('isMerch', 'false')
    this.router.navigate(['/checkout']);
  }

  /**
   * Angular lifecycle hook: After view is initialized, render seat layout.
   */
  ngAfterViewInit(): void {
    this.seatContainer = document.getElementById('seat-container');
    this.summaryElement = document.querySelector('.text-gray-400.text-sm.mb-6') as HTMLElement;
    this.totalElement = document.querySelector('.text-white.text-lg.mb-4') as HTMLElement;

    if (this.seats.length > 0) {
      this.renderSeats();
      this.calculateAvailability();
    }
  }

  /**
   * Opens the seat detail modal.
   */
  openModal(): void {
    this.isModalOpen = true;
  }

  /**
   * Closes the seat detail modal.
   */
  closeModal(): void {
    this.isModalOpen = false;
  }


  /**
   * Toggles seat selection, updates pricing and triggers UI re-render.
   * @param rowIndex Index of the seat's row.
   * @param seatIndex Index of the seat in the row.
   */
  selectSeat(rowIndex: number, seatIndex: number): void {
    const seat = this.seats[rowIndex][seatIndex];
    if (!seat || seat.occupied) return;

    seat.selected = !seat.selected;

    console.log('Selected seat type', seat.type);

    if (seat.type === "STANDING"){
      this.onStandingClick();
      return;
    }


    if (seat.selected) {
      if (!this.selectedSeats.includes(seat)) {
        this.selectedSeats.push(seat);
      }
      this.price += this.seatPrices[seat.type];

    } else {
      this.selectedSeats = this.selectedSeats.filter(s => s !== seat);
      this.price -= this.seatPrices[seat.type];
    }
    this.renderSeats();
  }

  /**
   * Formats performance datetime and venue for display.
   * @param date Performance date as Date or string.
   * @param venueName Name of the venue.
   * @returns Formatted display string.
   */
  formatPerformanceDateTime(date: Date | string, venueName: string): string {
    const dateObj = typeof date === 'string' ? new Date(date) : date;

    const dateOptions: Intl.DateTimeFormatOptions = {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    };
    const formattedDate = dateObj.toLocaleDateString('en-US', dateOptions);

    const timeOptions: Intl.DateTimeFormatOptions = {
      hour: 'numeric',
      minute: '2-digit',
      hour12: true
    };
    const formattedTime = dateObj.toLocaleTimeString('en-US', timeOptions);

    return `${formattedDate} · ${formattedTime} · ${venueName}`;
  }

  /**
   * Initializes pricing map for each seat category.
   * @param info Seating pricing info DTO.
   */
  private setupSeatPrices(info: PerformanceSeatingSelectionInfoDto): void {
    this.seatPrices = {
      'VIP': info.vipPrice,
      'STANDARD': info.standardPrice,
      'Eco': info.economicalPrice,
      'STANDING': info.standingPrice,
    };
  }

  /**
   * Renders the seat layout grid and standing area UI elements.
   */
  private renderSeats(): void {
    if (!this.seatContainer) return;
    this.seatContainer.innerHTML = '';

    const topBorder = document.createElement('div');
    topBorder.className = 'border-t-2 border-white w-full mb-4';
    this.seatContainer.appendChild(topBorder);

    this.standingSeats = [];

    this.seats.forEach((row, rowIndex) => {
      const seatType = this.determineSeatType(rowIndex);

      if (seatType === 'STANDING') {
        row.forEach((seat, seatIndex) => {
          if (seat && seat.type === 'STANDING' && !seat.occupied) {
            this.standingSeats.push(seat);
          }
        });
        return;
      }

      const rowDiv: HTMLDivElement = document.createElement('div');
      rowDiv.className = 'flex items-center gap-2 mb-2 w-max overflow-x-auto';

      const leftLabel: HTMLDivElement = document.createElement('div');
      leftLabel.className = 'w-4 text-xs text-center select-none';
      leftLabel.textContent = (rowIndex + 1).toString();
      rowDiv.appendChild(leftLabel);

      const seatRow: HTMLDivElement = document.createElement('div');
      seatRow.className = 'flex gap-1 flex-nowrap overflow-x-auto max-w-full';

      row.forEach((seat, seatIndex) => {
        if (!seat) {
          const seatDiv: HTMLDivElement = document.createElement('div');
          seatDiv.className = 'w-6 h-6'; // Aisle position
          seatRow.appendChild(seatDiv);
          return;
        }

        const seatDiv: HTMLDivElement = document.createElement('div');
        seatDiv.dataset.row = seat.row.toString();
        seatDiv.dataset.col = seat.col.toString();
        seatDiv.className = 'flex-none h-6 w-6 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400';

        if (seat.occupied || this.isOver) {
          seatDiv.classList.add('bg-gray-700', 'cursor-not-allowed');
        } else if (seat.selected) {
          seatDiv.classList.add('bg-purple-700', 'cursor-pointer');
        } else {
          switch (seat.type) {
            case 'VIP':
              seatDiv.classList.add('bg-[#FFD700]', 'hover:bg-purple-300', 'cursor-pointer');
              break;
            case 'STANDARD':
              seatDiv.classList.add('bg-green-300', 'hover:bg-purple-300', 'cursor-pointer');
              break;
            case 'Eco':
              seatDiv.classList.add('bg-blue-300', 'hover:bg-purple-300', 'cursor-pointer');
              break;
          }
        }

        if (!seat.occupied && seat.type !== 'STANDING') {
          let tooltip: HTMLDivElement | null = null;

          seatDiv.addEventListener('mouseenter', (event) => {
            tooltip = document.createElement('div');
            tooltip.className =
                'fixed bg-white text-gray-800 text-xs px-2 py-1 rounded shadow-md z-50 ' +
                'whitespace-nowrap pointer-events-none select-none';
            tooltip.innerText = `${seat.type} – Row ${seat.row}, Seat ${seat.col}`;

            document.body.appendChild(tooltip);

            const mouseEvent = event as MouseEvent;
            const offsetX = 10;
            const offsetY = 20;
            tooltip.style.left = (mouseEvent.clientX + offsetX) + 'px';
            tooltip.style.top = (mouseEvent.clientY - offsetY) + 'px';
          });

          seatDiv.addEventListener('mouseleave', () => {
            if (tooltip && tooltip.parentElement) {
              tooltip.parentElement.removeChild(tooltip);
              tooltip = null;
            }
          });

          seatDiv.addEventListener('mousemove', (event) => {
            if (tooltip) {
              const mouseEvent = event as MouseEvent;
              const offsetX = 10;
              const offsetY = 20;
              tooltip.style.left = (mouseEvent.clientX + offsetX) + 'px';
              tooltip.style.top = (mouseEvent.clientY - offsetY) + 'px';
            }
          });

          seatDiv.addEventListener('click', () => {
            this.selectSeat(rowIndex, seatIndex);

            if (tooltip && tooltip.parentElement) {
              tooltip.parentElement.removeChild(tooltip);
              tooltip = null;
            }
          });
        }

        seatRow.appendChild(seatDiv);
      });

      rowDiv.appendChild(seatRow);

      const rightLabel: HTMLDivElement = document.createElement('div');
      rightLabel.className = 'w-4 text-xs text-center select-none';
      rightLabel.textContent = (rowIndex + 1).toString();
      rowDiv.appendChild(rightLabel);

      this.seatContainer!.appendChild(rowDiv);
    });

    if (this.performanceInfo?.standingPrice !== undefined) {
      const standingBlock = document.createElement('div');
      standingBlock.className = 'mt-8 mb-4';

      const standingArea = document.createElement('div');

      if (this.standingSeats.length > 0) {
        standingArea.classList.add('standing-area-block');
        standingArea.className = 'bg-gray-500 h-12 w-full rounded cursor-pointer flex items-center justify-center text-white';
        standingArea.textContent = `Standing Area (Tickets left: ${this.standingSeats.length})`;
        standingArea.dataset.id = 'standing-area';
        standingArea.addEventListener('click', () => this.onStandingClick());
      } else {
        standingArea.classList.add('standing-area-block');
        standingArea.className = 'bg-gray-700 h-12 w-full rounded flex items-center justify-center text-white';
        standingArea.textContent = 'Standing Area Sold out';
        standingArea.dataset.id = 'standing-area';
      }

      standingBlock.appendChild(standingArea);
      this.seatContainer!.appendChild(standingBlock);
    }
  }

  private updateStandingAreaDisplay(): void {
    const standingArea = this.seatContainer?.querySelector('[data-id="standing-area"]') as HTMLElement;
    console.log(standingArea);
    if (!standingArea) return;

    if (this.standingSeats.length > 0) {
      standingArea.className = 'bg-gray-500 h-12 w-full rounded cursor-pointer flex items-center justify-center text-white';
      standingArea.textContent = `Standing Area (Tickets left: ${this.standingSeats.length})`;
    } else {
      standingArea.className = 'bg-gray-700 h-12 w-full rounded flex items-center justify-center text-white';
      standingArea.textContent = 'Standing Area Sold out';
      standingArea.removeEventListener('click', () => this.onStandingClick());
    }
  }

  /**
   * Handles the ticket purchase flow: validates seats, creates tickets, and redirects to checkout.
   */
  onBuyTickets() {
    if (this.selectedSeats.length > 0) {
      this.isSubmitting = true;
      let toCreate: ticketDto[] = [];

      this.selectedSeats.forEach(seat => {
        const seatAsTicket: ticketDto = {
          performanceId: Number(this.route.snapshot.paramMap.get('performanceId')),
          seatRowNumber: seat.row,
          seatColNumber: seat.col,
          seatCategory: seat.type,
          price: this.seatPrices[seat.type]
        };
        toCreate.push(seatAsTicket);
      });

      if (toCreate.length === 0) {
        console.log("Error, creating tickets failed");
        this.isSubmitting = false;
      } else {
        sessionStorage.setItem('tickets', JSON.stringify(toCreate));
        sessionStorage.setItem('type', 'pay');

      setTimeout(() => {
        this.isSubmitting = false;
        sessionStorage.setItem('isMerch', 'false')
        this.router.navigate(['/checkout']);
      }, 1000);
    }

    } else {
      this.notification.error("You need to add Seats to buy tickets");
      return;
    }
  }

  /**
   * Navigates back to the previous page using browser history.
   */
  goBack(): void {
    this.location.back();
  }

  /**
   * Returns true if the user is loggen in, otherwise false
   */
  isLoggedIn(): boolean {
    return this.authService.isLoggedIn()
  }

  /**
   * Checks wether the perofrmance is already over
   */
  checkIsOver(): boolean {
    const today: Date = new Date();
    const endDate: Date = new Date(this.performanceInfo.endDate)
    if (endDate < today) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Redirects users to login but keeps their cart
   */
  onLoginAndBuy() {
    if (this.selectedSeats.length > 0) {
      this.isSubmitting = true;
      let toCreate: ticketDto[] = [];

      this.selectedSeats.forEach(seat => {
        const seatAsTicket: ticketDto = {
          performanceId: Number(this.route.snapshot.paramMap.get('performanceId')),
          seatRowNumber: seat.row,
          seatColNumber: seat.col,
          seatCategory: seat.type,
          price: this.seatPrices[seat.type]
        };
        toCreate.push(seatAsTicket);
      });

      if (toCreate.length === 0) {
        console.log("Error, creating tickets failed");
        this.isSubmitting = false;
      } else {
        sessionStorage.setItem('tickets', JSON.stringify(toCreate));
        sessionStorage.setItem('type', 'pay');
        sessionStorage.setItem('fromCheckout','true')
        sessionStorage.setItem('isMerch','false')
        console.log(sessionStorage.getItem('fromCheckout'));

        setTimeout(() => {
          this.isSubmitting = false;
          this.router.navigate(['/login']);
        }, 1000);
      }

    } else {
      this.notification.error("You need to add Seats to buy tickets");
      return;
    }
  }
}
