import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable, tap } from "rxjs";
import { Globals } from "../global/globals";
import { PerformanceDto } from "../dtos/performanceDto";
import {SeatInfoDto} from "../dtos/SeatDto";
import { PerformanceSeatingSelectionInfoDto } from "../dtos/SeatDto";


@Injectable({
  providedIn: "root",
})
export class PerformanceService {
  private performanceBaseUri: string = this.globals.backendUri + "/performance";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /**
   * Returns the performances assosiated with a speciifc venue.
   * @param id the id of the venue selected.
   */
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

  /**
   * Retrieves the list of performances for a given event.
   *
   * @param id The ID of the event.
   * @returns Observable emitting an array of PerformanceDto for the event.
   */
  getPerformancesOfEvent(id: number): Observable<PerformanceDto[]> {
    const params = {
      eventId: id,
    };
    return this.httpClient.get<PerformanceDto[]>(
      `${this.performanceBaseUri}/search/events`,
      {
        params,
      }
    );
  }

  /**
   * Retrieves detailed seating information for a specific performance.
   * This includes seat availability, categories, and layout.
   *
   * @param performanceId The ID of the performance.
   * @returns Observable emitting an array of SeatInfoDto for the seating layout.
   */
  getPerformanceSeatingInformation(
    performanceId: number
  ): Observable<SeatInfoDto[]> {
    return this.httpClient.get<SeatInfoDto[]>(
      `${this.performanceBaseUri}/${performanceId}/seats`
    );
  }

  /**
   * Retrieves seat selection metadata for a specific performance.
   * This typically includes pricing and seat type categorization.
   *
   * @param performanceId The ID of the performance.
   * @returns Observable emitting PerformanceSeatingSelectionInfoDto with seat details.
   */
  getPerformanceSeatingSelectionInformation(
    performanceId: number
  ): Observable<PerformanceSeatingSelectionInfoDto> {
    return this.httpClient.get<PerformanceSeatingSelectionInfoDto>(
      `${this.performanceBaseUri}/${performanceId}/seatinfo`
    );
  }
}
