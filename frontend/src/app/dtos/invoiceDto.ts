import { ticketDto } from "./ticketDto";

export class InvoiceDto {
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
  orderDate: Date;
  totalPrice: number;
  order: ticketDto[];
  paymentStatusEnum: string;
}
