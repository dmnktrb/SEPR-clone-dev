import { Injectable } from "@angular/core";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import { InvoiceDto, InvoiceMerchDto } from "../dtos/invoiceDto";
import { InvoiceCancellationDto } from "../dtos/invoiceDto";
import QRCode from "qrcode";
import { detailedTicketDto } from "../dtos/ticketDto";
import { formatDate } from "@angular/common";
import "svg2pdf.js";

@Injectable({
  providedIn: "root",
})
export class PdfGeneratorService {
  /**
   * Generates a PDF ticket containing a QR-Code for validation.
   * @param text the URL encoded in the QR-Code
   * @param ticketInfo inforamtion about the ticket being created.
   */
  async generateQrPdfFromText(text: string, ticketInfo: detailedTicketDto) {
    const qrDataUrl = await QRCode.toDataURL(text);
    const pdf = new jsPDF();

    const logoSvgXml = `<svg width="46" height="31" viewBox="0 0 46 31" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M28.3475 25.2031C28.9992 25.2031 29.5454 25.0625 29.9862 24.7031C30.4271 24.3438 30.6475 23.7344 30.6475 23.2031C30.6475 22.6719 30.4271 22.2266 29.9862 21.8672C29.5454 21.5078 28.9992 21.3281 28.3475 21.3281C27.6958 21.3281 27.1496 21.5078 26.7087 21.8672C26.2679 22.2266 26.0475 22.6719 26.0475 23.2031C26.0475 23.7344 26.2679 24.1797 26.7087 24.5391C27.1496 24.8984 27.6958 25.2031 28.3475 25.2031ZM28.3488 17.5781C29.0005 17.5781 29.5447 17.3984 29.9856 17.0391C30.4264 16.6797 30.6488 16.2344 30.6488 15.7031C30.6488 15.1719 30.4264 14.7266 29.9856 14.3672C29.5447 14.0078 29.0005 13.8281 28.3488 13.8281C27.6972 13.8281 27.1529 14.0078 26.7121 14.3672C26.2713 14.7266 26.0488 15.1719 26.0488 15.7031C26.0488 16.2344 26.2713 16.6797 26.7121 17.0391C27.1529 17.3984 27.6972 17.5781 28.3488 17.5781ZM28.3488 10.0781C29.0005 10.0781 29.5447 9.89844 29.9856 9.53906C30.4264 9.17969 30.6488 8.73438 30.6488 8.20312C30.6488 7.67188 30.4264 7.22656 29.9856 6.86719C29.5447 6.50781 29.0005 6.32812 28.3488 6.32812C27.6972 6.32812 27.1529 6.50781 26.7121 6.86719C26.2713 7.22656 26.0488 7.67188 26.0488 8.20312C26.0488 8.73438 26.2713 9.17969 26.7121 9.53906C27.1529 9.89844 27.6972 10.0781 28.3488 10.0781ZM41.4 30.7031H4.6C3.335 30.7031 2.25208 30.3359 1.35125 29.6016C0.450417 28.8672 0 27.9844 0 26.9531V19.4531C1.265 19.4531 2.34792 19.0859 3.24875 18.3516C4.14958 17.6172 4.6 16.7344 4.6 15.7031C4.6 14.6719 4.14958 13.7891 3.24875 13.0547C2.34792 12.3203 1.265 11.9531 0 11.9531V4.45312C0 3.42188 0.450417 2.53906 1.35125 1.80469C2.25208 1.07031 3.335 0.703125 4.6 0.703125H41.4C42.665 0.703125 43.7479 1.07031 44.6488 1.80469C45.5496 2.53906 46 3.42188 46 4.45312V11.9531C44.735 11.9531 43.6521 12.3203 42.7512 13.0547C41.8504 13.7891 41.4 14.6719 41.4 15.7031C41.4 16.7344 41.8504 17.6172 42.7512 18.3516C43.6521 19.0859 44.735 19.4531 46 19.4531V26.9531C46 27.9844 45.5496 28.8672 44.6488 29.6016C43.7479 30.3359 42.665 30.7031 41.4 30.7031ZM41.4 26.9531V22.1719C39.9817 21.4844 38.8604 20.5703 38.0363 19.4297C37.2121 18.2891 36.8 17.0469 36.8 15.7031C36.8 14.3594 37.2121 13.1172 38.0363 11.9766C38.8604 10.8359 39.9817 9.92188 41.4 9.23438V4.45312H4.6V9.23438C6.01833 9.92188 7.13958 10.8359 7.96375 11.9766C8.78792 13.1172 9.2 14.3594 9.2 15.7031C9.2 17.0469 8.78792 18.2891 7.96375 19.4297C7.13958 20.5703 6.01833 21.4844 4.6 22.1719V26.9531H41.4Z" fill="#2C3E50" /></svg>`;

    const marginLeft = 14;
    let currentY = 10;

    const div = document.createElement("div");
    div.innerHTML = logoSvgXml;
    const svgElement = div.firstElementChild as SVGElement | null;

    if (!svgElement) {
      console.error("Failed to create SVG element from string for the logo.");
    } else {
      const logoOriginalWidth = 46;
      const logoOriginalHeight = 31;
      const logoDisplayHeight = 15;
      const logoDisplayWidth =
        (logoOriginalWidth / logoOriginalHeight) * logoDisplayHeight;

      await (pdf as any).svg(svgElement, {
        x: marginLeft,
        y: currentY,
        width: logoDisplayWidth,
        height: logoDisplayHeight,
      });
      currentY += logoDisplayHeight + 10;
    }

    pdf.setFontSize(18);
    pdf.setFont("helvetica", "bold");
    pdf.setTextColor(44, 62, 80);
    pdf.text("Ticket Confirmation", marginLeft, currentY);

    currentY += 15;

    pdf.setFontSize(11);
    pdf.setFont("helvetica", "normal");
    pdf.setTextColor(0, 0, 0); // Black

    const formattedDate = formatDate(
      ticketInfo.startDateOfPerformance,
      "medium",
      "en-US"
    );
    const lineSpacing = 8;

    pdf.text(`Event: ${ticketInfo.nameOfEvent}`, marginLeft, currentY);
    currentY += lineSpacing;
    pdf.text(`Date: ${formattedDate}`, marginLeft, currentY);
    currentY += lineSpacing;
    pdf.text(
      `Seat: Row ${ticketInfo.seatRowNumber}, Seat ${ticketInfo.seatColNumber}`,
      marginLeft,
      currentY
    );
    currentY += lineSpacing;
    pdf.text(`Category: ${ticketInfo.seatCategory}`, marginLeft, currentY);
    currentY += lineSpacing;
    pdf.text(
      `Price: € ${(ticketInfo.price / 100).toFixed(2)}`,
      marginLeft,
      currentY
    );

    currentY += lineSpacing + 2;
    pdf.line(marginLeft, currentY, 200, currentY);

    currentY += 10;

    const qrSize = 80;
    const pageWidthPoints = pdf.internal.pageSize.getWidth();
    const qrX = (pageWidthPoints - qrSize) / 2;
    pdf.addImage(qrDataUrl, "PNG", qrX, currentY, qrSize, qrSize);

    currentY += qrSize + 10;

    pdf.setFontSize(9);
    pdf.setFont("helvetica", "italic");
    pdf.text(
      "Please bring this ticket and a valid ID to the venue. Entry only permitted on event day.",
      marginLeft,
      currentY,
      { maxWidth: pageWidthPoints - 2 * marginLeft }
    );

    pdf.save(`ticket-${ticketInfo.nameOfEvent.replace(/\s+/g, "_")}.pdf`);
  }

