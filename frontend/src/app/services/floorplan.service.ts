import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { FloorplanListDto } from '../dtos/floorplanListDto';


@Injectable({
  providedIn: 'root'
})
export class FloorplanService {

  private floorplanBaseUri: string = this.globals.backendUri + '/floorplans';

  constructor(private httpClient: HttpClient, private globals: Globals) { }

  /**
   * Gets seats (array of CategoryEnum) for a floorplan
   */
  getSeats(id: number): Observable<string[]> {
    return this.httpClient.get<string[]>(`${this.floorplanBaseUri}/${id}/seats`);
  }

  /**
   * Sets seats (array of CategoryEnum) for a floorplan
   */
  setSeats(id: number, seats: string[]): Observable<void> {
    return this.httpClient.put<void>(`${this.floorplanBaseUri}/${id}/seats`, seats);
  }

  /**
   * Gets location name for a floorplan
   */
  getLocationName(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.floorplanBaseUri}/${id}/locationName`);
  }

  /**
   * Sets location name for a floorplan
   */
  setLocationName(id: number, locationName: string): Observable<void> {
    return this.httpClient.put<void>(`${this.floorplanBaseUri}/${id}/locationName`, locationName);
  }

  /**
    * Loads all floorplans from the backend.
  */
  getAllFloorplans() {
    return this.httpClient.get<FloorplanListDto[]>(this.floorplanBaseUri);  
  }
}
