import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";
import { SearchArtistDto } from "../dtos/searchArtistDto";
import { HttpClient } from "@angular/common/http";

@Injectable({
  providedIn: "root",
})
export class artistSearchService {
  private orderBaseUri: string = this.globals.backendUri + "/search/artist";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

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