  /**
   * Generates a pdf with QR-Code based on the URL given an information about the ticket.
   * @param text the url given.
   * @param ticketInfo inforamtion about the ticket.
   */
  async generateQrPdfFromTextReturn(text: string, ticketInfo: detailedTicketDto): Promise<jsPDF> {
    const qrDataUrl = await QRCode.toDataURL(text);
    const pdf = new jsPDF();

    const logoSvgXml = `<svg width="46" height="31" viewBox="0 0 46 31" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M28.3475 25.2031C28.9992 25.2031 29.5454 25.0625 29.9862 24.7031C30.4271 24.3438 30.6475 23.7344 30.6475 23.2031C30.6475 22.6719 30.4271 22.2266 29.9862 21.8672C29.5454 21.5078 28.9992 21.3281 28.3475 21.3281C27.6958 21.3281 27.1496 21.5078 26.7087 21.8672C26.2679 22.2266 26.0475 22.6719 26.0475 23.2031C26.0475 23.7344 26.2679 24.1797 26.7087 24.5391C27.1496 24.8984 27.6958 25.2031 28.3475 25.2031ZM28.3488 17.5781C29.0005 17.5781 29.5447 17.3984 29.9856 17.0391C30.4264 16.6797 30.6488 16.2344 30.6488 15.7031C30.6488 15.1719 30.4264 14.7266 29.9856 14.3672C29.5447 14.0078 29.0005 13.8281 28.3488 13.8281C27.6972 13.8281 27.1529 14.0078 26.7121 14.3672C26.2713 14.7266 26.0488 15.1719 26.0488 15.7031C26.0488 16.2344 26.2713 16.6797 26.7121 17.0391C27.1529 17.3984 27.6972 17.5781 28.3488 17.5781ZM28.3488 10.0781C29.0005 10.0781 29.5447 9.89844 29.9856 9.53906C30.4264 9.17969 30.6488 8.73438 30.6488 8.20312C30.6488 7.67188 30.4264 7.22656 29.9856 6.86719C29.5447 6.50781 29.0005 6.32812 28.3488 6.32812C27.6972 6.32812 27.1529 6.50781 26.7121 6.86719C26.2713 7.22656 26.0488 7.67188 26.0488 8.20312C26.0488 8.73438 26.2713 9.17969 26.7121 9.53906C27.1529 9.89844 27.6972 10.0781 28.3488 10.0781ZM41.4 30.7031H4.6C3.335 30.7031 2.25208 30.3359 1.35125 29.6016C0.450417 28.8672 0 27.9844 0 26.9531V19.4531C1.265 19.4531 2.34792 19.0859 3.24875 18.3516C4.14958 17.6172 4.6 16.7344 4.6 15.7031C4.6 14.6719 4.14958 13.7891 3.24875 13.0547C2.34792 12.3203 1.265 11.9531 0 11.9531V4.45312C0 3.42188 0.450417 2.53906 1.35125 1.80469C2.25208 1.07031 3.335 0.703125 4.6 0.703125H41.4C42.665 0.703125 43.7479 1.07031 44.6488 1.80469C45.5496 2.53906 46 3.42188 46 4.45312V11.9531C44.735 11.9531 43.6521 12.3203 42.7512 13.0547C41.8504 13.7891 41.4 14.6719 41.4 15.7031C41.4 16.7344 41.8504 17.6172 42.7512 18.3516C43.6521 19.0859 44.735 19.4531 46 19.4531V26.9531C46 27.9844 45.5496 28.8672 44.6488 29.6016C43.7479 30.3359 42.665 30.7031 41.4 30.7031ZM41.4 26.9531V22.1719C39.9817 21.4844 38.8604 20.5703 38.0363 19.4297C37.2121 18.2891 36.8 17.0469 36.8 15.7031C36.8 14.3594 37.2121 13.1172 38.0363 11.9766C38.8604 10.8359 39.9817 9.92188 41.4 9.23438V4.45312H4.6V9.23438C6.01833 9.92188 7.13958 10.8359 7.96375 11.9766C8.78792 13.1172 9.2 14.3594 9.2 15.7031C9.2 17.0469 8.78792 18.2891 7.96375 19.4297C7.13958 20.5703 6.01833 21.4844 4.6 22.1719V26.9531H41.4Z" fill="#2C3E50" /></svg>`;

    const marginLeft = 14;
    let currentY = 10;

    const div = document.createElement("div");
    div.innerHTML = logoSvgXml;
    const svgElement = div.firstElementChild as SVGElement | null;

    if (svgElement) {
      const logoOriginalWidth = 46;
      const logoOriginalHeight = 31;
      const logoDisplayHeight = 15;
      const logoDisplayWidth =
        (logoOriginalWidth / logoOriginalHeight) * logoDisplayHeight;

      await (pdf as any).svg(svgElement, {
        x: marginLeft,
        y: currentY,
        width: logoDisplayWidth,
        height: logoDisplayHeight,
      });

      currentY += logoDisplayHeight + 10;
    }

    pdf.setFontSize(18);
    pdf.setFont("helvetica", "bold");
    pdf.setTextColor(44, 62, 80);
    pdf.text("Ticket Confirmation", marginLeft, currentY);

    currentY += 15;

    pdf.setFontSize(11);
    pdf.setFont("helvetica", "normal");
    pdf.setTextColor(0, 0, 0);

    const formattedDate = formatDate(
      ticketInfo.startDateOfPerformance,
      "medium",
      "en-US"
    );
    const lineSpacing = 8;

    pdf.text(`Event: ${ticketInfo.nameOfEvent}`, marginLeft, currentY);
    currentY += lineSpacing;
    pdf.text(`Date: ${formattedDate}`, marginLeft, currentY);
    currentY += lineSpacing;
    pdf.text(`Seat: Row ${ticketInfo.seatRowNumber}, Seat ${ticketInfo.seatColNumber}`, marginLeft, currentY);
    currentY += lineSpacing;
    pdf.text(`Category: ${ticketInfo.seatCategory}`, marginLeft, currentY);
    currentY += lineSpacing;
    pdf.text(`Price: € ${(ticketInfo.price / 100).toFixed(2)}`, marginLeft, currentY);

    currentY += lineSpacing + 2;
    pdf.line(marginLeft, currentY, 200, currentY);

    currentY += 10;

    const qrSize = 80;
    const pageWidthPoints = pdf.internal.pageSize.getWidth();
    const qrX = (pageWidthPoints - qrSize) / 2;
    pdf.addImage(qrDataUrl, "PNG", qrX, currentY, qrSize, qrSize);

    currentY += qrSize + 10;

    pdf.setFontSize(9);
    pdf.setFont("helvetica", "italic");
    pdf.text(
      "Please bring this ticket and a valid ID to the venue. Entry only permitted on event day.",
      marginLeft,
      currentY,
      { maxWidth: pageWidthPoints - 2 * marginLeft }
    );

    return pdf;
  }

