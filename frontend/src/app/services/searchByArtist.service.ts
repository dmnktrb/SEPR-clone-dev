import {Injectable} from "@angular/core";
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { HttpParams } from '@angular/common/http';


export interface ArtistSearchParams {
  firstName?: string;
  lastName?: string;
  bandName?: string;
  stageName?: string;
}

@Injectable({
  providedIn: 'root'
})
export class searchByArtistsService{

  private searchByArtistsBaseUri: string = this.globals.backendUri + '/search/artist';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
   * Searches for events by filtering artists based on provided criteria.
   * Supports searching by first name, last name, band name, or stage name.
   *
   * @param params Object containing artist search parameters.
   * @returns Observable emitting an array of matched events.
   */
  fetchEventsBySearchingByArtists(params: ArtistSearchParams): Observable<any[]> {
    let httpParams = new HttpParams();

    if (params.firstName) {
      httpParams = httpParams.set('firstName', params.firstName);
    }
    if (params.lastName) {
      httpParams = httpParams.set('lastName', params.lastName);
    }
    if (params.bandName) {
      httpParams = httpParams.set('bandName', params.bandName);
    }
    if (params.stageName) {
      httpParams = httpParams.set('stageName', params.stageName);
    }

    return this.httpClient.get<any[]>(this.searchByArtistsBaseUri, { params: httpParams });
  }


}
