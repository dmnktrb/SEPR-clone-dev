import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { SearchVenueDto } from '../dtos/searchVenueDto';


@Injectable({
  providedIn: 'root'
})
export class VenueService {

  private venueBaseURI: string = this.globals.backendUri + '/venue';

  constructor(private httpClient: HttpClient, private globals: Globals) { }

  /**
   * Gets seats (array of CategoryEnum) for a floorplan
   */
  getSeats(id: number): Observable<string[]> {
    return this.httpClient.get<string[]>(`${this.venueBaseURI}/${id}/seats`);
  }

  /**
   * Sets seats (array of CategoryEnum) for a floorplan
   */
  setSeats(id: number, seats: string[]): Observable<void> {
    return this.httpClient.put<void>(`${this.venueBaseURI}/${id}/seats`, seats);
  }

  /**
   * Gets location name for a floorplan
   */
  getLocationName(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.venueBaseURI}/${id}/locationName`);
  }

  /**
   * Sets location name for a floorplan
   */
  setLocationName(id: number, locationName: string): Observable<void> {
    return this.httpClient.put<void>(`${this.venueBaseURI}/${id}/locationName`, locationName);
  }

  /**
   *  Gets venues based on venue search criteria
   * @param searchVenueDto The DTO containing the search criteria for venues
   * @returns   An observable containing an array of venues
   */
  getVenuesBySearch(searchVenueDto: any): Observable<SearchVenueDto[]> {
    const params = {
      name: searchVenueDto.name,
      street: searchVenueDto.street,
      city: searchVenueDto.city,
      country: searchVenueDto.country,
      zipCode: searchVenueDto.zipCode,
    };

    console.log("API call for venue with the following params: ", params);
    return this.httpClient.get<SearchVenueDto[]>(
      `${this.venueBaseURI}/search`,
      {
        params,
      }
    );
  }
}
