import { Component, EventEmitter, Output } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { SearchArtistDto } from "src/app/dtos/searchArtistDto";
import { NgIf } from "@angular/common";
import { AutoCompleteModule } from "primeng/autocomplete";
import { Router } from "@angular/router";
import { EventService } from "src/app/services/event.service";
@Component({
  selector: "app-searchbar-artist",
  imports: [FormsModule, AutoCompleteModule],
  templateUrl: "./searchbar-artist.component.html",
  styleUrl: "./searchbar-artist.component.css",
})
export class SearchbarArtistComponent {
  /**
   * Model representing an artist.
   * Includes first name, last name, and stage name.
   */
  artist: SearchArtistDto = {
    firstname: "",
    lastname: "",
    artistname: "",
  };

  /**
   * Constructor to inject Angular Router and the EventService.
   *
   * @param router - Used for navigation and updating query parameters.
   * @param service - Service to fetch artists and events via API calls.
   */
  constructor(private router: Router, private service: EventService) {}

  //Triggers an API search for artists based on input fields.
  search() {
    /*this.router.navigate([], {
      queryParams: {
        searchEvents: false,
        searchFilter: "artist",
        firstname: this.artist.firstname,
        lastname: this.artist.lastname,
        artistname: this.artist.artistname,
      },
      queryParamsHandling: "merge",
    });*/

    return this.service.getArtistsBySearch(this.artist);
  }

  //Searches for events associated with a given artist ID.
  searchEventsByArtist(id: number) {
    /*this.router.navigate([], {
      queryParams: {
        searchEvents: true,
        searchFilter: "events",
        firstname: this.artist.firstname,
        lastname: this.artist.lastname,
        artistname: this.artist.artistname,
      },
      queryParamsHandling: "merge",
    });*/
    return this.service.getEventsByArtist(id);
  }

  //clears the input field for artist name.
  onFocusInputArtistname() {
    this.artist.artistname = "";
  }

  //clears the input field for firstm name.
  onFocusInputFirstname() {
    this.artist.firstname = "";
  }

  //clears the input field for last name.
  onFocusInputLastname() {
    this.artist.lastname = "";
  }

  reset() {
    this.artist = {
      firstname: "",
      lastname: "",
      artistname: "",
    };
  }
}
