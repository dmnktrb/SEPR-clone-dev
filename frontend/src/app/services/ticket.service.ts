import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";
import {PurchaseTicketDto, PurchaseTicketResponseDto, ticketDto} from "../dtos/ticketDto";
import {ReserveTicketDto} from "../dtos/ticketDto";
import {detailedTicketDto, PurchaseTicketDto, PurchaseTicketResponseDto, ticketDto} from "../dtos/ticketDto";

@Injectable({
  providedIn: "root",
})
export class TicketService {
  private ticketBaseUri: string = this.globals.backendUri + "/tickets";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /**
   * Gets ticket by ID
   * @param id of the ticket
   */
  /**
  getTicketById(id: number): Observable<Ticket> {
    console.log('Load ticket with ID ' + id);
    return this.httpClient.get<Ticket>(`${this.ticketBaseUri}/${id}`);
  }
    */

  /**
   * Gets the seat of a ticket
   * @param id of the ticket
   */
  getSeat(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.ticketBaseUri}/${id}/seat`);
  }

  /**
   * Gets the person (customer) of a ticket
   * @param id of the ticket
   */
  getPerson(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.ticketBaseUri}/${id}/person`);
  }

  /**
   * Gets the seat category of a ticket
   * @param id of the ticket
   */
  getSeatCategory(id: number): Observable<string> {
    return this.httpClient.get<string>(
      `${this.ticketBaseUri}/${id}/seatCategory`
    );
  }

  /**
   * Gets the event of a ticket
   * @param id of the ticket
   */
  getEvent(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.ticketBaseUri}/${id}/event`);
  }

  /**
   * Gets the price of a ticket
   * @param id of the ticket
   */
  getPrice(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.ticketBaseUri}/${id}/price`);
  }

  /**
   * Gets the payment status of a ticket
   * @param id of the ticket
   */
  getPaymentStatus(id: number): Observable<string> {
    return this.httpClient.get<string>(
      `${this.ticketBaseUri}/${id}/paymentStatus`
    );
  }

  getTicketsOfUserByNameAndCategory(
    searchMyTicketsDto: any
  ): Observable<any[]> {
    console.log("API call for the tickets with the DTO:", searchMyTicketsDto);

    return this.httpClient.post<any[]>(
      `${this.ticketBaseUri}/search`,
      searchMyTicketsDto
    );
  }

  generateQrCodeForTickets(ticketIds: number[], orderId: number): Observable<String[]>{
    return this.httpClient.post<any>(`${this.ticketBaseUri}/qrCode/${orderId}`, ticketIds);
  }

  validateTickets(link: string): Observable<any> {
    return this.httpClient.put(`${this.ticketBaseUri}/validate/ticket/${link}`, {}, {
      responseType: 'text' as 'json'
    });
  }

  getTicketBasedOnUuid(uuid: String): Observable<detailedTicketDto> {
    return this.httpClient.get<detailedTicketDto>(`${this.ticketBaseUri}/ticket/basedOn/uuid/${uuid}`);
  }

  /**
   * Sends a request to purchase tickets with payment.
   * @param purchaseTicketDto the full purchase DTO including tickets, card, and save option
   */
  buyTickets(purchaseTicketDto: PurchaseTicketDto): Observable<PurchaseTicketResponseDto> {
    return this.httpClient.post<PurchaseTicketResponseDto>(
        `${this.ticketBaseUri}/buy`,
        purchaseTicketDto
    );
  }

  /**
   * Sends a request to purchase tickets with payment.
   * @param reserveTicketDto the full purchase DTO including tickets
   */
  reserveTickets(reserveTicketDto: ReserveTicketDto): Observable<PurchaseTicketResponseDto> {
    return this.httpClient.post<PurchaseTicketResponseDto>(
        `${this.ticketBaseUri}/reserve`,
        reserveTicketDto
    );
  }

  /**
   * Sends a request to purchase reserved tickets with payment.
   * @param orderId the Id of the order being bought
   */
  buyReservedTicket(orderId: number): Observable<PurchaseTicketResponseDto> {
    return this.httpClient.put<PurchaseTicketResponseDto>(
      `${this.ticketBaseUri}/buy/reserved/${orderId}`, null);
  }


  getAlLReservedTicketsOfOrderByOrderId(orderId: number): Observable<ticketDto[]> {
    return this.httpClient.get<ticketDto[]>(`${this.ticketBaseUri}/allTickest/fromOrderId/${orderId}`);
  }

  removeTicketsFromOrderBasedOnTicketIds(ticketIds: number[], orderId: number): Observable<void> {
    return this.httpClient.put<void>(
      `${this.ticketBaseUri}/cancelTicketsBasedOnId/${orderId}`,
      ticketIds
    );
  }

}
