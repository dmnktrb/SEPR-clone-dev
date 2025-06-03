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
    DatePipe
  ],
  templateUrl: './qr-code-display.component.html',
  styleUrl: './qr-code-display.component.css'
})
export class QrCodeDisplayComponent implements OnInit {

  /**
   * Flag to indicate if the user is an admin or not.
   * @private
   */
  private isAdmin: boolean = false;

  /**
   * The hash of the QR-Code as a String.
   */
  hash: String = "";

  /**
   * The UUID of the QR-Code
   */
  qrUuid: String = "";

  /**
   * The UUID of the ticket.
   */
  ticketUuid: String = "";

  /**
   * String to indicate if the ticket is valid.
   */
  ticketValid: String = "";

  /**
   * Details about the ticket being checked.
   */
  thisTicket: detailedTicketDto;

  /**
   * Constructor for the component.
   * @param route ActivatedRoute for route parameters.
   * @param authService AuthService for authentication.
   * @param location Location for navigation.
   * @param ticketService TicketService for ticket related queries.
   */
  constructor(
    private route: ActivatedRoute,
    private authService: AuthService,
    private location: Location,
    private ticketService: TicketService
  ) {}

  /**
   * Lifecycle hook, runs upon initialization.
   * Retrieves the data connected to the QR-Code from the backend.
   */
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

  /**
   * Method returns true if the user is an admin, false otherwise.
   */
  getIsAdmin(): boolean {
    return this.isAdmin;
  }

  /**
   * Checks the validity of the ticket selected by querying the backend.
   */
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

  /**
   * Method called if a ticket is invalid.
   * This does nothing currently.
   */
  callHelp(){
    console.log("ALARM! ALARM!")
  }

  /**
   * Resets the page for the next ticket.
   */
  reset() {
    this.hash = "";
    this.qrUuid = "";
    this.ticketUuid = "";
    this.ticketValid = "";
    this.thisTicket = null;
  }


}
