import {AfterViewInit, Component, OnDestroy} from "@angular/core";
import { SearchbarArtistComponent } from "./searchbar-artist/searchbar-artist.component";
import { SearchbarDateTimeComponent } from "./searchbar-date-time/searchbar-date-time.component";
import { SearchbarLocationComponent } from "./searchbar-location/searchbar-location.component";
import { SearchbarEventsComponent } from "./searchbar-events/searchbar-events.component";
import { NgFor, NgClass, NgIf } from "@angular/common";
import { PerformanceDto } from "src/app/dtos/performanceDto";
import { SearchArtistDto } from "src/app/dtos/artist";
import { Router } from "@angular/router";
import { ViewChild } from "@angular/core";
import { ActivatedRoute } from "@angular/router";
import { OnInit } from "@angular/core";
import { SearchVenueDto } from "src/app/dtos/venueDto";
import { RouterLink } from "@angular/router";
import { EventInfoDto } from "src/app/dtos/events";
import { EventService } from "src/app/services/event.service";
import { CommonModule } from "@angular/common";
import { artistSearchService } from "../../../../services/artistsSearch.service";
import { PerformanceService } from "../../../../services/performance.service";
import { ChangeDetectorRef } from "@angular/core";
import { Subscription } from "rxjs";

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
export class SearchbarComponent implements OnInit, OnDestroy, AfterViewInit {

  /**
   * Constructor that injects necessary services.
   *
   * @param router Router for navigation
   * @param artistsService artistSearchService for artist related queries.
   * @param performanceService PerformanceService for performance related queries.
   * @param eve EventService for event related queries.
   * @param route ActivatedRoute for route parameters.
   * @param cdr ChangeDetectorRef to detect changes.
   */
  constructor(
    private router: Router,
    private artistsService: artistSearchService,
    private performanceService: PerformanceService,
    private eve: EventService,
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef
  ) {}

  /**
   * Reference to the SearchbarArtistComponent.
   */
  @ViewChild("searchArtistRef")
  searchbarArtistComponent?: SearchbarArtistComponent;

  /**
   * Reference to the searchbarEventComponent.
   */
  @ViewChild("searchEventRef")
  searchbarEventComponent?: SearchbarEventsComponent;

  /**
   * Reference to the searchbarDateTimeComponent.
   */
  @ViewChild("searchDateTimeRef")
  searchbarDateTimeComponent?: SearchbarDateTimeComponent;

  /**
   * Reference to the searchbarLocationComponent.
   */
  @ViewChild("searchLocationRef")
  searchbarLocationComponent?: SearchbarLocationComponent;

  /**
   * Flag to determine whether to show performances/events.
   */
  showPerformances = false;
  showEvents = false;

  /**
   * List of filter buttons for various search categories
   */
  buttonsFilter = [
    { name: "Events", clicked: true },
    { name: "Artist", clicked: false },
    { name: "Date/Time", clicked: false },
    { name: "Venue", clicked: false },
  ];

  /**
   * The index of the currently selected filter button.
   */
  currentIndex = 0;

  /**
   * Flag to track if it's the initial click on the filter button.
   */
  initialClick = false;

  /**
   * The search term used for filtering search results.
   */
  searchTerm: string = "Explore Events";

  /**
   * List of performances to be displayed based on search filters.
   */
  performances: PerformanceDto[] | null = [];

  /**
   * List of events to be displayed based on search filters.
   */
  events: EventInfoDto[] | null = [];

  currentChoosenEvent: EventInfoDto | null = null;
  choosenPerformance: PerformanceDto | null = null;
  showOverview: boolean = false;

  /**
   * List of artists for search results.
   */
  artists: SearchArtistDto[] | null = [];

  /**
   * List of artist attributes for filtering.
   */
  artistsAttributes: string[] = ["Firstname", "Lastname", "Artistname"];

  /**
   * List of venues for search results.
   */
  venues: SearchVenueDto[] | null = [];

  /**
   * List of venue attributes for filtering.
   */
  venuesAttributes: string[] = [
    "Venuename",
    "Street",
    "Location",
    "Country",
    "PLZ",
  ];

  private queryParamsSub?: Subscription;

  /**
   * Lifecycle hook called once after the component’s data-bound properties are initialized.
   * Subscribes to the router’s query parameters to check if an id parameter is present.
   * If id is found, sets various view flags and triggers loading of performances for that event.
   */
  ngOnInit() {
    this.queryParamsSub = this.route.queryParams.subscribe((params) => {
      const eventIdParam = params["id"];
      const eventId = eventIdParam ? Number(eventIdParam) : null;

      if (eventId !== null) {
        console.log("Hallo2");
        this.showPerformances = true;
        this.showEvents = false;
        this.showOverview = true;
        this.initialClick = true;

        this.showPerformancesOfEvent(eventId);
      }
    });
  }

  /**
   * Lifecycle hook called after Angular has fully initialized the component’s view.
   * Checks snapshot of query parameters for an event flag. If found, sets up the searchbar with provided title/type and performs a general search.
   */
  ngAfterViewInit() {
    const params = this.route.snapshot.queryParams;
    const searchForEvent = params["event"];

    if (searchForEvent) {
      setTimeout(() => {
        const title = params["title"];
        const type = params["type"];

        let searchForEventDto = {
          title: title,
          duration: null,
          type: type,
          content: "",
        };
        this.searchbarEventComponent.setEventData(searchForEventDto);

        this.onSearchGeneral();
      });
    }
  }

