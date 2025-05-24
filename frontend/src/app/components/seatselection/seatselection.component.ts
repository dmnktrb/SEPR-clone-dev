import { Component, OnInit, AfterViewInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { CommonModule } from '@angular/common';
import {SeatDto, SeatInfoDto} from 'src/app/dtos/SeatDto';
import {PerformanceService} from "../../services/performance.service";
import {userDataDto} from "../../dtos/userDataDto";
import {ActivatedRoute, Router} from "@angular/router";
import {CreateTicketDto, ticketDto} from "../../dtos/ticketDto";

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

  private seatPrices: { [key: string]: number } = {
    'VIP': 330,
    'STANDARD': 220,
    'Eco': 110,
    'Standing': 30,
  };

  rows = 10;
  cols = 15;
  aisleCols = [5, 11]; // Gänge an diesen Spalten
  seats: (SeatDto | null)[][] = [];
  seatSet: Set<string> = new Set<string>();

  private seatContainer: HTMLElement | null = null;
  summaryElement: HTMLElement | null = null;
  totalElement: HTMLElement | null = null;

  isModalOpen = false;
  availablePercentage: number = 0;

  constructor(public authService: AuthService, public performanceService: PerformanceService, public router: Router,  private route: ActivatedRoute) { }


  removeSeat(selectedSeat: SeatDto): void {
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

  makeSeatKey(seat: SeatInfoDto): string {
    return `${seat.rowNr}-${seat.colNr}`;
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('performanceId'));
    if (!id) {
      this.router.navigate(['/']);
      return;
    }

    this.performanceService.getPerformanceSeatingInformation(id).subscribe({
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

            return {
              row,
              col: realCol,
              selected: false,
              occupied: this.seatSet.has(`${row+1}-${realCol+1}`),
              type: row < 3 ? 'VIP' : row < 7 ? 'STANDARD' : 'Eco',
            };
          })
        );

        this.calculateAvailability(); // Optional
        this.renderSeats(); // Optional
      },
      error: (error) => {
        console.error('Error loading user data', error);
        this.router.navigate(['/']);
      }
    });
  }
  

  ngAfterViewInit(): void {
    this.seatContainer = document.getElementById('seat-container');
    this.summaryElement = document.querySelector('.text-gray-400.text-sm.mb-6') as HTMLElement;
    this.totalElement = document.querySelector('.text-white.text-lg.mb-4') as HTMLElement;

    this.renderSeats();
    this.calculateAvailability();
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

    // String z.B. "VIP Row 1, Seat 2"

    if (seat.selected) {
      // Hinzufügen, wenn noch nicht vorhanden
      if (!this.selectedSeats.includes(seat)) {
        this.selectedSeats.push(seat);
      }
    } else {
      // Entfernen, falls vorhanden
      this.selectedSeats = this.selectedSeats.filter(s => s !== seat);
    }
    this.renderSeats();
  }


  private renderSeats(): void {
    if (!this.seatContainer) return;
    this.seatContainer.innerHTML = '';

    this.seats.forEach((row, rowIndex) => {
      const rowDiv: HTMLDivElement = document.createElement('div');
      rowDiv.className = 'flex items-center gap-2 mb-2 w-max overflow-x-auto';

      const leftLabel: HTMLDivElement = document.createElement('div');
      leftLabel.className = 'w-4 text-xs text-center select-none';
      leftLabel.textContent = (rowIndex + 1).toString();
      rowDiv.appendChild(leftLabel);

      const seatRow: HTMLDivElement = document.createElement('div');
      seatRow.className = 'flex gap-1 flex-nowrap overflow-x-auto max-w-full';

      row.forEach((seat, seatIndex) => {
        const seatDiv: HTMLDivElement = document.createElement('div');

        if (!seat) {
          seatDiv.className = 'w-6 h-6'; // Gang
          seatRow.appendChild(seatDiv);
          return;
        }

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
            default:
              seatDiv.classList.add('bg-white', 'hover:bg-purple-300', 'cursor-pointer');
          }
        }

        if (!seat.occupied) {
          let tooltip: HTMLDivElement | null = null;

          seatDiv.addEventListener('mouseenter', (event) => {
            tooltip = document.createElement('div');
            tooltip.className =
              'fixed bg-white text-gray-800 text-xs px-2 py-1 rounded shadow-md z-50 ' +
              'whitespace-nowrap pointer-events-none select-none';
            tooltip.innerText = `${seat.type} – Row ${seat.row + 1}, Seat ${seat.col + 1}`;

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

            // Tooltip beim Klick sicher entfernen:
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
  }

  onBuyTickets(){
    if(this.selectedSeats.length > 0){
      let toCreate: ticketDto[] = []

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
      if (toCreate.length == 0) {
        console.log("Error, creating tickets failed")
      } else {
        sessionStorage.setItem('tickets', JSON.stringify(toCreate));
        this.router.navigate(['/checkout']);
      }
    }
  }
}
