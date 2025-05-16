import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable, tap} from 'rxjs';
import {Globals} from '../global/globals';
import {ApplicationUser, ReadNewsByUser} from "../dtos/applicationUser";
import {NewsPage} from "../dtos/newsPage";
import { RegisterUserDto } from '../dtos/RegisterUserDto';
import {AuthRequest} from '../dtos/auth-request';
import {jwtDecode} from 'jwt-decode';
import {PerformanceDto, SimplePerformanceDto} from "../dtos/performanceDto";

@Injectable({
  providedIn: 'root'
})
export class PerformanceService {

  private performanceBaseUri: string = this.globals.backendUri + '/performance';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  getPerformancesByVenue(id: number): Observable<SimplePerformanceDto[]> {
    const params = {
      venueId: id,
    };
    console.log("API call for Performance with the following params: ", params);
    console.log(this.performanceBaseUri)
    return this.httpClient.get<SimplePerformanceDto[]>(
      `${this.performanceBaseUri}/search/venues`,
      {
        params,
      }
    );
  }

  getPerformancesOfEvent(id: number): Observable<SimplePerformanceDto[]> {
    const params = {
      eventId : id,
    };
    console.log("API call for Performance with the following params: ", params);
    console.log(this.performanceBaseUri)
    return this.httpClient.get<SimplePerformanceDto[]>(
      `${this.performanceBaseUri}/search/events`,
      {
        params,
      }
    );
  }
}

