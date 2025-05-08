import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {Globals} from '../global/globals';
import { RegisterUserDto } from '../dtos/RegisterUserDto';

@Injectable({
  providedIn: 'root'
})
export class ApplicationuserService {

  private userBaseUri: string = this.globals.backendUri + '/users';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
   * Gets the name of a user
   * @param id of the user
   */
  getName(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.userBaseUri}/${id}/name`);
  }

  /**
   * Gets the email of a user
   * @param id of the user
   */
  getEmail(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.userBaseUri}/${id}/email`);
  }

  /**
   * Changes the email of a user
   * @param id of the user
   * @param newEmail new email address
   */
  changeEmail(id: number, newEmail: string): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/${id}/email`, { email: newEmail });
  }

  /**
   * Register user to the system
   * @param user the user to register
   */
  registerUser(user: RegisterUserDto): Observable<any> {
    return this.httpClient.post<any>(`http://localhost:8080/api/v1/register`, user);
  }

  /**
   * Gets the loyalty points of a user
   * @param id of the user
   */
  getLoyaltyPoints(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.userBaseUri}/${id}/loyaltyPoints`);
  }

  /**
   * Gets the payment details of a user
   * @param id of the user
   */
  getPaymentDetails(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.userBaseUri}/${id}/paymentDetails`);
  }

  /**
   * Gets the address of a user
   * @param id of the user
   */
  getAddress(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.userBaseUri}/${id}/address`);
  }

  /**
   * Changes the payment details of a user
   * @param id of the user
   * @param paymentDetails the new payment details
   */
  changePaymentDetails(id: number, paymentDetails: any): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/${id}/paymentDetails`, paymentDetails);
  }

  /**
   * Deletes a user
   * @param id of the user
   */
  deleteUser(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.userBaseUri}/${id}`);
  }
}

