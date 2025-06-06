import {VenueDto} from "./venueDto";
import {SearchArtistDto} from "./artist";
import {TicketType} from "./ticketDto";

/**
 * DTO containing all information about a performance.
 */
export interface PerformanceDto {
  id?: number;
  title: string;
  date: Date;
  endDate: Date;
  venue: string;
  floorplanName: string;
  economicalPrice: number;
  standardPrice: number;
  vipPrice: number;
  standingPrice: number;
}

/**
 * DTO containing all information needed to create a performance
 */
export interface PerformanceCreateDto {
  id: number;
  startDateTime: string;
  endDateTime: string;
  hallPlan: string;
  venue: VenueDto;
  artists: SearchArtistDto[];
  tickets: TicketType[];
}

/**
 * DTO used to search for a performance based on parameters.
 */
export interface searchDateDto {
  startDate: Date;
  endDate: Date;
  price: number;
  hall: string;
  title: string;
}

