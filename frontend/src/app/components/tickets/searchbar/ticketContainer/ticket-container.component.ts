import { ReceiptService } from "./../../../../services/receipt.service";
import { myTicketDto } from "./../../../../dtos/myTicketDto";
import {Component, EventEmitter, Output} from "@angular/core";
import { Input } from "@angular/core";
import { CommonModule } from "@angular/common";
import { PdfGeneratorService } from "src/app/services/pdfGenerator.service";
import { InvoiceDto } from "src/app/dtos/invoiceDto";
import { OrderService } from "src/app/services/order.service";
import { InvoiceCancellationDto } from "src/app/dtos/invoiceCancellationDto";
import { OnInit } from "@angular/core";
import {TicketService} from "../../../../services/ticket.service";
import {ModalService} from "../../../../services/modal.service";
import {searchMyTicketsDto} from "../../../../dtos/searchMyTicketsDto";
import {AuthService} from "../../../../services/auth.service";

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
  @Output() reloadTicketsRequested = new EventEmitter<void>();

  constructor(
    private pdfService: PdfGeneratorService,
    private receiptService: ReceiptService,
    private ticketSerive: TicketService,
    private orderService: OrderService,
    private modalService: ModalService,
    private autService: AuthService
  ) {}

  editOrderId: number | null = null;
  ticketIdsToRemoveFromOder: number[] = [];
  searchMyTicketsDto: searchMyTicketsDto = {
    email: "",
    input: "",
    category: "",
  };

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

  async cancelOrderForAlLReservedTickets(orderId: number) {
    const confirmed = await this.modalService.confirm({
      message: 'Do you really want to cancel all tickets of this order?',
      title: 'Please Confirm',
      confirmText: 'Confirm',
      cancelText: 'Go Back',
      confirmColor: 'bg-blue-600 hover:bg-blue-700'
    });

    if (confirmed) {
      this.orderService.cancelOrderForAlLReservedTickets(orderId).subscribe({
        next: () => {
          this.reloadTicketsRequested.emit();
        },
        error: err => console.error("Error cancelling order", err)
      });
    }
  }

  showSeatEditButtons(orderId: number){
    this.editOrderId = orderId;
  }

  addTicketToRemove(ticketId: number){
    this.ticketIdsToRemoveFromOder.push(ticketId);
  }

  removeTicketFromRemoved(ticketId: number){
    this.ticketIdsToRemoveFromOder = this.ticketIdsToRemoveFromOder.filter(id => id !== ticketId);
  }

  async saveChangesToSeats(orderId: number) {
    const confirmed = await this.modalService.confirm({
      message: `Do you really want to cancel these ${this.ticketIdsToRemoveFromOder.length} tickets of this order?`,
      title: 'Please Confirm',
      confirmText: 'Confirm',
      cancelText: 'Go Back',
      confirmColor: 'bg-blue-600 hover:bg-blue-700'
    });

    if (confirmed) {
      this.editOrderId = null;
      this.ticketSerive.removeTicketsFromOrderBasedOnTicketIds(this.ticketIdsToRemoveFromOder ,orderId).subscribe({
        next: () => {
          this.ticketIdsToRemoveFromOder = [];
          this.reloadTicketsRequested.emit();
        },
        error: err => console.error("Error cancelling tickets", err)
      });
    } else {
      this.cancelAnyChangesToTickets();
    }
  }

  cancelAnyChangesToTickets(){
    this.editOrderId = null;
    this.ticketIdsToRemoveFromOder = [];
  }
}
