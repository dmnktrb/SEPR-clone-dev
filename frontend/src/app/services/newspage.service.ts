import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { Newspaper } from '../dtos/newspaper';
import { Event } from '../dtos/event';

@Injectable({
  providedIn: 'root'
})
export class NewspaperService {

  private newspaperBaseUri: string = this.globals.backendUri + '/newspapers';

  constructor(private httpClient: HttpClient, private globals: Globals) { }

  /** Gets full Newspaper object */
  getNewspaperById(id: number): Observable<Newspaper> {
    return this.httpClient.get<Newspaper>(`${this.newspaperBaseUri}/${id}`);
  }

  /** Gets the id of a Newspaper */
  getId(id: number): Observable<number> {
    return this.httpClient.get<number>(`${this.newspaperBaseUri}/${id}/id`);
  }

  /** Gets the headline */
  getHeadline(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.newspaperBaseUri}/${id}/headline`);
  }

  /** Sets the headline */
  setHeadline(id: number, headline: string): Observable<void> {
    return this.httpClient.put<void>(`${this.newspaperBaseUri}/${id}/headline`, headline);
  }

  /** Gets the text */
  getText(id: number): Observable<string> {
    return this.httpClient.get<string>(`${this.newspaperBaseUri}/${id}/text`);
  }

  /** Sets the text */
  setText(id: number, text: string): Observable<void> {
    return this.httpClient.put<void>(`${this.newspaperBaseUri}/${id}/text`, text);
  }

  /** Gets the posting date */
  getPostingDate(id: number): Observable<Date> {
    return this.httpClient.get<Date>(`${this.newspaperBaseUri}/${id}/postingDate`);
  }

  /** Sets the posting date */
  setPostingDate(id: number, date: Date): Observable<void> {
    return this.httpClient.put<void>(`${this.newspaperBaseUri}/${id}/postingDate`, date);
  }

  /** Gets the list of linked events */
  getLinkedEvents(id: number): Observable<Event[]> {
    return this.httpClient.get<Event[]>(`${this.newspaperBaseUri}/${id}/linkedEvents`);
  }

  /** Sets the list of linked events */
  setLinkedEvents(id: number, events: Event[]): Observable<void> {
    return this.httpClient.put<void>(`${this.newspaperBaseUri}/${id}/linkedEvents`, events);
  }

  /** Gets the image blob */
  getImage(id: number): Observable<Blob> {
    return this.httpClient.get(`${this.newspaperBaseUri}/${id}/image`, { responseType: 'blob' });
  }

  /** Sets the image blob */
  setImage(id: number, image: Blob): Observable<void> {
    return this.httpClient.put<void>(
      `${this.newspaperBaseUri}/${id}/image`,
      image,
      { headers: { 'Content-Type': 'application/octet-stream' } }
    );
  }
}
