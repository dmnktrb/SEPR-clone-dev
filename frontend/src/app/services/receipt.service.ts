import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";

@Injectable({
  providedIn: "root",
})
export class ReceiptService {
  private receiptBaseUri: string = this.globals.backendUri + "/receipts";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /**
   * Gets full Receipt object
   */
  /**
  getReceiptByOrderNr(orderNr: number): Observable<Receipt> {
    return this.httpClient.get<Receipt>(`${this.receiptBaseUri}/${orderNr}`);
  }
    */

  /**
   * Gets userId of a receipt
   */
  getUserId(orderNr: number): Observable<number> {
    return this.httpClient.get<number>(
      `${this.receiptBaseUri}/${orderNr}/userId`
    );
  }

  /**
   * Gets price of a receipt
   */
  getPrice(orderNr: number): Observable<number> {
    return this.httpClient.get<number>(
      `${this.receiptBaseUri}/${orderNr}/price`
    );
  }

  /**
   * Gets ids (list of longs) of a receipt
   */
  getIds(orderNr: number): Observable<number[]> {
    return this.httpClient.get<number[]>(
      `${this.receiptBaseUri}/${orderNr}/ids`
    );
  }

  /**
   * Gets orderType of a receipt
   */
  /**
  getOrderType(orderNr: number): Observable<void> {
    this.httpClient.get<string>(`${this.receiptBaseUri}/${orderNr}/orderType`);
  }
    */

  /**
   * Creates an invoice (Receipt) for the given order ID.
   * Sends a POST request to the backend to generate a receipt
   * for the specified order.
   *
   * @param orderId - The ID of the order for which the receipt should be created.
   * @returns An Observable containing the server response (e.g. the generated receipt)
   */
  fetchCreateInvoiceByOrderId(orderId: number): Observable<any> {
    return this.httpClient.post<any>(
      `${this.receiptBaseUri}/invoice/${orderId}`,
      {}
    );
  }

  fetchCreateInvoiceMerchByOrderId(orderId: number): Observable<any> {
    return this.httpClient.post<any>(
      `${this.receiptBaseUri}/invoice/merch/${orderId}`,
      {}
    );
  }

  /**
   * Creates a cancellation invoice for the given order ID.
   * Sends a POST request to the backend to generate a cancellation receipt
   * for the specified order.
   *
   * @param orderId - The ID of the order for which the cancellation receipt should be created.
   * @returns An Observable containing the server response (e.g. the generated cancellation receipt)
   */
  fetchCreateInvoiceCancellationByOrderId(orderId: number): Observable<any> {
    return this.httpClient.post<any>(
      `${this.receiptBaseUri}/invoice/cancellation/${orderId}`,
      {}
    );
  }
}
