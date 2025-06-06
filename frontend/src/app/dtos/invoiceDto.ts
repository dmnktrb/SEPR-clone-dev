import { ticketDto } from "./ticketDto";
import { SimpleMerchProductDto } from "./merchProduct";
import { MerchInfoDto } from "./merchProduct";

/**
 * Class containing all information about a generated Invoice.
 */
export class InvoiceDto {
  invoiceId: number;
  orderId: number;
  customerId: number;
  customerName: string;
  customerEmail: string;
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

export class InvoiceMerchDto {
  invoiceId: number;
  orderId: number;
  customerId: number;
  customerName: string;
  customerEmail: string;
  customerCountry: string;
  customerStreet: string;
  customerHouseNumber: string;
  customerCity: string;
  invoiceDate: Date;
  orderDate: Date;
  totalPrice: number;
  order: MerchInfoDto[];
}

export class InvoiceCancellationDto {
  invoiceCancellationId: number;
  invoiceId: number;
  orderId: number;
  customerId: number;
  customerName: string;
  customerEmail: string;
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