  /**
   * Generates a PDF invoice document based on the provided invoice data.
   * @param InvoiceDto The invoice data
   */
  generateInvoicePDF(InvoiceDto: InvoiceDto) {
    const doc = new jsPDF() as jsPDF & {
      lastAutoTable?: { finalY?: number };
    };

    const pageHeight = doc.internal.pageSize.getHeight();
    const bottomMargin = 20;
    function ensurePage(y: number): number {
      if (y + bottomMargin > pageHeight) {
        doc.addPage();
        return 20;
      }
      return y;
    }

    doc.setFontSize(18);
    doc.setTextColor(44, 62, 80);
    doc.setFont("helvetica", "bold");
    doc.text("Ticketline Invoice", 14, 20);

    doc.setFontSize(11);
    doc.setFont("helvetica", "normal");
    const year = new Date(InvoiceDto.invoiceDate).getFullYear();
    doc.text(`Invoice Number: #INV-${year}–${InvoiceDto.invoiceId}`, 14, 30);
    let receiptDate = new Date(InvoiceDto.invoiceDate);
    let formattedDate = `${receiptDate.toLocaleDateString("de-DE")}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`Invoice Date: ${formattedDate}`, 14, 36);
    doc.text(`Customer Number: TL-Customer-${InvoiceDto.customerId}`, 14, 42);
    doc.text(`Contact Person: Friedrich Gauss`, 14, 48);
    doc.text(`Contact E-Mail: friedrichgauss8888@gmail.com`, 14, 54);
    doc.line(14, 62, 200, 62);

    doc.setFont("helvetica", "bold");
    doc.text("Billed To", 14, 70);
    doc.text("From", 110, 70);

    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceDto.customerName}`, 14, 76);
    doc.text(`Account-Email: ${InvoiceDto.customerEmail}`, 14, 82);
    doc.text(`${InvoiceDto.customerStreet} ${InvoiceDto.customerHouseNumber}`, 14, 88);
    doc.text(`${InvoiceDto.customerCountry}, ${InvoiceDto.customerCity}`, 14, 94);

