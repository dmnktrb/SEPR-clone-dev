import { Events } from "../dtos/events";
import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Globals } from "../global/globals";
import { map } from "rxjs/operators";
import { EventInfoDto } from "../dtos/eventDto";

@Injectable({
  providedIn: "root",
})
export class EventService {
  private eventBaseUri: string = this.globals.backendUri + "/events";

  constructor(private httpClient: HttpClient, private globals: Globals) {}

  getAllEventsInFuture(): Observable<Events[]> {
    return this.httpClient.get<Events[]>(`${this.eventBaseUri}/all`);
  }

  /**
   * Gets full event by id
   */
  getEventById(id: number): Observable<Event> {
    return this.httpClient.get<Event>(`${this.eventBaseUri}/${id}`);
  }

  /**
   * Gets full event by id
   */
  getEventInfoDtoById(id: number): Observable<EventInfoDto> {
    return this.httpClient.get<EventInfoDto>(
      `${this.eventBaseUri}/search/${id}`
    );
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
    return this.httpClient.put<void>(
      `${this.eventBaseUri}/${id}/artist`,
      artist
    );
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
    return this.httpClient.put<void>(
      `${this.eventBaseUri}/${id}/category`,
      category
    );
  }

  /**
   * Gets the description of an event
   */
  getDescription(id: number): Observable<string> {
    return this.httpClient.get<string>(
      `${this.eventBaseUri}/${id}/description`
    );
  }

  /**
   * Sets the description of an event
   */
  setDescription(id: number, description: string): Observable<void> {
    return this.httpClient.put<void>(
      `${this.eventBaseUri}/${id}/description`,
      description
    );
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
    return this.httpClient.put<void>(
      `${this.eventBaseUri}/${id}/floorplan`,
      floorplan
    );
  }

  /**
   * Gets the performances of an event based on the event ID
   * @param id The ID of the event
   * @returns An observable containing an array of performances
   */
  getPerformancesOfEvent(id: number): Observable<any[]> {
    const url = `${this.eventBaseUri}/upcoming/performances/${id}`;
    console.log("API call for performances of event with ID:", id);
    return this.httpClient.get<any[]>(url);
  }

  /**
   * Gets the events of an query that searches for events
   * @param searchEventDto The DTO containing the search criteria
   * @returns An observable containing an array of events
   */
  getEventsByEvent(searchEventDto: any): Observable<EventInfoDto[]> {
    if (searchEventDto.duration != null) {
      const params = {
        name: searchEventDto.title,
        type: searchEventDto.type,
        content: searchEventDto.content,
        duration: searchEventDto.duration,
      };
      console.log(
        "Api call for the events with the following params: ",
        params
      );
      return this.httpClient.get<EventInfoDto[]>(
        `${this.eventBaseUri}/upcoming/search/events`,
        {
          params,
        }
      );
    } else {
      const params = {
        name: searchEventDto.title,
        type: searchEventDto.type,
        content: searchEventDto.content,
      };
      console.log(
        "Api call for the events with the following params: ",
        params
      );
      return this.httpClient.get<EventInfoDto[]>(
        `${this.eventBaseUri}/upcoming/search/events`,
        {
          params,
        }
      );
    }
  }

  /**
   * Gets artists based on artist search criteria
   * @param artistDto The DTO containing the search criteria
   * @returns An observable containing an array of artists
   */
  getArtistsBySearch(artistDto: any): Observable<any[]> {
    const params = {
      firstname: artistDto.firstname,
      lastname: artistDto.lastname,
      artistname: artistDto.artistname,
    };

    console.log("API call for artists with the following params: ", params);
    return this.httpClient.get<any[]>(
      `${this.eventBaseUri}/upcoming/search/artists`,
      {
        params,
      }
    );
  }

  /**
   * Gets events based on artist ID
   * @param artistId The ID of the artist
   * @returns An observable containing an array of events that have this artist ID
   */
  getEventsByArtist(artistId: number): Observable<any[]> {
    console.log("API call for events by artist ID:", artistId);
    return this.httpClient.get<any[]>(
      `${this.eventBaseUri}/upcoming/search/artist/${artistId}`
    );
  }

