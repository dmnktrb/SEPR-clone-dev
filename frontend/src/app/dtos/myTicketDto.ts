import { List } from "lodash";
import { ticketDto } from "./ticketDto";

export interface myTicketDto {
  orderId: number;
  order: ticketDto[];
  totalPriceOrder: number;
  eventName: string;
  paymentStatusEnum: string;
  performanceDate: Date;
}
