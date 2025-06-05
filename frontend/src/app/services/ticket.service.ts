import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";
import { ReserveTicketDto } from "../dtos/ticketDto";
import {
  detailedTicketDto,
  PurchaseTicketDto,
  PurchaseTicketResponseDto,
  ticketDto,
} from "../dtos/ticketDto";
import {ReserveTicketDto} from "../dtos/ticketDto";
import {detailedTicketDto, PurchaseTicketDto, PurchaseTicketResponseDto, ticketDto} from "../dtos/ticketDto";
import jsPDF from "jspdf";
import {PaymentCardForPaymentDto} from "../dtos/paymentCard";

/**
 * Service for handling all ticket-related operations including purchasing,
 * reserving, querying details, and validating tickets.
 */
@Injectable({
  providedIn: "root",
})
export class TicketService {
  private ticketBaseUri: string = this.globals.backendUri + "/tickets";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /** Gets the seat number of a specific ticket */
  getSeat(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.ticketBaseUri}/${id}/seat`);
  }

  /** Gets the person/customer associated with a specific ticket */
  getPerson(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.ticketBaseUri}/${id}/person`);
  }

  /** Gets the seat category (e.g., VIP, regular) of a ticket */
  getSeatCategory(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.ticketBaseUri}/${id}/seatCategory`);
  }

  /** Gets the event associated with a ticket */
  getEvent(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.ticketBaseUri}/${id}/event`);
  }

  /** Gets the price of a specific ticket */
  getPrice(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.ticketBaseUri}/${id}/price`);
  }

  /** Gets the payment status of a ticket (e.g., PAID, UNPAID) */
  getPaymentStatus(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.ticketBaseUri}/${id}/paymentStatus`);
  }

  /**
   * Searches tickets owned by the user, filtered by name and category.
   * @param searchMyTicketsDto DTO containing filter criteria
   */
  getTicketsOfUserByNameAndCategory(searchMyTicketsDto: any): Observable<any[]> {
    console.log("API call for the tickets with the DTO:", searchMyTicketsDto);
    return this.httpClient.post<any[]>(`${this.ticketBaseUri}/search`, searchMyTicketsDto);
  }

  /**
   * Generates QR codes for selected tickets within a specific order.
   * @param ticketIds Array of ticket IDs
   * @param orderId ID of the order
   */
  generateQrCodeForTickets(ticketIds: number[], orderId: number): Observable<String[]> {
    return this.httpClient.post<any>(`${this.ticketBaseUri}/qrCode/${orderId}`, ticketIds);
  }

  /**
   * Validates a ticket using a UUID-based link.
   * @param link UUID link for validation
   */
  validateTickets(link: string): Observable<any> {
    return this.httpClient.put(`${this.ticketBaseUri}/validate/ticket/${link}`, {}, {
      responseType: 'text' as 'json'
    });
  }

  /**
   * Retrieves a ticket's full details based on its UUID.
   * @param uuid The UUID of the ticket
   */
  getTicketBasedOnUuid(uuid: String): Observable<detailedTicketDto> {
    return this.httpClient.get<detailedTicketDto>(`${this.ticketBaseUri}/ticket/basedOn/uuid/${uuid}`);
  }

  /**
   * Purchases tickets immediately with payment details.
   * @param purchaseTicketDto Purchase information including ticket and payment data
   */
  buyTickets(purchaseTicketDto: PurchaseTicketDto): Observable<PurchaseTicketResponseDto> {
    return this.httpClient.post<PurchaseTicketResponseDto>(
      `${this.ticketBaseUri}/buy`,
      purchaseTicketDto
    );
  }

  /**
   * Reserves tickets for a customer without immediate payment.
   * @param reserveTicketDto Reservation information including ticket data
   */
  reserveTickets(reserveTicketDto: ReserveTicketDto): Observable<PurchaseTicketResponseDto> {
    return this.httpClient.post<PurchaseTicketResponseDto>(
      `${this.ticketBaseUri}/reserve`,
      reserveTicketDto
    );
  }

  /**
   * Sends a request to purchase reserved tickets with payment.
   * @param paymentCardForPaymentDto information about the paymentcard used
   * @param orderId the Id of the order being bought
   */
  buyReservedTicket(paymentCardForPaymentDto: PaymentCardForPaymentDto, orderId: number): Observable<PurchaseTicketResponseDto> {
    return this.httpClient.put<PurchaseTicketResponseDto>(`${this.ticketBaseUri}/buy/reserved/${orderId}`, paymentCardForPaymentDto);
  }

  /**
   * Retrieves all reserved tickets associated with a given order.
   * @param orderId ID of the order
   */
  getAlLReservedTicketsOfOrderByOrderId(orderId: number): Observable<ticketDto[]> {
    return this.httpClient.get<ticketDto[]>(`${this.ticketBaseUri}/allTickest/fromOrderId/${orderId}`);
  }

  /**
   * Removes specific tickets from an order by ID.
   * @param ticketIds Array of ticket IDs to remove
   * @param orderId ID of the order the tickets belong to
   */
  removeTicketsFromOrderBasedOnTicketIds(ticketIds: number[], orderId: number): Observable<void> {
    return this.httpClient.put<void>(
      `${this.ticketBaseUri}/cancelTicketsBasedOnId/${orderId}`,
      ticketIds
    );
  }

  /**
   * Gets the orderId associated with a ticket based on the id of the ticket.
   */
  getOrderIdFromTicketId(ticketId: number): Observable<number>{
    return this.httpClient.get<number>(`${this.ticketBaseUri}/orderId/FromTicketId/${ticketId}`);
  }

  /**
   * Sends a mail confirming the purchase of tickets by the user
   */
  sendPurchaseEmail(ticketIds: number[], pdfArray: jsPDF[]): void {
    const formData = new FormData();
    formData.append('ticketIds', JSON.stringify(ticketIds));
    pdfArray.forEach((pdf, index) => {
      const blob = pdf.output('blob');
      formData.append('files', blob, `ticket-${index}.pdf`);
    });
    this.httpClient.post(`${this.ticketBaseUri}/purchase/email`, formData).subscribe({
        error: (err) => console.error("Email request failed:", err)
      });
  }
}
