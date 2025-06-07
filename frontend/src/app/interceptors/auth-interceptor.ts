import { Injectable } from "@angular/core";
import {
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from "@angular/common/http";
import { AuthService } from "../services/auth.service";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";

/**
 * AuthInterceptor intercepts outgoing HTTP requests to add the Authorization header.
 * Skips interception for certain public API endpoints defined via exact URLs and regex patterns.
 */
@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  /**
   * List of URLs to skip for adding Authorization header.
   */
  private readonly exactUrls: string[];

  /**
   * List of regex patterns to match URLs that should skip interception.
   */
  private readonly regexPatterns: RegExp[];

  /**
   * Constructs the AuthInterceptor with dependencies and initializes URL patterns.
   *
   * @param authService AuthService for retrieving the JWT token.
   * @param globals Globals service providing the backend URI.
   */
  constructor(private authService: AuthService, private globals: Globals) {
    this.exactUrls = [
      `${this.globals.backendUri}/authentication`,
      `${this.globals.backendUri}/register`,
      `${this.globals.backendUri}/newsPages/notDraft`,
      `${this.globals.backendUri}/events/all`,
      `${this.globals.backendUri}/events/upcoming/search/events`,
      `${this.globals.backendUri}/search/artist/all`,
      `${this.globals.backendUri}/venue/search`,
      `${this.globals.backendUri}/performance/search/venues`,
      `${this.globals.backendUri}/performance/search`,
      `${this.globals.backendUri}/events/upcoming/search/events`,
      `${this.globals.backendUri}/floorplans`,
      `${this.globals.backendUri}/merch/search`,
    ];

    this.regexPatterns = [
      new RegExp(`${this.globals.backendUri}/newsPages/\\d+/simple$`),
      new RegExp(`${this.globals.backendUri}/newsPages/image/\\d+$`),
      new RegExp(`${this.globals.backendUri}/merch/\\d+$/image`),
      new RegExp(`${this.globals.backendUri}/events/top10(/[^/]+(/[^/]+)?)?$`),
      new RegExp(`^${this.globals.backendUri}/performance/search/events`),
      new RegExp(
        `^${this.globals.backendUri}/events/upcoming/search/events/artist`
      ),
      new RegExp(`^${this.globals.backendUri}/events/upcoming/search`),
      new RegExp(`^${this.globals.backendUri}/performance/\\d+/seats`),
      new RegExp(`^${this.globals.backendUri}/performance/\\d+/seatinfo`),
      new RegExp(`^${this.globals.backendUri}/events/upcoming/\\d+$`),
      new RegExp(`^${this.globals.backendUri}/events/search/\\d+$`),
    ];
  }

  /**
   * Intercepts outgoing HTTP requests to conditionally add Authorization header.
   *
   * @param req The original HTTP request.
   * @param next The next handler in the HTTP pipeline.
   * @returns The potentially modified HTTP request observable.
   */
  intercept(
    req: HttpRequest<any>,
    next: HttpHandler
  ): Observable<HttpEvent<any>> {
    if (req.method !== "DELETE" && this.shouldSkipInterception(req.url)) {
      return next.handle(req);
    }

    const authReq = req.clone({
      headers: req.headers.set(
        "Authorization",
        "Bearer " + this.authService.getToken()
      ),
    });
    return next.handle(authReq);
  }

  /**
   * Checks whether a request URL should be excluded from interception.
   *
   * @param url The URL of the request.
   * @returns True if the URL should be skipped, false otherwise.
   */
  private shouldSkipInterception(url: string): boolean {
    if (this.exactUrls.includes(url)) {
      return true;
    }

    return this.regexPatterns.some((pattern) => pattern.test(url));
  }
}
