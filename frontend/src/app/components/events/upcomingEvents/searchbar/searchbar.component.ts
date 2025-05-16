import { Component } from "@angular/core";
import { SearchbarArtistComponent } from "./searchbar-artist/searchbar-artist.component";
import { SearchbarDateTimeComponent } from "./searchbar-date-time/searchbar-date-time.component";
import { SearchbarLocationComponent } from "./searchbar-location/searchbar-location.component";
import { SearchbarEventsComponent } from "./searchbar-events/searchbar-events.component";
import { NgFor, NgClass, NgIf } from "@angular/common";
import {mapSimpleToPerformance, PerformanceDto, SimplePerformanceDto} from "src/app/dtos/performanceDto";
import { SearchArtistDto } from "src/app/dtos/searchArtistDto";
import { Router } from "@angular/router";
import { ViewChild } from "@angular/core";
import { ActivatedRoute } from "@angular/router";
import { OnInit } from "@angular/core";
import { SearchVenueDto } from "src/app/dtos/searchVenueDto";
import { RouterLink } from "@angular/router";
import { EventDto, EventInfoDto } from "src/app/dtos/eventDto";
import { EventService } from "src/app/services/event.service";
import { CommonModule } from "@angular/common";
import {artistSearchService} from "../../../../services/artistsSearch.service";
import {PerformanceService} from "../../../../services/performance.service";

@Component({
  selector: "app-searchbar",
  standalone: true,
  imports: [
    SearchbarArtistComponent,
    SearchbarDateTimeComponent,
    SearchbarLocationComponent,
    SearchbarEventsComponent,
    CommonModule,
    NgFor,
    NgClass,
    NgIf,
    RouterLink,
  ],
  templateUrl: "./searchbar.component.html",
  styleUrls: ["./searchbar.component.css"],
})
export class SearchbarComponent {
  //Constructor that injects necessary services.
  constructor(private router: Router, private service: EventService, private artistsService: artistSearchService, private performanceService : PerformanceService) {}

  //Reference to the SearchbarArtistComponent.
  @ViewChild("searchArtistRef")
  searchbarArtistComponent?: SearchbarArtistComponent;

  //Reference to the searchbarEventComponent.
  @ViewChild("searchEventRef")
  searchbarEventComponent?: SearchbarEventsComponent;

  //Reference to the searchbarDateTimeComponent.
  @ViewChild("searchDateTimeRef")
  searchbarDateTimeComponent?: SearchbarDateTimeComponent;

  //Reference to the searchbarLocationComponent.
  @ViewChild("searchLocationRef")
  searchbarLocationComponent?: SearchbarLocationComponent;

  //Flag to determine whether to show performances/events.
  showPerformances = false;
  showEvents = false;

  //list of filter buttons for various search categories
  buttonsFilter = [
    { name: "Events", clicked: true },
    { name: "Artist", clicked: false },
    { name: "Date/Time", clicked: false },
    { name: "Venue", clicked: false },
  ];
  //The index of the currently selected filter button.
  currentIndex = 0;

  // Flag to track if it's the initial click on the filter button.
  initialClick = false;

  //The search term used for filtering search results.
  searchTerm: string = "Eventssearch";

  //List of performances to be displayed based on search filters.
  performances: SimplePerformanceDto[] | null = null;

  // List of events to be displayed based on search filters.
  events: EventInfoDto[] | null = null;

  //List of artists for search results.
  artists: SearchArtistDto[] | null = null;

  //List of artist attributes for filtering.
  artistsAttributes: string[] = ["Firstname", "Lastname", "Artistname"];

  // List of venues for search results.
  venues: SearchVenueDto[] | null = null;

  //List of venue attributes for filtering.
  venuesAttributes: string[] = [
    "Venuename",
    "Street",
    "Location",
    "Country",
    "PLZ",
  ];

