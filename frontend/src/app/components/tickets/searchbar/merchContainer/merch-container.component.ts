import { Component, Input, Output, EventEmitter } from "@angular/core";
import { ReceiptService } from "./../../../../services/receipt.service";
import { myTicketDto } from "./../../../../dtos/ticketDto";
import { CommonModule } from "@angular/common";
import { HttpErrorResponse } from "@angular/common/http";
import { ToastrService } from "ngx-toastr";
import { PdfGeneratorService } from "src/app/services/pdfGenerator.service";
import { OrderService } from "src/app/services/order.service";
import { InvoiceDto } from "src/app/dtos/invoiceDto";
import { InvoiceCancellationDto } from "src/app/dtos/invoiceDto";
import { OnInit } from "@angular/core";
import { ModalService } from "../../../../services/modal.service";
import { searchMyTicketsDto } from "../../../../dtos/ticketDto";
import { AuthService } from "../../../../services/auth.service";
import { TicketService } from "../../../../services/ticket.service";
import { PurchaseTicketDto } from "../../../../dtos/ticketDto";
import { RouterLink } from "@angular/router";
import { myMerchandiseDto } from "src/app/dtos/merchProduct";
import { InvoiceMerchDto } from "src/app/dtos/invoiceDto";
@Component({
  selector: "app-merch-container",
  imports: [CommonModule],
  templateUrl: "./merch-container.component.html",
  styleUrl: "./merch-container.component.css",
})
export class MerchContainerComponent {
  @Input() myMerchandiseContainer: myMerchandiseDto[] = [];

  constructor(
    private pdfService: PdfGeneratorService,
    private receiptService: ReceiptService,
    private ticketService: TicketService,
    private orderService: OrderService,
    private modalService: ModalService,
    private authService: AuthService,
    private toastr: ToastrService
  ) {}

  private showErrors(err: HttpErrorResponse) {
    const validationErrors: string[] = err.error?.errors;
    if (validationErrors?.length) {
      validationErrors.forEach((msg) =>
        this.toastr.error(msg, "Validation Error")
      );
    } else {
      this.toastr.error("An unexpected error occurred");
    }
  }

  /**
   * Generates a PDF invoice for the given order.
   *
   * @param orderId - The ID of the order for which the invoice should be generated.
   */
  generateInvoicePDF(orderId: number) {
    this.receiptService.fetchCreateInvoiceMerchByOrderId(orderId).subscribe({
      next: (invoice: InvoiceMerchDto) => {
        console.log(invoice);
        console.log(orderId);
        this.pdfService.generateInvoiceMerchPDF(invoice);
        this.toastr.success("Invoice generated");
      },
      error: (err) => {
        console.error(err);
        this.showErrors(err);
      },
    });
  }
}
