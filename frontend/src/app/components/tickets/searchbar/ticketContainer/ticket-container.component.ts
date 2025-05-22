import { ReceiptService } from "./../../../../services/receipt.service";
import { myTicketDto } from "./../../../../dtos/myTicketDto";
import { Component } from "@angular/core";
import { Input } from "@angular/core";
import { CommonModule } from "@angular/common";
import { PdfGeneratorService } from "src/app/services/pdfGenerator.service";
import { InvoiceDto } from "src/app/dtos/invoiceDto";
import { OrderService } from "src/app/services/order.service";
import { InvoiceCancellationDto } from "src/app/dtos/invoiceCancellationDto";
import { OnInit } from "@angular/core";
import {TicketService} from "../../../../services/ticket.service";

@Component({
  selector: "app-ticket-container",
  imports: [CommonModule],
  templateUrl: "./ticket-container.component.html",
  styleUrl: "./ticket-container.component.css",
})
export class TicketContainerComponent {
  /**
   * Input property that holds an array of ticket data for the current user.
   * This data can be used to display or manage tickets within the component.
   */
  @Input() myTicketsContainer: myTicketDto[] = [];

  constructor(
    private pdfService: PdfGeneratorService,
    private receiptService: ReceiptService,
    private ticketSerive: TicketService
  ) {}

  /**
   * Generates a PDF invoice for the given order.
   *
   * @param orderId - The ID of the order for which the invoice should be generated.
   */
  generateInvoicePDF(orderId: number) {
    this.receiptService
      .fetchCreateInvoiceByOrderId(orderId)
      .subscribe((invoice: InvoiceDto) => {
        this.pdfService.generateInvoicePDF(invoice);
      });
  }

  /**
   * Generates a PDF cancellation invoice for the given order.
   *
   * @param orderId - The ID of the order for which the cancellation invoice should be generated.
   */
  generateCancellationPDF(orderId: number) {
    this.receiptService
      .fetchCreateInvoiceCancellationByOrderId(orderId)
      .subscribe((invoice: InvoiceCancellationDto) => {
        this.pdfService.generateCancellationPDF(invoice);
      });
  }

  cancelReservedTicket(orderId: number){
    this.ticketSerive.cancelReservedTicket();
  }
}