  /**
   * Lifecycle hook, runs upon destruction.
   */
  ngOnDestroy() {
    this.queryParamsSub?.unsubscribe();
  }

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
      this.searchTerm = "Explore Events";
    } else if (index === 1) {
      this.searchTerm = "Discover Artists";
    } else if (index === 2) {
      this.searchTerm = "Pick a Date";
    } else if (index === 3) {
      this.searchTerm = "Find Venues";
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

      const artistFilter: SearchArtistDto = {
        firstname: this.searchbarArtistComponent?.artist.firstname ?? "",
        lastname: this.searchbarArtistComponent?.artist.lastname ?? "",
        artistname: this.searchbarArtistComponent?.artist.artistname ?? "",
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
            if (performances.length > 0) {
              this.choosenPerformance = performances[0];

              this.eve
                .getEventByPerformanceId(performances[0].performanceId)
                .subscribe({
                  next: (event) => {
                    this.currentChoosenEvent = event;
                  },
                  error: (err) => {
                    console.error("Event search by performance failed", err);
                  },
                });
            }
          },
          error: (err) => {
            console.error("Events search failed", err);
          },
        });

        this.showPerformances = true;
        this.showOverview = true;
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
    console.log("Venue clicked with ID:", id);
    this.showPerformances = true;
    this.showOverview = true;

    this.performances = [];

    this.searchbarLocationComponent.searchByLocation(id).subscribe({
      next: (performances) => {
        this.performances = performances;
        if (performances.length > 0) {
          this.choosenPerformance = performances[0];

          console.log(performances[0].id);
          this.eve.getEventByPerformanceId(performances[0].id).subscribe({
            next: (event) => {
              this.currentChoosenEvent = event;
            },
            error: (err) => {
              console.error("Event search by performance failed", err);
            },
          });
        }
      },
      error: (err) => {
        console.error("Artist search failed", err);
      },
    });
  }

  /**
   * This method is called when the user clicks on an event to show its performances.
   *
   * @param id the id of the event being selected.
   * @param event information about the event.
   */
  showPerformancesOfEvent(id: number, event?: EventInfoDto) {
    this.showEvents = false;
    this.showPerformances = true;
    this.showOverview = true;

    this.performances = [];

    this.currentChoosenEvent = event;

    if (!event) {
      this.eve.getEventInfoDtoById(id).subscribe({
        next: (event) => {
          this.currentChoosenEvent = event;
        },
        error: (err) => {
          console.error("Event search by performance failed", err);
        },
      });
    }

    this.performanceService.getPerformancesOfEvent(id).subscribe({
      next: (performances) => {
        this.performances = performances;
        if (performances.length > 0) {
          this.choosenPerformance = performances[0];
        }
      },
      error: (err) => {
        console.error("Artist search failed", err);
      },
    });
  }

  /**
   * Used to choose a performance based on its id.
   *
   * @param performance information about the performance.
   * @param id the id of the performance chosen.
   */
  choosePerformance(performance: PerformanceDto, id: number) {
    this.choosenPerformance = performance;

    if (this.currentIndex === 2) {
      this.eve.getEventByPerformanceId(id).subscribe({
        next: (event) => {
          this.currentChoosenEvent = event;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error("Event search by performance failed", err);
        },
      });
    } else {
      this.eve.getEventByPerformanceId(performance.id).subscribe({
        next: (event) => {
          this.currentChoosenEvent = event;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error("Event search by performance failed", err);
        },
      });
    }
  }

  /**
   * Method used to scroll to the top of the page.
   */
  scrollToFilterStart(): void {
    setTimeout(() => {
      window.scrollTo(0, window.innerHeight);
    }, 50);
  }

  /**
   * Method to get the duration of an event based on start and end date.
   *
   * @param startDate start date of the performance.
   * @param endDate end date of the performance.
   */
  getDuration(startDate: any, endDate: any): string {
    if (!startDate || !endDate) return "No Information";

    const start = new Date(startDate);
    const end = new Date(endDate);

    if (isNaN(start.getTime()) || isNaN(end.getTime()))
      return "Invalid data";

    const durationMs = end.getTime() - start.getTime();
    const durationMinutes = Math.floor(durationMs / (1000 * 60));
    const hours = Math.floor(durationMinutes / 60);
    const minutes = durationMinutes % 60;

    return `${hours}h ${minutes}min`;
  }

  /**
   * Used to switch between filters for searching.
   */
  switchToFilter() {
    this.showOverview = false;
    this.showPerformances = false;
    this.showEvents = false;
    this.initialClick = false;
    this.events = [];
    this.performances = [];
    this.artists = [];
    this.venues = [];
    this.currentChoosenEvent = null;
    this.choosenPerformance = null;
    this.searchbarArtistComponent?.reset();
    this.searchbarEventComponent?.reset();
    this.searchbarDateTimeComponent?.reset();
    this.searchbarLocationComponent?.reset();
  }
}
