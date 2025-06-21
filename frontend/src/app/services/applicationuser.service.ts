import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Globals } from '../global/globals';
import { ApplicationUser, ReadNewsByUser, SearchForUserDto, User } from "../dtos/applicationUser";
import { NewsPage } from "../dtos/newsPage";
import { RegisterUserDto } from '../dtos/applicationUser';
import { AuthRequest } from '../dtos/auth-request';
import { jwtDecode } from 'jwt-decode';
import { elements } from "chart.js";

@Injectable({
  providedIn: 'root'
})
export class ApplicationuserService {

  private userBaseUri: string = this.globals.backendUri + '/user';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
 * bans a user with the given id.
 * @param id the id of the user to ban
 * @returns nothing
 */
  banUser(id: number): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/banUser/${id}`, {});
  }

  /**
   * Unbans a user with the given id.
   * @param id the id of the user to unban
   * @returns nothing
   */
  unBanUser(id: number): Observable<void> {
    return this.httpClient.put<void>(`${this.userBaseUri}/unbanUser/${id}`, {});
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
  getLoyaltyPoints(): Observable<number> {
    return this.httpClient.get<number>(`${this.userBaseUri}/loyaltyPoints`);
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
   * Deletes a user
   * @param id of the user
   */
  deleteUserByEmail(email: string): Observable<void> {
    return this.httpClient.delete<void>(`${this.userBaseUri}/delete/${email}`);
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

  /**
   * Sends a mail to the email adress given to reset the password.
   *
   * @param email the address the mail is sent to.
   */
  sendForgotEmail(email: String, location: String): Observable<void> {
    return this.httpClient
      .put<void>(`${this.userBaseUri}/send/Forgot/${email}`, { location });
  }

  /**
   * Resets the password of a user.
   *
   * @param password the new password.
   * @param uuid the token of the reset.
   */
  resetPassword(password: String, uuid: String): Observable<boolean> {
    return this.httpClient.put<boolean>(`${this.userBaseUri}/reset/${password}/${uuid}`, {});
  }

  /**
   * Returns a List of all current users without the user currently active.
   *
   * @param email the mail of the user currently active.
   */
  getAllUsersWithoutCurrentUser(email: String): Observable<User[]> {
    return this.httpClient.get<User[]>(`${this.userBaseUri}/allUsers/WithoutCurrent/${email}`);
  }

  /**
   * Returns a List of users within searchfilter without the user currently active.
   *
   * @param email the mail of the user currently active.
   */
  getUserBySearch(dto: SearchForUserDto) {
    const urlForSearch = `${this.userBaseUri}/searchedUsers/WithoutCurrent`;

    const requestBody: any = {
      email: dto.email ?? null,
      admin: dto.admin ?? null,
      banned: dto.banned ?? null,
    };

    return this.httpClient.post<User[]>(
      urlForSearch,
      requestBody
    );
  }
}

