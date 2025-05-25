import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable, tap } from "rxjs";
import { Globals } from "../global/globals";
import { ApplicationUser, ReadNewsByUser } from "../dtos/applicationUser";
import { NewsPage } from "../dtos/newsPage";
import { RegisterUserDto } from "../dtos/RegisterUserDto";
import { AuthRequest } from "../dtos/auth-request";
import { jwtDecode } from "jwt-decode";
import { PerformanceDto } from "../dtos/performanceDto";
import { SeatInfoDto } from "../dtos/SeatDto";

@Injectable({
  providedIn: "root",
})
export class PerformanceService {
  private performanceBaseUri: string = this.globals.backendUri + "/performance";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  getPerformancesByVenue(id: number): Observable<PerformanceDto[]> {
    const params = {
      venueId: id,
    };
    console.log("API call for Performance with the following params: ", params);
    console.log(this.performanceBaseUri);
    return this.httpClient.get<PerformanceDto[]>(
      `${this.performanceBaseUri}/search/venues`,
      {
        params,
      }
    );
  }

  /**
   * Gets performances based on date search criteria
   * @param searchDateDto The DTO containing the search criteria
   * @returns An observable containing an array of performances
   */
  getPerformancesByDate(searchDateDto: any): Observable<any[]> {
    console.log("API call for performances with body: ", searchDateDto);

    return this.httpClient.post<any[]>(
      `${this.performanceBaseUri}/search`,
      searchDateDto
    );
  }

  getPerformancesOfEvent(id: number): Observable<PerformanceDto[]> {
    const params = {
      eventId: id,
    };
    console.log("API call for Performance with the following params: ", params);
    console.log(this.performanceBaseUri);
    return this.httpClient.get<PerformanceDto[]>(
      `${this.performanceBaseUri}/search/events`,
      {
        params,
      }
    );
  }

  getPerformanceSeatingInformation(
    performanceId: number
  ): Observable<SeatInfoDto[]> {
    return this.httpClient.get<SeatInfoDto[]>(
      `${this.performanceBaseUri}/${performanceId}/seats`
    );
  }
}
