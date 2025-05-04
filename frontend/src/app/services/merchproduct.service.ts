import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { MerchProduct } from '../dtos/merch-product';

@Injectable({
  providedIn: 'root'
})
export class MerchProductService {

  private merchProductBaseUri: string = this.globals.backendUri + '/merch-products';

  constructor(private httpClient: HttpClient, private globals: Globals) { }

  /** Gets full MerchProduct object */
  getMerchProductById(id: number): Observable<MerchProduct> {
    return this.httpClient.get<MerchProduct>(`${this.merchProductBaseUri}/${id}`);
  }

  /** Gets the id of a MerchProduct */
  getId(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.merchProductBaseUri}/${id}/id`);
  }

  /** Gets the price */
  getPrice(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.merchProductBaseUri}/${id}/price`);
  }

  /** Sets the price */
  setPrice(id: number, price: number): Observable<void> {
    return this.httpClient.put<void>(`${this.merchProductBaseUri}/${id}/price`, price);
  }

  /** Gets the loyalty point price */
  getLoyaltyPointPrice(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.merchProductBaseUri}/${id}/loyaltyPointPrice`);
  }

  /** Sets the loyalty point price */
  setLoyaltyPointPrice(id: number, points: number): Observable<void> {
    return this.httpClient.put<void>(`${this.merchProductBaseUri}/${id}/loyaltyPointPrice`, points);
  }

  /** Gets the name */
  getName(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.merchProductBaseUri}/${id}/name`);
  }

  /** Sets the name */
  setName(id: number, name: string): Observable<void> {
    return this.httpClient.put<void>(`${this.merchProductBaseUri}/${id}/name`, name);
  }

  /** Gets the description */
  getDescription(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.merchProductBaseUri}/${id}/description`);
  }

  /** Sets the description */
  setDescription(id: number, description: string): Observable<void> {
    return this.httpClient.put<void>(`${this.merchProductBaseUri}/${id}/description`, description);
  }
}