  /**
   * Toggles the filter buttons and updates the active search category.
   * @param index - The index of the selected filter button.
   */
  toggleButton(index: number) {
    this.initialClick = false;
    this.currentIndex = index;
    this.showPerformances = false;
    this.showEvents = false;
    this.buttonsFilter.forEach((button, i) => {
      button.clicked = i === index;
    });

    this.router.navigate([], {
      queryParams: {},
      queryParamsHandling: "",
    });

    if (index === 0) {
      this.searchTerm = "Eventssearch";
    } else if (index === 1) {
      this.searchTerm = "Artistsearch";
    } else if (index === 2) {
      this.searchTerm = "Date/Timesearch";
    } else if (index === 3) {
      this.searchTerm = "Locationsearch";
    }
  }

  /**
   * Executes the general search logic based on the selected filter.
   */
  onSearchGeneral() {
    this.initialClick = true;
    this.showEvents = false;
    this.showPerformances = false;

    if (this.currentIndex === 0) {
      if (
        this.searchbarEventComponent.isTypeValid() &&
        this.searchbarEventComponent.isDurationValid()
      ) {
        this.events = [];
        this.searchbarEventComponent.searchEvents().subscribe({
          next: (events) => {
            this.events = events;
          },
          error: (err) => {
            console.error("Events search failed", err);
          },
        });
        this.showEvents = true;
      }
    } else if (this.currentIndex === 1) {
      this.artists = [];
      this.artists = [];

      const artistFilter: SearchArtistDto = {
        firstname: this.searchbarArtistComponent?.artist.firstname ?? '',
        lastname: this.searchbarArtistComponent?.artist.lastname ?? '',
        artistname: this.searchbarArtistComponent?.artist.artistname ?? ''
      };

      this.artistsService.getMatchingArtists(artistFilter).subscribe({
        next: (artists) => {
          this.artists = artists;
          this.artists = [...new Set(artists)];
        },
        error: (err) => {
          console.error("Artist search failed", err);
        },
      });

    } else if (this.currentIndex === 2) {
      if (
        this.searchbarDateTimeComponent.isHallValid() &&
        this.searchbarDateTimeComponent.isPriceValid()
      ) {
        this.performances = [];

        this.searchbarDateTimeComponent.searchPerformances().subscribe({
          next: (performances) => {
            this.performances = performances;
          },
          error: (err) => {
            console.error("Events search failed", err);
          },
        });

        this.showPerformances = true;
      }
    } else if (this.currentIndex === 3) {
      this.venues = [];
      this.searchbarLocationComponent.search().subscribe({
        next: (venues) => {
          this.venues = venues;
        },
        error: (err) => {
          console.error("Artist search failed", err);
        },
      });
    }
  }

  /**
   * Handles the click on an artist search result to display events.
   * @param id - The ID of the selected artist.
   */
  onArtistClick(id: number) {
    this.showEvents = true;
    this.showPerformances = false;
    this.events = [];

    this.searchbarArtistComponent.searchEventsByArtist(id).subscribe({
      next: (events) => {
        this.events = events;
      },
      error: (err) => {
        console.error("Artist search failed", err);
      },
    });
  }

  /**
   * Handles the click on an venue search result to display events.
   * @param id - The ID of the selected venue.
   */
  onVenueClick(id: number) {
    console.log('Venue clicked with ID:', id);
    this.showPerformances = true;
    this.performances = [];
    this.searchbarLocationComponent.searchByLocation(id).subscribe({
      next: (performances) => {
        this.performances = performances;
      },
      error: (err) => {
        console.error("Artist search failed", err);
      },
    });
  }

  //This method is called when the user clicks on an event to show its performances.
  showPerformancesOfEvent(id: number) {
    this.showEvents = false;
    this.showPerformances = true;

    this.performances = [];

    this.performanceService.getPerformancesOfEvent(id).subscribe({
      next: (performances) => {
        this.performances = performances;
      },
      error: (err) => {
        console.error("Artist search failed", err);
      },
    });
  }
}