  /**
   * Gets performances based on date search criteria
   * @param searchDateDto The DTO containing the search criteria
   * @returns An observable containing an array of performances
   */
  getPerformancesByDate(searchDateDto: any): Observable<any[]> {
    const params = {
      date: searchDateDto.date,
      price: searchDateDto.price,
      hall: searchDateDto.hall,
      title: searchDateDto.title,
    };

    console.log("Api call for the Date with the following params: ", params);
    return this.httpClient.get<any[]>(
      `${this.eventBaseUri}/upcoming/search/date`,
      {
        params,
      }
    );
  }

  /**
   * Gets events based on venue ID
   * @param venueId The ID of the venue
   * @returns An observable containing an array of events that have this venue ID
   */
  getEventsByVenue(venueId: number): Observable<any[]> {
    console.log("API call for events by venue ID:", venueId);
    return this.httpClient.get<any[]>(
      `${this.eventBaseUri}/upcoming/search/events/venue/${venueId}`
    );
  }

  /**
   *  Gets all countries from the REST Countries API
   * @returns An observable containing an array of all countries
   */
  getAllCountries(): Observable<string[]> {
    return this.httpClient
      .get<any[]>("https://restcountries.com/v3.1/all")
      .pipe(
        map((countries) =>
          countries
            .map((c) => c.name?.common)
            .filter((name) => !!name)
            .sort()
        )
      );
  }

  /**
   *  Gets the top 10 sold events by month
   * @returns An observable containing an array of all events of each category
   */
  getTop10EventsByMonth(
    selectedMonth: string,
    selectedCategory: string
  ): Observable<any[]> {
    console.log(
      "API call for top 10 events by month " +
        selectedMonth +
        " and category " +
        selectedCategory
    );
    return this.httpClient.get<any[]>(
      `${this.eventBaseUri}/top10/${selectedCategory}/${selectedMonth}`
    );
  }

  /**
   * Creates a new event with optional image upload
   * @param eventData The event data from the component
   * @param imageFile Optional image file for the event
   * @returns An observable containing the created event data
   */
  createEvent(eventData: any, imageFile?: File): Observable<any> {
    // Create a FormData object to handle file upload and JSON data together
    const formData = new FormData();

    // Map the component's event data to the expected backend format
    const formattedEventData = {
      name: eventData.title,
      category: eventData.category.toUpperCase(), // Convert to uppercase for enum format
      description: eventData.details,
      // Determine overall event dates based on earliest and latest performance dates
      //startDate: this.getEarliestDate(eventData.performances),
      //endDate: this.getLatestDate(eventData.performances),
      performances: eventData.performances.map((perf: any) => {
        // Find ticket prices by type
        const economicalTicket = perf.tickets.find(
          (t: any) => t.name === "Economy Seat"
        );
        const standardTicket = perf.tickets.find(
          (t: any) => t.name === "Standard Seat"
        );
        const vipTicket = perf.tickets.find((t: any) => t.name === "VIP Seat");
        const standingTicket = perf.tickets.find(
          (t: any) => t.name === "Standing Area"
        );

        // Extract venue ID from the venue object or field
        // Assuming perf.venue might be a string or an object with an id
        //const venueId = typeof perf.venue === 'object' ? perf.venue.id : parseInt(perf.venue, 10);

        return {
          startDate: perf.startDateTime, // Assuming this is already in ISO format
          endDate: perf.endDateTime,
          venueId: perf.venueId,
          artistIds: perf.artistIds,
          floorplan: perf.hallPlan,
          economicalPrice: economicalTicket ? economicalTicket.price * 100 : 0, // Convert to cents
          standardPrice: standardTicket ? standardTicket.price * 100 : 0,
          vipPrice: vipTicket ? vipTicket.price * 100 : 0,
          standingPrice: standingTicket ? standingTicket.price * 100 : 0,
        };
      }),
      // Add artist later here
      //artists: eventData.artists ? eventData.artists.map((artist: any) => artist.id) : []
    };

    // Convert to JSON string and append to FormData
    formData.append(
      "eventData",
      new Blob([JSON.stringify(formattedEventData)], {
        type: "application/json",
      })
    );

    // If image file exists, append it to formData
    if (imageFile) {
      formData.append("image", imageFile, imageFile.name);
    }

    // Make the POST request with the FormData
    return this.httpClient.post<any>(this.eventBaseUri, formData);
  }

