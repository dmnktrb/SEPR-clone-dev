import { HttpParams } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { AuthRequest } from "../dtos/auth-request";
import { Observable } from "rxjs";
import { HttpClient } from "@angular/common/http";
import { tap } from "rxjs/operators";
import { jwtDecode } from "jwt-decode";
import { Globals } from "../global/globals";
import { RegisterUserDto } from "../dtos/applicationUser";
import { userDataDto, UserUpdateDto } from "../dtos/applicationUser";

@Injectable({
  providedIn: "root",
})
export class AuthService {
  private authBaseUri: string = this.globals.backendUri + "/authentication";
  private regBaseUri: string = this.globals.backendUri + "/register";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /**
   * Login in the user. If it was successful, a valid JWT token will be stored
   *
   * @param authRequest User data
   */
  loginUser(authRequest: AuthRequest): Observable<string> {
    return this.httpClient
      .post(this.authBaseUri, authRequest, { responseType: "text" })
      .pipe(tap((authResponse: string) => this.setToken(authResponse)));
  }

  /**
   * Check if a valid JWT token is saved in the localStorage
   */
  isLoggedIn() {
    return (
      !!this.getToken() &&
      this.getTokenExpirationDate(this.getToken()).valueOf() >
        new Date().valueOf()
    );
  }

  logoutUser() {
    console.log("Logout");
    localStorage.removeItem("authToken");
  }

  getToken() {
    return localStorage.getItem("authToken");
  }

  /**
   * Returns the user role based on the current token
   */
  getUserRole() {
    if (this.getToken() != null) {
      const decoded: any = jwtDecode(this.getToken());
      const authInfo: string[] = decoded.rol;
      if (authInfo.includes("ROLE_ADMIN")) {
        return "ADMIN";
      } else if (authInfo.includes("ROLE_USER")) {
        return "USER";
      }
    }
    return "UNDEFINED";
  }

  /**
   * Gets the current users email
   */
  getUserEmail() {
    if (this.getToken() != null) {
      const decoded: any = jwtDecode(this.getToken());
      return decoded.sub;
    }
    return "UNDEFINED";
  }

  /**
   * Returns true if the user is an admin
   */
  isAdmin() {
    return this.getUserRole() == "ADMIN";
  }

  /**
   * Sets a token based on the input given.
   * @param authResponse the string used to set the token.
   */
  private setToken(authResponse: string) {
    localStorage.setItem("authToken", authResponse);
  }

  /**
   * Returns the expiration date of a specific token.
   * @param token the token being tested
   */
  private getTokenExpirationDate(token: string): Date {
    const decoded: any = jwtDecode(token);
    if (decoded.exp === undefined) {
      return null;
    }

    const date = new Date(0);
    date.setUTCSeconds(decoded.exp);
    return date;
  }

  /**
   * Register user to the system
   * @param user the user to register
   */
  registerUser(user: RegisterUserDto): Observable<string> {
    const params = new HttpParams().set("sendMail", "false");
    return this.httpClient
      .post(this.regBaseUri, user, {
        params,
        responseType: "text"
      })
      .pipe(
        tap((authResponse: string) => this.setToken(authResponse))
      );
  }
  /**
   * Register user to the system
   * @param user the user to register
   */
  addUserWhileAdmin(user: RegisterUserDto): Observable<string> {
    return this.httpClient
      .post(
        `${this.regBaseUri}?sendMail=true`,
        user,
        { responseType: "text" }
      );
  }

  addAdminWhileAdmin(user: RegisterUserDto): Observable<string> {
    return this.httpClient
        .post(`${this.regBaseUri}/admin`, user, { responseType: "text" });
  }

  /**
   * Update a user profile to the system.
   *
   * @param email the email of the user
   * @param userUpdateDto the data of the user
   */
  updateUserProfile(userUpdateDto: UserUpdateDto): Observable<void> {
    return this.httpClient.put<void>(
      `${this.globals.backendUri}/user/updateData`,
      userUpdateDto
    );
  }

  /**
   * Retrieves the user profile
   * @returns the user profile
   */
  getUserProfile(): Observable<userDataDto> {
    return this.httpClient.get<userDataDto>(
      `${this.globals.backendUri}/user/userData`
    );
  }
}
