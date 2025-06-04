import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Globals } from "../global/globals";
import { NewsPage } from "../dtos/newsPage";
import { PaymentCardForPaymentDto, SavedPaymentCardForDisplay } from "../dtos/paymentCard";
import { Observable } from "rxjs";

/**
 * Service to manage user payment cards.
 * Handles CRUD operations for stored payment methods.
 */
@Injectable({
  providedIn: "root",
})
export class PaymentCardService {
  /** Base URI for payment card endpoints */
  private paymentCardUri: string = this.globals.backendUri + '/paymentCard';

  /**
   * Constructs the PaymentCardService with required dependencies.
   *
   * @param httpClient Angular HttpClient for API requests.
   * @param globals Globals service providing base API URI.
   */
  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /**
   * Retrieves all payment cards saved by the current user.
   *
   * @returns Observable emitting a list of SavedPaymentCardForDisplay.
   */
  getPaymentCardsOfUser(): Observable<SavedPaymentCardForDisplay[]> {
    return this.httpClient.get<SavedPaymentCardForDisplay[]>(this.paymentCardUri + "/user");
  }

  /**
   * Saves a new payment card for the user.
   *
   * @param card Payment card data to be saved.
   * @returns Observable of the HTTP response.
   */
  saveCard(card: PaymentCardForPaymentDto) {
    return this.httpClient.post(this.paymentCardUri, card);
  }

  /**
   * Deletes a specific payment card by ID.
   *
   * @param id ID of the card to delete.
   * @returns Observable emitting void upon success.
   */
  deleteCard(id: number) {
    return this.httpClient.delete<void>(`${this.paymentCardUri}/${id}`);
  }

  /**
   * Retrieves a specific payment card by ID.
   *
   * @param id ID of the card to retrieve.
   * @returns Observable emitting the payment card data.
   */
  getCard(id: number): Observable<PaymentCardForPaymentDto> {
    return this.httpClient.get<PaymentCardForPaymentDto>(`${this.paymentCardUri}/${id}`);
  }
}