  getEventByPerformanceId(id: number): Observable<any> {
    return this.httpClient.get<any>(`${this.eventBaseUri}/upcoming/${id}`);
  }

  /**
   * Creates a new event with optional image upload
   * @param eventData The event data from the component
   * @param imageFile Optional image file for the event
   * @returns An observable containing the created event data
   */
  /*createEvent(eventData: any, imageFile?: File): Observable<any> {
  // Create a FormData object to handle file upload and JSON data together
  const formData = new FormData();

  // Map the component's event data to the expected backend format
  const formattedEventData = {
    name: eventData.title,
    category: eventData.category.toUpperCase(), // Convert to uppercase for enum format
    description: eventData.details,
    // Determine overall event dates based on earliest and latest performance dates
    //startDate: this.getEarliestDate(eventData.performances),
    //endDate: this.getLatestDate(eventData.performances),
    performances: eventData.performances.map((perf: any) => {
      // Find ticket prices by type
      const economicalTicket = perf.tickets.find((t: any) => t.name === 'Economy Seat');
      const standardTicket = perf.tickets.find((t: any) => t.name === 'Standard Seat');
      const vipTicket = perf.tickets.find((t: any) => t.name === 'VIP Seat');
      const standingTicket = perf.tickets.find((t: any) => t.name === 'Standing Area');

      // Extract venue ID from the venue object or field
      // Assuming perf.venue might be a string or an object with an id
      //const venueId = typeof perf.venue === 'object' ? perf.venue.id : parseInt(perf.venue, 10);

      return {
        startDate: perf.startDateTime, // Assuming this is already in ISO format
        endDate: perf.endDateTime,
        venueId: perf.venueId,
        artistIds: perf.artistIds,
        floorplan: perf.hallPlan,
        economicalPrice: economicalTicket ? economicalTicket.price * 100 : 0, // Convert to cents
        standardPrice: standardTicket ? standardTicket.price * 100 : 0,
        vipPrice: vipTicket ? vipTicket.price * 100 : 0,
        standingPrice: standingTicket ? standingTicket.price * 100 : 0
      };
    }),
    // Add artist later here
    //artists: eventData.artists ? eventData.artists.map((artist: any) => artist.id) : []
  };*/

  // Convert to JSON string and append to FormData
  /*formData.append('eventData', new Blob([JSON.stringify(formattedEventData)], {
    type: 'application/json'
  }));

  // If image file exists, append it to formData
  if (imageFile) {
    formData.append('image', imageFile, imageFile.name);
  }

  // Make the POST request with the FormData
  return this.httpClient.post<any>(this.eventBaseUri, formData);
}*/

  /**
   * Helper function to get the earliest date from performances
   */
  /*
private getEarliestDate(performances: any[]): string {
  if (!performances || performances.length === 0) {
    return new Date().toISOString().split('T')[0];
  }

  const dates = performances.map(p => new Date(p.startDateTime));
  const earliestDate = new Date(Math.min(...dates.map(d => d.getTime())));

  // Format as YYYY-MM-DD
  return earliestDate.toISOString().split('T')[0];
}
  */

  /**
   * Helper function to get the latest date from performances
   */
  /*
private getLatestDate(performances: any[]): string {
  if (!performances || performances.length === 0) {
    return new Date().toISOString().split('T')[0];
  }

  const dates = performances.map(p => new Date(p.endDateTime));
  const latestDate = new Date(Math.max(...dates.map(d => d.getTime())));

  // Format as YYYY-MM-DD
  return latestDate.toISOString().split('T')[0];
}
  */
}
