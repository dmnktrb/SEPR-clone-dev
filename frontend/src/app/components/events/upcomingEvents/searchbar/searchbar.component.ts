import { Component } from "@angular/core";
import { SearchbarArtistComponent } from "./searchbar-artist/searchbar-artist.component";
import { SearchbarDateTimeComponent } from "./searchbar-date-time/searchbar-date-time.component";
import { SearchbarLocationComponent } from "./searchbar-location/searchbar-location.component";
import { SearchbarEventsComponent } from "./searchbar-events/searchbar-events.component";
import { NgFor, NgClass, NgIf } from "@angular/common";
import {mapSimpleToPerformance, PerformanceDto} from "src/app/dtos/performanceDto";
import { SearchArtistDto } from "src/app/dtos/searchArtistDto";
import { Router } from "@angular/router";
import { ViewChild } from "@angular/core";
import { ActivatedRoute } from "@angular/router";
import { OnInit } from "@angular/core";
import { SearchVenueDto } from "src/app/dtos/searchVenueDto";
import { RouterLink } from "@angular/router";
import { EventDto } from "src/app/dtos/eventDto";
import { EventService } from "src/app/services/event.service";
import { CommonModule } from "@angular/common";
import {artistSearchService} from "../../../../services/artistsSearch.service";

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
  constructor(private router: Router, private service: EventService, private artistsService: artistSearchService) {}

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
  performances: PerformanceDto[] | null = null;

  // List of events to be displayed based on search filters.
  events: EventDto[] | null = null;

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

    if (this.currentIndex === 0) {
      if (
        this.searchbarEventComponent.isTypeValid() &&
        this.searchbarEventComponent.isDurationValid()
      ) {
        this.events = [
          {
            id: 0,
            title: "Jazz Nights",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Elbphilharmonie, Hamburg",
            stageName: "Großer Saal",
          },
          {
            id: 1,
            title: "Theaterstück: Faust",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Staatstheater Stuttgart",
            stageName: "Hauptbühne",
          },
          {
            id: 2,
            title: "Electronic Beats Festival",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Berghain, Berlin",
            stageName: "Main Floor",
          },
          {
            id: 3,
            title: "Open Air Kino",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Volkspark Friedrichshain, Berlin",
            stageName: "Leinwand 1",
          },
          {
            id: 4,
            title: "Rock am Rhein",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Rheinufer, Düsseldorf",
            stageName: "Outdoor Stage",
          },
          {
            id: 5,
            title: "Kinderoper Hänsel und Gretel",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Oper Köln",
            stageName: "Kinderbühne",
          },
          {
            id: 6,
            title: "Jazz Nights",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Elbphilharmonie, Hamburg",
            stageName: "Großer Saal",
          },
          {
            id: 7,
            title: "Theaterstück: Faust",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Staatstheater Stuttgart",
            stageName: "Hauptbühne",
          },
          {
            id: 8,
            title: "Electronic Beats Festival",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Berghain, Berlin",
            stageName: "Main Floor",
          },
          {
            id: 9,
            title: "Open Air Kino",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Volkspark Friedrichshain, Berlin",
            stageName: "Leinwand 1",
          },
          {
            id: 10,
            title: "Rock am Rhein",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Rheinufer, Düsseldorf",
            stageName: "Outdoor Stage",
          },
          {
            id: 11,
            title: "Kinderoper Hänsel und Gretel",
            beginDate: new Date("2025-07-12T19:00:00"),
            endDate: new Date("2025-07-12T22:00:00"),
            venue: "Oper Köln",
            stageName: "Kinderbühne",
          },
        ];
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
      this.artists = [
        { id: 0, firstname: "Adele", lastname: "Adkins", artistname: "Adele" },
        {
          id: 1,
          firstname: "Shawn",
          lastname: "Mendes",
          artistname: "Shawn Mendes",
        },
        {
          id: 2,
          firstname: "Billie",
          lastname: "Eilish",
          artistname: "Billie Eilish",
        },
        {
          id: 3,
          firstname: "Taylor",
          lastname: "Swift",
          artistname: "Taylor Swift",
        },
        {
          id: 4,
          firstname: "Ed",
          lastname: "Sheeran",
          artistname: "Ed Sheeran",
        },
        {
          id: 5,
          firstname: "Beyoncé",
          lastname: "Knowles",
          artistname: "Beyoncé",
        },
        {
          id: 6,
          firstname: "Bruno",
          lastname: "Mars",
          artistname: "Bruno Mars",
        },
        {
          id: 7,
          firstname: "Olivia",
          lastname: "Rodrigo",
          artistname: "Olivia Rodrigo",
        },
      ];

      const artistFilter: SearchArtistDto = {
        firstname: this.searchbarArtistComponent?.artist.firstname ?? '',
        lastname: this.searchbarArtistComponent?.artist.lastname ?? '',
        artistname: this.searchbarArtistComponent?.artist.artistname ?? ''
      };

      this.artistsService.getMatchingArtists(artistFilter).subscribe({
        next: (artists) => {
          this.artists = artists;
        },
        error: (err) => {
          console.error("Artist search failed", err);
        },
      });
      this.searchbarArtistComponent.search().subscribe({
        next: (artists) => {
          this.artists = artists;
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
        this.performances = [
          {
            title: "Rock3 am Ring",
            date: new Date("2025-06-15T20:30:00"),
            venue: "Nürburgring",
            stageName: "Main Stage",
          },
          {
            title: "Rock3 am Ring",
            date: new Date("2025-06-15T20:30:00"),
            venue: "Nürburgring",
            stageName: "Main Stage",
          },
          {
            title: "Rock3 am Ring",
            date: new Date("2025-06-15T20:30:00"),
            venue: "Nürburgring",
            stageName: "Main Stage",
          },
        ];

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
      this.venues = [
        {
          name: "Location Name",
          street: "Main Street 1",
          city: "Berlin",
          country: "Germany",
          zipCode: "10115",
        },
        {
          name: "Kulturbrauerei",
          street: "Schönhauser Allee 36",
          city: "Berlin",
          country: "Germany",
          zipCode: "10435",
        },
        {
          name: "Elbphilharmonie",
          street: "Platz der Deutschen Einheit 1",
          city: "Hamburg",
          country: "Germany",
          zipCode: "20457",
        },
      ];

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
    this.events = [
      {
        id: 0,
        title: "Rock am Ring",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Nürburgring",
        stageName: "Main Stage",
      },
      {
        id: 1,
        title: "Jazz Nights",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Berlin Philharmonie",
        stageName: "Blue Lounge",
      },
      {
        id: 2,
        title: "Classical Evening",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Elbphilharmonie Hamburg",
        stageName: "Großer Saal",
      },
      {
        id: 3,
        title: "Summer Festival",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Tempelhofer Feld",
        stageName: "Open Air Stage",
      },
      {
        id: 4,
        title: "Techno Parade",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Berghain Berlin",
        stageName: "Main Floor",
      },
      {
        id: 5,
        title: "Opera Gala",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Staatsoper Wien",
        stageName: "Hauptbühne",
      },
      {
        id: 6,
        title: "Indie Vibes",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Columbiahalle Berlin",
        stageName: "Stage B",
      },
      {
        id: 7,
        title: "Hip-Hop Jam",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Lanxess Arena Köln",
        stageName: "Urban Stage",
      },
      {
        id: 8,
        title: "Folk Open Air",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Donauinsel Wien",
        stageName: "Grüne Bühne",
      },
      {
        id: 9,
        title: "Metal Mania",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Wacken",
        stageName: "Inferno Stage",
      },
      {
        id: 10,
        title: "Electronic Beats",
        beginDate: new Date("2025-07-12T19:00:00"),
        endDate: new Date("2025-07-12T22:00:00"),
        venue: "Bootshaus Köln",
        stageName: "Basement",
      },
    ];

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
    this.performances = [
      {
        performanceId: 0,
        title: "Performance of Rock4 am Ring",
        date: new Date("2025-06-15T20:30:00"),
        venue: "Nürburgring",
        stageName: "Main Stage",
      },
      {
        performanceId: 1,
        title: "Performance of Rock4 am Ring",
        date: new Date("2025-06-15T20:30:00"),
        venue: "Nürburgring",
        stageName: "Main Stage",
      },
      {
        performanceId: 2,
        title: "Performance of Rock4 am Ring",
        date: new Date("2025-06-15T20:30:00"),
        venue: "Nürburgring",
        stageName: "Main Stage",
      },
    ];
    this.searchbarLocationComponent.searchByLocation(id).subscribe({
      next: (performances) => {
        this.performances = [];
        performances.forEach((simplePerformance) => {
          const performance: PerformanceDto = mapSimpleToPerformance(simplePerformance)
          this.performances.push(performance);  // PerformanceDto zur performances-Liste hinzufügen
        });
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

    this.performances = [
      {
        performanceId: 0,
        title: "Performance of Jazzz Nights",
        date: new Date("2025-06-15T20:30:00"),
        venue: "Nürburgring",
        stageName: "Main Stage",
      },
      {
        performanceId: 1,
        title: "Performance of Jazzz Nights",
        date: new Date("2025-07-10T19:00:00"),
        venue: "Berlin Philharmonie",
        stageName: "Blue Lounge",
      },
    ];

    this.service.getPerformancesOfEvent(id).subscribe({
      next: (performances) => {
        this.performances = performances;
      },
      error: (err) => {
        console.error("Artist search failed", err);
      },
    });
  }
}
