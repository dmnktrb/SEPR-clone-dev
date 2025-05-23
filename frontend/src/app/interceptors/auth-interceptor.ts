import {Injectable} from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import {AuthService} from '../services/auth.service';
import {Observable} from 'rxjs';
import {Globals} from '../global/globals';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  constructor(private authService: AuthService, private globals: Globals) {
  }

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const authUri = this.globals.backendUri + '/authentication';
    const registerUri = this.globals.backendUri + '/register';
    const allNewsUri = this.globals.backendUri + '/newsPages/notDraft';
    const allEventsUri = this.globals.backendUri + '/events/all';
    const isSimpleNewsPage = new RegExp(`${this.globals.backendUri}/newsPages/\\d+/simple$`);
    const isGettingImages = new RegExp(`${this.globals.backendUri}/newsPages/image/\\d+$`);
    const isGettingTop10Event =   new RegExp(`${this.globals.backendUri}/events/top10(/[^/]+(/[^/]+)?)?$`);
    const filteredEventsUri = this.globals.backendUri + '/events/upcoming/search/events';
    const filteredArtistUri = this.globals.backendUri + '/search/artist/all';
    const filteredVenueUri = this.globals.backendUri + '/venue/search';
    const isPerformancesOfEvent =   new RegExp(`^${this.globals.backendUri}/performance/search/events`);
    const isEventOfArtist =   new RegExp(`^${this.globals.backendUri}/events/upcoming/search/events/artist`);
    const isFilteredPerformance =   new RegExp(`^${this.globals.backendUri}/events/upcoming/search`);
    const PerformanceVenueUri = this.globals.backendUri + '/performance/search/venues';
    const performanceVenueUri = this.globals.backendUri + '/performance/search/venues';
    const getPerformanceSeatsInfoUri = new RegExp (`^${this.globals.backendUri}/performance/\\d+/seats`);


    // Do not intercept authentication requests
    if (req.method !== 'DELETE' && (req.url === authUri || req.url === registerUri || getPerformanceSeatsInfoUri.test(req.url) || req.url === allNewsUri || req.url === allEventsUri || isSimpleNewsPage.test(req.url) || isGettingImages.test(req.url) || isGettingTop10Event.test(req.url) || req.url === filteredEventsUri || req.url === filteredArtistUri || req.url === filteredVenueUri || isPerformancesOfEvent.test(req.url) || req.url === PerformanceVenueUri || isEventOfArtist.test(req.url) || isFilteredPerformance.test(req.url))) {
      console.log("not intercepted");
      return next.handle(req);
    }

    const authReq = req.clone({
      headers: req.headers.set('Authorization', 'Bearer ' + this.authService.getToken())
    });

    return next.handle(authReq);
  }
}
