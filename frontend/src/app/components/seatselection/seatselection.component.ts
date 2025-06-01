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
  public selectedSeats: SeatDto[] = [];
  showSeats: boolean = false;
  performanceInfo: PerformanceSeatingSelectionInfoDto | null = null;
  hasStanding: boolean = true;

  seatPrices: { [key: string]: number } = {
    'VIP': null,
    'STANDARD': null,
    'Eco': null,
    'STANDING': null,
  };

  rows = 0;
  cols = 0;
  aisleCols: number[] = []; // Gänge an diesen Spalten
  seats: (SeatDto | null)[][] = [];
  standingSeats: SeatDto[] = [];
  seatSet: Set<string> = new Set<string>();
  performanceId: number = 0;
  price = 0;

  private seatContainer: HTMLElement | null = null;
  summaryElement: HTMLElement | null = null;
  totalElement: HTMLElement | null = null;

  isModalOpen = false;
  availablePercentage: number = 0;

  constructor(public authService: AuthService,
              public performanceService: PerformanceService,
              public router: Router,
              private route: ActivatedRoute,
              public  ticketService: TicketService,
              private notification: ToastrService,
              private modalService: ModalService,
              private location: Location
  ) { }




  removeSeat(selectedSeat: SeatDto): void {
    if (selectedSeat.type === "STANDING"){
      this.selectedSeats = this.selectedSeats.filter(s => s !== selectedSeat);
      this.standingSeats.push(selectedSeat);
      this.updateStandingAreaDisplay();
      this.price -= this.seatPrices[selectedSeat.type];
      return;
    }
    // Seat aus selectedSeats entfernen
    this.selectedSeats = this.selectedSeats.filter(s => s !== selectedSeat);

    // Auch im seats-Array den Status zurücksetzen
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

  onStandingClick(): void {
    if (this.standingSeats.length > 0) {
      const curr = this.standingSeats.pop();
      this.selectedSeats.push(curr);
      this.price += this.seatPrices[curr.type];
    }
    this.updateStandingAreaDisplay();
  }

  makeSeatKey(seat: SeatInfoDto): string {
    return `${seat.rowNr}-${seat.colNr}`;
  }

  private resetComponentState(): void {
    this.selectedSeats = [];
    this.showSeats = false;
    this.performanceInfo = null;
    this.seats = [];
    this.seatSet = new Set<string>();
    this.price = 0;
  }

  private loadPerformanceData(): void {
    this.performanceService.getPerformanceSeatingSelectionInformation(this.performanceId).subscribe({
      next: (data: PerformanceSeatingSelectionInfoDto) => {
        if (data) {
          this.performanceInfo = data;

          this.rows = this.performanceInfo.numberOfRows;
          this.cols = this.performanceInfo.numberOfCols;
          this.aisleCols = this.calculateAislePositions(this.cols);

          this.setupSeatPrices(this.performanceInfo);

          console.log('Performance Info:', this.performanceInfo);
          console.log(`Dynamic layout: ${this.rows} rows x ${this.cols} cols`);
          console.log('Aisle positions:', this.aisleCols);

          this.loadSeatInformation();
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

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = Number(params.get('performanceId'));
      if (!id) {
        this.router.navigate(['/']);
        return;
      }

      // Reset component state
      this.resetComponentState();

      this.performanceId = id;
      this.loadPerformanceData();
    });
  }

  private loadSeatInformation(): void {
    this.performanceService.getPerformanceSeatingInformation(this.performanceId).subscribe({
      next: (data: SeatInfoDto[]) => {
        console.log('Received seat data:', data);

        // Build seat set from occupied seats
        for (const seat of data) {
          const seatKey = this.makeSeatKey(seat);
          this.seatSet.add(seatKey);
        }
        console.log('Unique seat keys:', this.seatSet);

        // Create seats array with dynamic dimensions and aisle positions
        this.seats = Array.from({ length: this.rows }, (_, row: number) =>
          Array.from({ length: this.cols + this.aisleCols.length }, (_, col: number): SeatDto | null => {
            if (this.aisleCols.includes(col)) return null; // Aisle position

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

  private calculateAislePositions(totalCols: number): number[] {
    const sideSize = Math.floor(totalCols / 3);  // Size of left and right sections
    const middleSize = totalCols - (2 * sideSize);  // Middle gets the remainder

    // Aisle positions in the visual grid (0-based)
    const firstAisle = sideSize;  // After left section
    const secondAisle = sideSize + 1 + middleSize;  // After middle section (+1 for first aisle)

    console.log(`Sections: Left=${sideSize}, Middle=${middleSize}, Right=${sideSize}`);
    console.log(`Aisles at positions: ${firstAisle}, ${secondAisle}`);

    return [firstAisle, secondAisle];
  }


  private determineSeatType(row: number): SeatDto['type'] {
    // Determine seat type based on row position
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

  ngAfterViewInit(): void {
    this.seatContainer = document.getElementById('seat-container');
    this.summaryElement = document.querySelector('.text-gray-400.text-sm.mb-6') as HTMLElement;
    this.totalElement = document.querySelector('.text-white.text-lg.mb-4') as HTMLElement;

    if (this.seats.length > 0) {
      this.renderSeats();
      this.calculateAvailability();
    }
  }

  //to open modal
  openModal(): void {
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
  }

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
      // Hinzufügen, wenn noch nicht vorhanden
      if (!this.selectedSeats.includes(seat)) {
        this.selectedSeats.push(seat);
      }
      this.price += this.seatPrices[seat.type];

    } else {
      // Entfernen, falls vorhanden
      this.selectedSeats = this.selectedSeats.filter(s => s !== seat);
      this.price -= this.seatPrices[seat.type];
    }
    this.renderSeats();
  }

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

  private setupSeatPrices(info: PerformanceSeatingSelectionInfoDto): void {
    this.seatPrices = {
      'VIP': info.vipPrice / 100,
      'STANDARD': info.standardPrice / 100,
      'Eco': info.economicalPrice / 100,
      'STANDING': info.standingPrice / 100,
    };
  }

  private renderSeats(): void {
    if (!this.seatContainer) return;
    this.seatContainer.innerHTML = '';

    const topBorder = document.createElement('div');
    topBorder.className = 'border-t-2 border-white w-full mb-4';
    this.seatContainer.appendChild(topBorder);

    // Clear standing seats array before re-rendering
    this.standingSeats = [];

    // Render regular seats
    this.seats.forEach((row, rowIndex) => {
      const seatType = this.determineSeatType(rowIndex);

      // Skip individual standing seat rendering - we'll handle them as a block
      if (seatType === 'STANDING') {
        // Collect all standing seats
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

        if (seat.occupied) {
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

    // Add standing area as a single block at the bottom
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

  isSubmitting: boolean = false;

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


  goBack(): void {
    this.location.back();
  }
}
