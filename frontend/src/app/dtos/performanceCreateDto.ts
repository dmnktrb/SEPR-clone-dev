import { TicketType } from './ticketTypeDto';
import { VenueMinimalDto } from './venueMinimalDto';

export interface PerformanceCreateDto {
    id: number;
    startDateTime: string;
    endDateTime: string;
    hallPlan: string;
    venue: VenueMinimalDto;
    tickets: TicketType[];
  }