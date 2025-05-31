import {PaymentCardForPaymentDto} from "./paymentCard";

export interface ticketDto {
  id?: number;
  performanceId: number;
  seatCategory: string;
  seatColNumber: number;
  seatRowNumber: number;
  price: number;
}

export class CreateTicketDto {
  performanceId!: number;
  seatSelectionRequired!: boolean;
  seatRow!: number;
  seatColumn!: number;
  isReservation!: boolean;
}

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

export class PurchaseTicketResponseDto {
  uuids: String[]
}

export class ReserveTicketDto {
  createTicketDtos!: CreateTicketDto[];
}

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

export interface TicketType {
  name: string;
  price: number;
}

export interface myTicketDto {
  orderId: number;
  order: ticketDto[];
  totalPriceOrder: number;
  eventName: string;
  paymentStatusEnum: string;
  performanceDate: Date;
}

export interface searchMyTicketsDto {
  email: string;
  input: string;
  category: string;
}

