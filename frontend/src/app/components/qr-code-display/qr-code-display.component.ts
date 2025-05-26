import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import {AuthService} from "../../services/auth.service";
import {DatePipe, NgClass, NgIf} from "@angular/common";
import { Location } from '@angular/common';
import {TicketService} from "../../services/ticket.service";
import {detailedTicketDto, ticketDto} from "../../dtos/ticketDto";

@Component({
  selector: 'app-qr-code-display',
  imports: [
    NgIf,
    NgClass,
    DatePipe
  ],
  templateUrl: './qr-code-display.component.html',
  styleUrl: './qr-code-display.component.css'
})
export class QrCodeDisplayComponent implements OnInit {

  constructor(private route: ActivatedRoute, private authService: AuthService, private location: Location, private ticketService: TicketService) {}

  private isAdmin: boolean = false;

  hash: String = "";
  qrUuid: String = "";
  ticketUuid: String = "";
  ticketValid: String = "";
  thisTicket: detailedTicketDto;

  ngOnInit() {
    this.isAdmin = this.authService.isAdmin();
    if (!this.isAdmin){
      this.location.replaceState('/yourTicket');
    }
    this.route.paramMap.subscribe(params => {
      this.hash = params.get('hash') ?? '';
      this.qrUuid = params.get('qrUuid') ?? '';
      this.ticketUuid = params.get('ticketUuid') ?? '';
    });
    this.ticketService.getTicketBasedOnUuid(this.ticketUuid).subscribe({
      next: (ticket) => {
        this.thisTicket = ticket;
        console.log(this.thisTicket)
      },
      error: () => {
        console.log("Error in fetching Ticket!");
      }
    });
  }

  getIsAdmin(): boolean {
    return this.isAdmin;
  }

  validateTicket() {
    const link = `${this.hash}/${this.qrUuid}/${this.ticketUuid}`;
    this.ticketService.validateTickets(link).subscribe({
      next: (res) => {
        console.log(res);
        this.ticketValid = res;
      },
      error: (err) => {
        console.error('Validation failed', err);
        this.ticketValid = "Invalid Ticket";
      }
    });
  }

  callHelp(){
    console.log("ALARM! ALARM!")
  }

  reset() {
    this.hash = "";
    this.qrUuid = "";
    this.ticketUuid = "";
    this.ticketValid = "";
  }


}
