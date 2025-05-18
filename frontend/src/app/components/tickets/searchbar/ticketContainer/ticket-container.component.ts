import { myTicketDto } from "./../../../../dtos/myTicketDto";
import { Component } from "@angular/core";
import { Input } from "@angular/core";
import { CommonModule } from "@angular/common";
import { PdfGeneratorService } from "src/app/services/pdfGenerator.service";

@Component({
  selector: "app-ticket-container",
  imports: [CommonModule],
  templateUrl: "./ticket-container.component.html",
  styleUrl: "./ticket-container.component.css",
})
export class TicketContainerComponent {
  @Input() myTicketsContainer: myTicketDto[] = [];

  constructor(private pdfService: PdfGeneratorService) {}

  generatePDF() {
    this.pdfService.generatePDF();
  }
}
