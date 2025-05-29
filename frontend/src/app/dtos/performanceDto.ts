import { MinimalEventInfoDto } from "./events";
import {VenueDto} from "./venueDto";
import {SearchArtistDto} from "./artist";
import {TicketType} from "./ticketDto";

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

export interface PerformanceCreateDto {
  id: number;
  startDateTime: string;
  endDateTime: string;
  hallPlan: string;
  venue: VenueDto;
  artists: SearchArtistDto[];
  tickets: TicketType[];
}

export interface searchDateDto {
  startDate: Date;
  endDate: Date;
  price: number;
  hall: string;
  title: string;
}

