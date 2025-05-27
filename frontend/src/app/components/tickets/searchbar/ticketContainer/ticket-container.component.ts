import { Component, Input, Output, EventEmitter } from "@angular/core";
import { ReceiptService } from "./../../../../services/receipt.service";
import { myTicketDto } from "./../../../../dtos/myTicketDto";
import { CommonModule } from "@angular/common";
import { HttpErrorResponse } from "@angular/common/http";
import { ToastrService } from "ngx-toastr";
import { PdfGeneratorService } from "src/app/services/pdfGenerator.service";
import { OrderService } from "src/app/services/order.service";
import { InvoiceDto } from "src/app/dtos/invoiceDto";
import { InvoiceCancellationDto } from "src/app/dtos/invoiceCancellationDto";
import { OnInit } from "@angular/core";
import {ModalService} from "../../../../services/modal.service";
import {searchMyTicketsDto} from "../../../../dtos/searchMyTicketsDto";
import {AuthService} from "../../../../services/auth.service";
import {TicketService} from "../../../../services/ticket.service";
import {PurchaseTicketDto} from "../../../../dtos/ticketDto";
import {RouterLink} from "@angular/router";

@Component({
  selector: "app-ticket-container",
  imports: [CommonModule, RouterLink],
  standalone: true,
  templateUrl: "./ticket-container.component.html",
  styleUrls: ["./ticket-container.component.css"],
})
export class TicketContainerComponent {
  @Input() myTicketsContainer: myTicketDto[] = [];
  @Output() reloadTicketsRequested = new EventEmitter<void>();

  selectTicketsForQrCode: boolean = false;
  ticketsForQrCodeGeneration: number[] = [];
  editOrderId: number = 0;
  ticketIdsToRemoveFromOder: number[] = [];
  inModal = false;
  searchMyTicketsDto: searchMyTicketsDto = {
    email: "",
    input: "",
    category: "",
  };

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
      validationErrors.forEach(msg =>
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
    this.receiptService.fetchCreateInvoiceByOrderId(orderId).subscribe({
      next: (invoice: InvoiceDto) => {
        this.pdfService.generateInvoicePDF(invoice);
        this.toastr.success("Invoice generated");
      },
      error: err => {
        console.error(err);
        this.ticketIdsToRemoveFromOder = [];
        this.showErrors(err);
      }
    });
  }

  generateCancellationPDF(orderId: number) {
    this.receiptService.fetchCreateInvoiceCancellationByOrderId(orderId).subscribe({
      next: (invoice: InvoiceCancellationDto) => {
        this.pdfService.generateCancellationPDF(invoice);
        this.toastr.success("Cancellation invoice generated");
      },
      error: err => {
        console.error(err);
        this.ticketIdsToRemoveFromOder = [];
        this.showErrors(err);
      }
    });
  }

  async cancelOrderForAlLReservedTickets(orderId: number) {
    this.cancelAnyChangesToTickets();
    this.inModal = true;
    const confirmed = await this.modalService.confirm({
      message: 'Do you really want to cancel all tickets of this order?',
      title: 'Please Confirm',
      confirmText: 'Confirm',
      cancelText: 'Go Back',
      confirmColor: 'bg-blue-600 hover:bg-blue-700'
    });
    this.inModal = false;

    if (confirmed) {
      this.orderService.cancelOrderForAlLReservedTickets(orderId).subscribe({
        next: () => {
          this.toastr.success("All tickets cancelled successfully");
          this.reloadTicketsRequested.emit();
        },
        error: err => {
          console.error(err);
          this.ticketIdsToRemoveFromOder = [];
          this.showErrors(err);
        }
      });
    }
  }

  showSeatEditButtons(orderId: number) {
    this.editOrderId = orderId;
  }

  addTicketToRemove(ticketId: number) {
    this.ticketIdsToRemoveFromOder.push(ticketId);
  }

  removeTicketFromRemoved(ticketId: number) {
    this.ticketIdsToRemoveFromOder = this.ticketIdsToRemoveFromOder.filter(
      id => id !== ticketId
    );
  }

  async saveChangesToSeats(orderId: number) {
    let confirmed = false;
    const ids = this.ticketIdsToRemoveFromOder;
    if (ids.length > 0) {
      this.inModal = true;
      const plural = ids.length > 1 ? `${ids.length} tickets` : `this ticket`;
      confirmed = await this.modalService.confirm({
        message: `Do you really want to cancel ${plural}?`,
        title: 'Please Confirm',
        confirmText: 'Confirm',
        cancelText: 'Go Back',
        confirmColor: 'bg-blue-600 hover:bg-blue-700'
      });
      this.inModal = false;
    }

    if (confirmed) {
      this.editOrderId = null;
      this.ticketService.removeTicketsFromOrderBasedOnTicketIds(ids, orderId).subscribe({
        next: () => {
          this.toastr.success(
            `${ids.length} ticket${ids.length > 1 ? 's' : ''} cancelled successfully`
          );
          this.ticketIdsToRemoveFromOder = [];
          this.reloadTicketsRequested.emit();
        },
        error: err => {
          console.error(err);
          this.ticketIdsToRemoveFromOder = [];
          this.showErrors(err);
        }
      });
    } else {
      this.cancelAnyChangesToTickets();
    }
  }

  cancelAnyChangesToTickets() {
    this.editOrderId = null;
    this.ticketIdsToRemoveFromOder = [];
  }

  switchToSelectingTicketsForQrCode(orderId: number){
    this.selectTicketsForQrCode = true;
    this.editOrderId = orderId;
  }

  selectThisTicketForQrCodeGTeneration(ticketId: number){
    this.ticketsForQrCodeGeneration.push(ticketId);
  }

  removeThisTicketForQrCodeGeneration(ticketId: number): void {
    this.ticketsForQrCodeGeneration = this.ticketsForQrCodeGeneration.filter(id => id !== ticketId);
  }

  cancelCreatingQrCode(){
    this.selectTicketsForQrCode = false;
    this.ticketsForQrCodeGeneration = [];
    this.editOrderId = -99;
  }

  generateQrCodesFinalButton(orderId: number): void {
    this.ticketService.generateQrCodeForTickets(this.ticketsForQrCodeGeneration, orderId).subscribe({
      next: (hashes) => {
        this.ticketsForQrCodeGeneration = [];
        this.selectTicketsForQrCode = false;
        this.editOrderId = null;

        hashes.forEach((qrText) => {
          const parts = qrText.split('/');
          this.ticketService.getTicketBasedOnUuid(parts[2]).subscribe({
            next: (ticket) => {
              const qrUrl = `${window.location.origin}/#/qrCode/ofTicket/${qrText}`;
              this.pdfService.generateQrPdfFromText(qrUrl, ticket);
            },
            error: () => {
              console.error(`Failed to fetch ticket for UUID: ${parts[2]}`);
            }
          });
        });
      },
      error: (err) => {
        console.error("Failed to generate QR codes", err);
      }
    });
  }

  calculatePrice(orderId: number): number {
    const container = this.myTicketsContainer.find(tc => tc.orderId === orderId);
    if (!container || !container.order) {
      return 0;
    }
    return container.order.reduce((total, ticket) => total + ticket.price, 0);
  }

}
