import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import {Events} from "../dtos/events";

@Injectable({
  providedIn: 'root'
})
export class EventService {

  private eventBaseUri: string = this.globals.backendUri + '/event';

  constructor(private httpClient: HttpClient, private globals: Globals) { }

  getAllEventsInFuture():Observable<Events[]>{
    return this.httpClient.get<Events[]>(`${this.eventBaseUri}/all`);
  }

  /**
   * Gets full event by id
   */
  getEventById(id: number): Observable<Event> {
    return this.httpClient.get<Event>(`${this.eventBaseUri}/${id}`);
  }

  /**
   * Gets the name of an event
   */
  getName(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.eventBaseUri}/${id}/name`);
  }

  /**
   * Sets the name of an event
   */
  setName(id: number, name: string): Observable<void> {
    return this.httpClient.put<void>(`${this.eventBaseUri}/${id}/name`, name);
  }

  /**
   * Gets the date of an event
   */
  getDate(id: number): Observable<Date> {
    return this.httpClient.get<Date>(`${this.eventBaseUri}/${id}/date`);
  }

  /**
   * Sets the date of an event
   */
  setDate(id: number, date: Date): Observable<void> {
    return this.httpClient.put<void>(`${this.eventBaseUri}/${id}/date`, date);
  }

  /**
   * Gets the artist of an event
   */
  getArtist(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.eventBaseUri}/${id}/artist`);
  }

  /**
   * Sets the artist of an event
   */
  setArtist(id: number, artist: string): Observable<void> {
    return this.httpClient.put<void>(`${this.eventBaseUri}/${id}/artist`, artist);
  }

  /**
   * Gets the category of an event
   */
  getCategory(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.eventBaseUri}/${id}/category`);
  }

  /**
   * Sets the category of an event
   */
  setCategory(id: number, category: string): Observable<void> {
    return this.httpClient.put<void>(`${this.eventBaseUri}/${id}/category`, category);
  }

  /**
   * Gets the description of an event
   */
  getDescription(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.eventBaseUri}/${id}/description`);
  }

  /**
   * Sets the description of an event
   */
  setDescription(id: number, description: string): Observable<void> {
    return this.httpClient.put<void>(`${this.eventBaseUri}/${id}/description`, description);
  }

  /**
   * Gets the floorplan of an event
   */
  getFloorplan(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.eventBaseUri}/${id}/floorplan`);
  }

  /**
   * Sets the floorplan of an event
   */
  setFloorplan(id: number, floorplan: number): Observable<void> {
    return this.httpClient.put<void>(`${this.eventBaseUri}/${id}/floorplan`, floorplan);
  }


}
