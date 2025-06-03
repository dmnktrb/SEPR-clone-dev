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

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  private readonly exactUrls: string[];
  private readonly regexPatterns: RegExp[];

  constructor(private authService: AuthService, private globals: Globals) {
    // Initialize exact URL matches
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
    ];

    // Initialize regex patterns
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

  intercept(
    req: HttpRequest<any>,
    next: HttpHandler
  ): Observable<HttpEvent<any>> {
    // Do not intercept authentication requests
    if (req.method !== "DELETE" && this.shouldSkipInterception(req.url)) {
      console.log("not intercepted");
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

  private shouldSkipInterception(url: string): boolean {
    // Check exact URL matches
    if (this.exactUrls.includes(url)) {
      return true;
    }

    // Check regex patterns
    return this.regexPatterns.some((pattern) => pattern.test(url));
  }
}
