import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";

@Injectable({
  providedIn: "root",
})
export class OrderService {
  private orderBaseUri: string = this.globals.backendUri + "/orders";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /**
   * Gets full Order object
   */

  /**
  getOrderById(id: number): Observable<Order> {
    return this.httpClient.get<Order>(`${this.orderBaseUri}/${id}`);
  }
  */

  /**
   * Gets price of an order
   */
  getPrice(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.orderBaseUri}/${id}/price`);
  }

  /**
   * Gets customerId of an order
   */
  getCustomerId(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.orderBaseUri}/${id}/customerId`);
  }

  /**
   * Gets ids (list of longs) of an order
   */
  getIds(id: number): Observable<number[]> {
    return this.httpClient.get<number[]>(`${this.orderBaseUri}/${id}/ids`);
  }

  /**
   * Gets receipts of an order
   */
  getReceipts(id: number): Observable<any[]> {
    return this.httpClient.get<any[]>(`${this.orderBaseUri}/${id}/receipts`);
  }

  /**
   * Gets orderType of an order
   */
  getOrderType(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.orderBaseUri}/${id}/orderType`);
  }

  fetchInvoiceByOrderId(orderId: number): Observable<any> {
    return this.httpClient.get<any>(`${this.orderBaseUri}/invoice/${orderId}`);
  }

  fetchInvoiceCancellationByOrderId(orderId: number): Observable<any> {
    return this.httpClient.get<any>(
      `${this.orderBaseUri}/invoice/cancellation/${orderId}`
    );
  }
}
