import { ticketDto } from "./ticketDto";

export class InvoiceCancellationDto {
  invoiceCancellationId: number;
  invoiceId: number;
  orderId: number;
  customerId: number;
  customerName: string;
  customerEmail: string;
  customerAddress: string;
  customerCountry: string;
  customerStreet: string;
  customerHouseNumber: string;
  customerCity: string;
  eventName: string;
  venueEvent: string;
  performanceDate: Date;
  invoiceDate: Date;
  invoiceCancellationDate: Date;
  orderDate: Date;
  totalPrice: number;
  order: ticketDto[];
  paymentStatusEnum: string;
}