    doc.text("Ticketline GmbH", 110, 76);
    doc.text("USt-IdNr AUT123455789", 110, 82);
    doc.text("Favoritenstraße 13", 110, 88);
    doc.text("Austria, Vienna", 110, 94);

    doc.line(14, 100, 200, 100);

    doc.setFont("helvetica", "bold");
    doc.text("Event:", 14, 110);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceDto.eventName}`, 32, 110);

    doc.setFont("helvetica", "bold");
    doc.text("Location:", 14, 116);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceDto.venueEvent}`, 38, 116);

    doc.setFont("helvetica", "bold");
    doc.text("Date & Time:", 14, 122);
    doc.setFont("helvetica", "normal");
    receiptDate = new Date(InvoiceDto.performanceDate);
    formattedDate = `${receiptDate.toLocaleDateString("de-DE")}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(formattedDate, 42, 122);

    doc.line(14, 127, 200, 127);

    autoTable(doc, {
      startY: 134,
      head: [["Description", "Quantity", "Unit Price", "USt.", "Amount"]],
      body: InvoiceDto.order.map(ticket => [
        `${ticket.seatCategory} Ticket – Row ${ticket.seatRowNumber}, Seat ${ticket.seatColNumber}`,
        "1",
        `€ ${(ticket.price / 100).toFixed(2)}`,
        "20%",
        `€ ${(ticket.price / 100).toFixed(2)}`,
      ]),
      styles: { halign: "left" },
      headStyles: {
        fillColor: [200, 200, 200],
        textColor: 20,
      },
      pageBreak: 'auto',
      margin: { bottom: bottomMargin },
    });

    let y = doc.lastAutoTable?.finalY || 140;
    doc.line(14, y + 9, 200, y + 9);

    y = ensurePage(y + 18);
    doc.setFont("helvetica", "normal");
    doc.text(`Order Details TL-Order: ${InvoiceDto.orderId}`, 14, y);
    receiptDate = new Date(InvoiceDto.orderDate);
    formattedDate = `${receiptDate.toLocaleDateString("de-DE")}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    y = ensurePage(y + 6);
    doc.text(`Order Date: ${formattedDate}`, 14, y);

    const sumCents = InvoiceDto.order.reduce((sum, t) => sum + t.price, 0);
    const totalGrossEuros = sumCents / 100;
    const totalTaxEuros = (sumCents * 0.2) / 100;
    const subtotalEuros = totalGrossEuros - totalTaxEuros;

    const ticketCountByPrice: Record<number, number> = {};
    InvoiceDto.order.forEach(ticket => {
      ticketCountByPrice[ticket.price] = (ticketCountByPrice[ticket.price] || 0) + 1;
    });

    y = ensurePage(y + 24);
    doc.setFont("helvetica", "bold");
    doc.text("Subtotal:", 163, y, { align: "right" });
    doc.text(`€ ${subtotalEuros.toFixed(2)}`, 185, y, { align: "right" });

    doc.setFont("helvetica", "normal");
    let taxY = ensurePage(y + 8);
    Object.entries(ticketCountByPrice).forEach(([priceStr, count]) => {
      const price = Number(priceStr);
      const unitEuro = price / 100;
      const taxEuro = ((price * count * 0.2) / 100).toFixed(2);
      const label = `USt. 20% (${unitEuro.toFixed(2)} € × ${count}):`;
      doc.text(label, 163, taxY, { align: "right" });
      doc.text(`€ ${taxEuro}`, 185, taxY, { align: "right" });
      taxY = ensurePage(taxY + 6);
    });

    taxY = ensurePage(taxY + 4);
    doc.setFont("helvetica", "bold");
    doc.text("Total:", 163, taxY, { align: "right" });
    doc.text(`€ ${totalGrossEuros.toFixed(2)}`, 185, taxY, { align: "right" });

    doc.save("ticketline_invoice.pdf");
  }



  /**
   * Generates a PDF cancellation document for a previously issued invoice.
   * @param InvoiceCancellationDto The cancellation data
   */
  generateCancellationPDF(InvoiceCancellationDto: InvoiceCancellationDto) {
    const doc = new jsPDF() as jsPDF & {
      lastAutoTable?: { finalY?: number };
    };

    const pageHeight = doc.internal.pageSize.getHeight();
    const bottomMargin = 20;
    function ensurePage(y: number): number {
      if (y + bottomMargin > pageHeight) {
        doc.addPage();
        return 20;
      }
      return y;
    }
(18);
    doc.setTextColor(44, 62, 80);
    doc.setFont("helvetica", "bold");
    doc.text("Ticketline Cancellation Invoice", 14, 20);

    doc.setFontSize(11);
    doc.setFont("helvetica", "normal");
    const year = new Date(InvoiceCancellationDto.invoiceCancellationDate).getFullYear();
    doc.text(
      `Invoice Number: #INV-${year}–${InvoiceCancellationDto.invoiceCancellationId}`,
      14,
      30
    );
    let receiptDate = new Date(InvoiceCancellationDto.invoiceCancellationDate);
    let formattedDate = `${receiptDate.toLocaleDateString("de-DE")}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`Invoice Date: ${formattedDate}`, 14, 36);
    doc.text(`Customer Number: TL-Customer-${InvoiceCancellationDto.customerId}`, 14, 42);
    doc.text(`Contact Person: Friedrich Gauss`, 14, 48);
    doc.text(`Contact E-Mail: friedrichgauss8888@gmail.com`, 14, 54);
    doc.line(14, 62, 200, 62);

    doc.setFont("helvetica", "bold");
    doc.text("Billed To", 14, 70);
    doc.text("From", 110, 70);

    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceCancellationDto.customerName}`, 14, 76);
    doc.text(`${InvoiceCancellationDto.customerEmail}`, 14, 82);
    doc.text(
      `${InvoiceCancellationDto.customerStreet} ${InvoiceCancellationDto.customerHouseNumber}`,
      14,
      88
    );
    doc.text(
      `${InvoiceCancellationDto.customerCountry}, ${InvoiceCancellationDto.customerCity}`,
      14,
      94
    );

    doc.text("Ticketline GmbH", 110, 76);
    doc.text("USt-IdNr AUT123455789", 110, 82);
    doc.text("Favoritenstraße 13", 110, 88);
    doc.text("Austria, Vienna", 110, 94);

    doc.line(14, 100, 200, 100);

    doc.setFont("helvetica", "bold");
    doc.text("Event:", 14, 110);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceCancellationDto.eventName}`, 32, 110);

    doc.setFont("helvetica", "bold");
    doc.text("Location:", 14, 116);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceCancellationDto.venueEvent}`, 38, 116);

    doc.setFont("helvetica", "bold");
    doc.text("Date & Time:", 14, 122);
    doc.setFont("helvetica", "normal");
    receiptDate = new Date(InvoiceCancellationDto.performanceDate);
    formattedDate = `${receiptDate.toLocaleDateString("de-DE")}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(formattedDate, 42, 122);

    doc.line(14, 127, 200, 127);

    autoTable(doc, {
      startY: 134,
      head: [["Description", "Quantity", "Unit Price", "USt.", "Amount"]],
      body: InvoiceCancellationDto.order.map(ticket => [
        `${ticket.seatCategory} Ticket - Row ${ticket.seatRowNumber}, Seat ${ticket.seatColNumber}`,
        "1",
        `- € ${(ticket.price / 100).toFixed(2)}`,
        "20%",
        `- € ${(ticket.price / 100).toFixed(2)}`,
      ]),
      styles: { halign: "left" },
      headStyles: {
        fillColor: [200, 200, 200],
        textColor: 20,
      },
      pageBreak: 'auto',
      margin: { bottom: bottomMargin }
    });

    let y = doc.lastAutoTable?.finalY || 140;
    doc.line(14, y + 9, 200, y + 9);

    y = ensurePage(y + 18);
    doc.setFont("helvetica", "normal");
    doc.text(`Order Details TL-Order: ${InvoiceCancellationDto.orderId}`, 14, y);
    receiptDate = new Date(InvoiceCancellationDto.orderDate);
    formattedDate = `${receiptDate.toLocaleDateString("de-DE")}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    y = ensurePage(y + 6);
    doc.text(`Order Date: ${formattedDate}`, 14, y);

    const sumCents = InvoiceCancellationDto.order.reduce((sum, t) => sum + t.price, 0);
    const totalGrossEuros = sumCents / 100;
    const totalTaxEuros = (sumCents * 0.2) / 100;
    const subtotalEuros = totalGrossEuros - totalTaxEuros;

    const ticketCountByPrice: Record<number, number> = {};
    InvoiceCancellationDto.order.forEach(ticket => {
      ticketCountByPrice[ticket.price] = (ticketCountByPrice[ticket.price] || 0) + 1;
    });

    y = ensurePage(y + 24);
    doc.setFont("helvetica", "bold");
    doc.text("Subtotal:", 163, y, { align: "right" });
    doc.text(`- € ${subtotalEuros.toFixed(2)}`, 185, y, { align: "right" });

    doc.setFont("helvetica", "normal");
    let taxY = ensurePage(y + 8);
    Object.entries(ticketCountByPrice).forEach(([priceStr, count]) => {
      const price = Number(priceStr);
      const unitEuro = price / 100;
      const taxEuro = ((price * count * 0.2) / 100).toFixed(2);
      const label = `USt. 20% (${unitEuro.toFixed(2)} € × ${count}):`;
      doc.text(label, 163, taxY, { align: "right" });
      doc.text(`- € ${taxEuro}`, 185, taxY, { align: "right" });
      taxY = ensurePage(taxY + 6);
    });

    taxY = ensurePage(taxY + 4);
    doc.setFont("helvetica", "bold");
    doc.text("Total:", 163, taxY, { align: "right" });
    doc.text(`- € ${totalGrossEuros.toFixed(2)}`, 185, taxY, { align: "right" });

    doc.save("ticketline_cancellation_invoice.pdf");
  }




  generateInvoiceMerchPDF(InvoiceDto: InvoiceMerchDto) {
    const doc = new jsPDF() as jsPDF & {
      lastAutoTable?: {
        finalY?: number;
      };
    };

    // Header
    doc.setFontSize(18);
    doc.setTextColor(44, 62, 80);
    doc.setFont("helvetica", "bold");
    doc.text("Ticketline Invoice (Merch)", 14, 20);

    doc.setFontSize(11);
    doc.setFont("helvetica", "normal");
    const year = new Date(InvoiceDto?.invoiceDate).getFullYear();
    doc.text(`Invoice Number: #INV-${year}–${InvoiceDto?.invoiceId}`, 14, 30);

    // Invoice date
    const receiptDate = new Date(InvoiceDto?.invoiceDate);
    const formattedDate = `${receiptDate.toLocaleDateString(
      "de-DE"
    )}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`Invoice Date: ${formattedDate}`, 14, 36);
    doc.text(`Customer Number: TL-Customer-${InvoiceDto?.customerId}`, 14, 42);
    doc.text(`Contact Person: Friedrich Gauss`, 14, 48);
    doc.text(`Contact E-Mail: friedrichgauss8888@gmail.com`, 14, 54);

    doc.line(14, 62, 200, 62);

    // Address sections
    doc.setFont("helvetica", "bold");
    doc.text("Billed To", 14, 70);
    doc.text("From", 110, 70);

    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceDto?.customerName}`, 14, 76);
    doc.text(`${InvoiceDto?.customerEmail}`, 14, 82);
    doc.text(
      `${InvoiceDto?.customerStreet} ${InvoiceDto?.customerHouseNumber}`,
      14,
      88
    );
    doc.text(
      `${InvoiceDto?.customerCountry}, ${InvoiceDto?.customerCity}`,
      14,
      94
    );

    doc.text("Ticketline GmbH", 110, 76);
    doc.text("USt-IdNr AUT123455789", 110, 82);
    doc.text("Favoritenstraße 13", 110, 88);
    doc.text("Austria, Vienna", 110, 94);

    doc.line(14, 100, 200, 100);

    // Table with ordered items
    autoTable(doc, {
      startY: 110,
      head: [["Product", "Description", "Unit Price", "USt.", "Amount"]],
      body: InvoiceDto.order.map((item) => [
        item.name,
        item.description,
        `€ ${(item.price / 100).toFixed(2)}`,
        "20%",
        `€ ${(item.price / 100).toFixed(2)}`,
      ]),
      styles: { halign: "left" },
      headStyles: {
        fillColor: [200, 200, 200],
        textColor: 20,
      },
    });

    // Order details section
    const finalY = doc.lastAutoTable?.finalY || 140;
    doc.line(14, finalY + 9, 200, finalY + 9);

    const orderDate = new Date(InvoiceDto?.orderDate);
    const formattedOrderDate = `${orderDate.toLocaleDateString(
      "de-DE"
    )}, ${orderDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;

    doc.text(`Order Details TL-Order: ${InvoiceDto?.orderId}`, 14, finalY + 18);
    doc.text(`Order Date: ${formattedOrderDate}`, 14, finalY + 24);

    // Tax calculation
    const totalTax = InvoiceDto.order.reduce(
      (sum, item) => sum + (item.price * 0.2) / 100,
      0
    );

    const taxByPrice: { [price: number]: number } = {};
    InvoiceDto.order.forEach((ticket) => {
      const price = ticket.price;
      if (!taxByPrice[price]) {
        taxByPrice[price] = price * 0.2;
      }
    });

    const subtotal = InvoiceDto.totalPrice / 100 - totalTax;

    // Totals section
    doc.setFont("helvetica", "bold");
    doc.text("Subtotal:", 163, finalY + 18, { align: "right" });
    doc.text(`€ ${subtotal.toFixed(2)}`, 185, finalY + 18, { align: "right" });

    doc.setFont("helvetica", "normal");
    let taxY = finalY + 24;
    Object.entries(taxByPrice).forEach(([price, tax]) => {
      doc.text(`USt. 20% (${(Number(price) / 100).toFixed(2)} €):`, 163, taxY, {
        align: "right",
      });
      doc.text(`€ ${(tax / 100).toFixed(2)}`, 185, taxY, { align: "right" });
      taxY += 6;
    });

    doc.setFont("helvetica", "bold");
    doc.text("Total:", 163, taxY, { align: "right" });
    doc.text(`€ ${(InvoiceDto?.totalPrice / 100).toFixed(2)}`, 185, taxY, {
      align: "right",
    });

    // Footer note
    doc.setFontSize(9);
    doc.setFont("helvetica", "italic");
    doc.text(
      "Please note that merchandise can only be returned within 14 days in original packaging. Thank you for your purchase.",
      26,
      taxY + 12
    );

    // Save PDF
    doc.save("ticketline_invoice_merch.pdf");
  }
}
