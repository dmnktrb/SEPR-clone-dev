import { TicketType } from './ticketTypeDto';

export interface PerformanceCreateDto {
    id: number;
    startDateTime: string;
    endDateTime: string;
    hallPlan: string;
    venue: string;
    tickets: TicketType[];
  }