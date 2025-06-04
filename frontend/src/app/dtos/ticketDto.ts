import {PaymentCardForPaymentDto} from "./paymentCard";

/**
 * DTO containing information about a ticket.
 */
export interface ticketDto {
  id?: number;
  performanceId: number;
  seatCategory: string;
  seatColNumber: number;
  seatRowNumber: number;
  price: number;
}

/**
 * DTO used for creating a new ticket.
 */
export class CreateTicketDto {
  performanceId!: number;
  seatSelectionRequired!: boolean;
  seatRow!: number;
  seatColumn!: number;
  isReservation!: boolean;
}

/**
 * Method used to map Tickets to DTOs for ticket creation.
 * @param tickets the tickets we want to create in the backend.
 * @param isReservation a flag indicating if the new tickets should be sent as a reservation or not.
 */
export function mapTicketsToCreateDtos(tickets: ticketDto[], isReservation: boolean): CreateTicketDto[] {
  return tickets.map(ticket => {
    const seatSelectionRequired = ticket.seatCategory.toLowerCase() !== 'standing';

    return {
      performanceId: ticket.performanceId,
      seatSelectionRequired,
      seatRow: ticket.seatRowNumber,
      seatColumn: ticket.seatColNumber,
      isReservation
    };
  });
}

/**
 * DTO used for ticket purchase.
 * Contains information about the tickets and the PaymentCard used.
 */
export class PurchaseTicketDto {
  createTicketDtos!: CreateTicketDto[];
  paymentCardForPaymentDto!: PaymentCardForPaymentDto;
  saveCard!: boolean;
  street: string;
  city: string;
  country: string;
  firstname: string;
  lastname: string;
  houseNr: string;
  zipCode: number
}

/**
 * DTO used as a response for valid ticket creation.
 */
export class PurchaseTicketResponseDto {
  uuids: String[]
}

/**
 * DTO used for reservation of tickets.
 */
export class ReserveTicketDto {
  createTicketDtos!: CreateTicketDto[];
}

/**
 * DTO containing detailed information about a ticket.
 */
export interface detailedTicketDto {
  id?: number;
  performanceId: number;
  seatCategory: string;
  seatColNumber: number;
  seatRowNumber: number;
  price: number;
  nameOfEvent: string;
  startDateOfPerformance: string;
}

/**
 * DTO containing information about the type and price of a ticket.
 */
export interface TicketType {
  name: string;
  price: number;
}

/**
 * DTO contacting inforamtion about the tickets of a specific order.
 */
export interface myTicketDto {
  orderId: number;
  order: ticketDto[];
  totalPriceOrder: number;
  eventName: string;
  paymentStatusEnum: string;
  performanceDate: Date;
}

/**
 * DTO used to find tickets of a specific user.
 */
export interface searchMyTicketsDto {
  email: string;
  input: string;
  category: string;
}

