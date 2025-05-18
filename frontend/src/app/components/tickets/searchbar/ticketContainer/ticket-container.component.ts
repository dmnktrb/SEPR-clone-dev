import { ReceiptService } from "./../../../../services/receipt.service";
import { fetch } from "./../../../../../../node_modules/@angular/build/node_modules/rxjs/src/internal/umd";
import { myTicketDto } from "./../../../../dtos/myTicketDto";
import { Component } from "@angular/core";
import { Input } from "@angular/core";
import { CommonModule } from "@angular/common";
import { PdfGeneratorService } from "src/app/services/pdfGenerator.service";
import { InvoiceDto } from "src/app/dtos/invoiceDto";
import { OrderService } from "src/app/services/order.service";
import { InvoiceCancellationDto } from "src/app/dtos/invoiceCancellationDto";
import { OnInit } from "@angular/core";

@Component({
  selector: "app-ticket-container",
  imports: [CommonModule],
  templateUrl: "./ticket-container.component.html",
  styleUrl: "./ticket-container.component.css",
})
export class TicketContainerComponent {
  @Input() myTicketsContainer: myTicketDto[] = [];

  constructor(
    private pdfService: PdfGeneratorService,
    private receiptService: ReceiptService
  ) {}

  generateInvoicePDF(orderId: number) {
    this.receiptService
      .fetchCreateInvoiceByOrderId(orderId)
      .subscribe((invoice: InvoiceDto) => {
        this.pdfService.generateInvoicePDF(invoice);
      });
  }

  generateCancellationPDF(orderId: number) {
    this.receiptService
      .fetchCreateInvoiceCancellationByOrderId(orderId)
      .subscribe((invoice: InvoiceCancellationDto) => {
        this.pdfService.generateCancellationPDF(invoice);
      });
  }
}
