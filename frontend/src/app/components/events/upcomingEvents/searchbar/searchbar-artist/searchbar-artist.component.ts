import { Component, EventEmitter, Output } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { SearchArtistDto } from "src/app/dtos/artist";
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

  /**
   * Triggers an API search for artists based on input fields.
   */
  search() {
    return this.service.getArtistsBySearch(this.artist);
  }

  /**
   * Searches for events associated with a given artist ID.
   */
  searchEventsByArtist(id: number) {
    return this.service.getEventsByArtist(id);
  }

  /**
   * Clears the input field for artist name.
   */
  onFocusInputArtistname() {
    this.artist.artistname = "";
  }

  /**
   * Clears the input field for first name.
   */
  onFocusInputFirstname() {
    this.artist.firstname = "";
  }

  /**
   * Clears the input field for last name.
   */
  onFocusInputLastname() {
    this.artist.lastname = "";
  }

  /**
   * Resets the search parameters for a new search.
   */
  reset() {
    this.artist = {
      firstname: "",
      lastname: "",
      artistname: "",
    };
  }
}
