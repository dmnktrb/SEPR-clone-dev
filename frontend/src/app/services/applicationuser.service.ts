import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Globals } from '../global/globals';
import { ApplicationUser, ReadNewsByUser } from "../dtos/applicationUser";
import { NewsPage } from "../dtos/newsPage";
import { RegisterUserDto } from '../dtos/applicationUser';
import { AuthRequest } from '../dtos/auth-request';
import { jwtDecode } from 'jwt-decode';

@Injectable({
  providedIn: 'root'
})
export class ApplicationuserService {

  private userBaseUri: string = this.globals.backendUri + '/user';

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

  /**
   * Returns a user based on the email of the user.
   * @param email the email of the user.
   */
  getUserByEmail(email: string): Observable<ApplicationUser> {
    return this.httpClient.get<ApplicationUser>(`${this.userBaseUri}/${email}`);
  }

  /**
   * Returns the NewsPages a specific user has already read based on the email of the user.
   * @param email the email of the user.
   */
  getReadNewsByEmail(email: string): Observable<ReadNewsByUser> {
    return this.httpClient.get<ReadNewsByUser>(`${this.userBaseUri}/readNews/${email}`);
  }

  /**
   * Marks a specific NewsPage as read by a user based on the email of the user.
   * @param newsPageId the id of the NewsPage being marked as read.
   * @param email the email of the user who read the mail.
   */
  markNewsAsRead(newsPageId: number, email: string): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/readNews/${email}/${newsPageId}`, {});
  }
}

