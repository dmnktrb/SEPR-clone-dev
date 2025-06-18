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
import {ModalService} from "../../../../services/modal.service";
import {searchMyTicketsDto} from "../../../../dtos/ticketDto";
import {AuthService} from "../../../../services/auth.service";
import {TicketService} from "../../../../services/ticket.service";
import {RouterLink} from "@angular/router";

@Component({
  selector: "app-ticket-container",
  imports: [CommonModule, RouterLink],
  standalone: true,
  templateUrl: "./ticket-container.component.html",
  styleUrls: ["./ticket-container.component.css"],
})
export class TicketContainerComponent {

  /**
   * Input containing all tickets of the user.
   */
  @Input() myTicketsContainer: myTicketDto[] = [];

  /**
   * Output to reload tickets from parent component.
   */
  @Output() reloadTicketsRequested = new EventEmitter<void>();

  /**
   * Flag to indicate if QR-Codes are being generated.
   */
  selectTicketsForQrCode: boolean = false;

  /**
   * List of ticketIds flagged for QR-Code generation.
   */
  ticketsForQrCodeGeneration: number[] = [];

  /**
   * Id of the Order being edited.
   */
  editOrderId: number = 0;

  /**
   * List of ticketIds flagged for removal.
   */
  ticketIdsToRemoveFromOder: number[] = [];

  /**
   * Flag to indicate if a modal is opened.
   */
  inModal: boolean = false;

  /**
   * Search input to search for tickets.
   */
  searchMyTicketsDto: searchMyTicketsDto = {
    email: "",
    input: "",
    category: "",
  };

  /**
   * Constructor for the component.
   * @param pdfService PdfGeneratorService for generating PDFs.
   * @param receiptService ReceiptService for receipt related queries.
   * @param ticketService TicketService for ticket related queries.
   * @param orderService OrderService for order related queries.
   * @param modalService ModalService for modal display.
   * @param authService AuthService for authentication.
   * @param toastr ToastrService for success, info and error display.
   */
  constructor(
    private pdfService: PdfGeneratorService,
    private receiptService: ReceiptService,
    private ticketService: TicketService,
    private orderService: OrderService,
    private modalService: ModalService,
    private authService: AuthService,
    private toastr: ToastrService
  ) {}

  /**
   * Displays validation errors using toastr, or a generic error if none are available.
   * @param err The HTTP error response object
   */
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

  isFuturePerformance(ticket: myTicketDto): boolean {
    if (!ticket?.performanceDate) return false;
  
    const performanceDate = new Date(ticket.performanceDate);
    const now = new Date();
  
    return performanceDate > now;
  }

  notPossibleToBuy(ticket: myTicketDto): boolean {
    if (!ticket?.performanceDate) return false;

    const performanceDate = new Date(ticket.performanceDate);
    
    const now = new Date();
    now.setMinutes(now.getMinutes() + 30);

    return performanceDate <= now;
  }


  /**
   * Generates a PDF invoice for a given order ID.
   * @param orderId ID of the order to generate the invoice for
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

  /**
   * Generates a PDF for a cancellation invoice based on order ID.
   * @param orderId ID of the order being cancelled
   */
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

  /**
   * Cancels all reserved tickets for a specific order after user confirmation.
   * @param orderId ID of the order to cancel
   */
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

  /**
   * Displays buttons for editing a specific order.
   * @param orderId ID of the order being edited
   */
  showSeatEditButtons(orderId: number) {
    this.editOrderId = orderId;
  }

  /**
   * Marks a ticket to be removed from an order.
   * @param ticketId ID of the ticket to remove
   */
  addTicketToRemove(ticketId: number) {
    this.ticketIdsToRemoveFromOder.push(ticketId);
  }

  /**
   * Cancels a ticket from the removal list.
   * @param ticketId ID of the ticket to keep
   */
  removeTicketFromRemoved(ticketId: number) {
    this.ticketIdsToRemoveFromOder = this.ticketIdsToRemoveFromOder.filter(
      id => id !== ticketId
    );
  }

  /**
   * Applies the seat change for a specific order after confirmation.
   * @param orderId ID of the order being modified
   */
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

  /**
   * Resets all in-progress ticket edits.
   */
  cancelAnyChangesToTickets() {
    this.editOrderId = null;
    this.ticketIdsToRemoveFromOder = [];
  }

  /**
   * Enables QR code selection mode for a specific order.
   * @param orderId ID of the order to generate QR codes for
   */
  switchToSelectingTicketsForQrCode(orderId: number) {
    this.selectTicketsForQrCode = true;
    this.editOrderId = orderId;
  }

  /**
   * Marks a ticket for QR code generation.
   * @param ticketId ID of the ticket to include
   */
  selectThisTicketForQrCodeGTeneration(ticketId: number) {
    this.ticketsForQrCodeGeneration.push(ticketId);
  }

  /**
   * Removes a ticket from the QR code generation list.
   * @param ticketId ID of the ticket to exclude
   */
  removeThisTicketForQrCodeGeneration(ticketId: number): void {
    this.ticketsForQrCodeGeneration = this.ticketsForQrCodeGeneration.filter(id => id !== ticketId);
  }

  /**
   * Cancels the QR code generation process.
   */
  cancelCreatingQrCode() {
    this.selectTicketsForQrCode = false;
    this.ticketsForQrCodeGeneration = [];
    this.editOrderId = -99;
  }

  /**
   * Finalizes the QR code generation for selected tickets and produces PDFs.
   * @param orderId ID of the order
   */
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

  /**
   * Calculates the total price of all tickets in a specific order.
   * @param orderId ID of the order
   * @returns Total price of tickets
   */
  calculatePrice(orderId: number): number {
    const container = this.myTicketsContainer.find(tc => tc.orderId === orderId);
    if (!container || !container.order) {
      return 0;
    }
    return container.order.reduce((total, ticket) => total + ticket.price, 0);
  }

}
