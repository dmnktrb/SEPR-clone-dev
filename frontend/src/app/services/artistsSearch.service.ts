import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";
import { SearchArtistDto } from "../dtos/artist";
import { HttpClient } from "@angular/common/http";

@Injectable({
  providedIn: "root",
})
export class artistSearchService {
  private orderBaseUri: string = this.globals.backendUri + "/search/artist";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  /**
   * Returns a List of Artists matching the search parameters.
   * @param filter the input of the search.
   */
  getMatchingArtists(filter: SearchArtistDto): Observable<SearchArtistDto[]> {
    const params = {
      firstname: filter.firstname ?? "",
      lastname: filter.lastname ?? "",
      artistname: filter.artistname ?? "",
    };

    return this.httpClient.get<SearchArtistDto[]>(`${this.orderBaseUri}/all`, {
      params,
    });
  }
}
