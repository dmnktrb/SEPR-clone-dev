import { Injectable } from "@angular/core";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import { InvoiceDto } from "../dtos/invoiceDto";
import { InvoiceCancellationDto } from "../dtos/invoiceCancellationDto";

@Injectable({
  providedIn: "root",
})
export class PdfGeneratorService {
  generateInvoicePDF(InvoiceDto: InvoiceDto) {
    const doc = new jsPDF() as jsPDF & {
      lastAutoTable?: {
        finalY?: number;
      };
    };

    // Logo / Titel
    doc.setFontSize(18);
    doc.setTextColor(44, 62, 80);
    doc.setFont("helvetica", "bold");
    doc.text("Ticketline Invoice", 14, 20);

    // Linie unter Titel

    // Allgemeine Infos
    doc.setFontSize(11);
    doc.setFont("helvetica", "normal");
    const year = new Date(InvoiceDto?.invoiceDate).getFullYear();
    doc.text(`Invoice Number: #INV-${year}–${InvoiceDto?.invoiceId}`, 14, 30);
    let receiptDate = new Date(InvoiceDto?.invoiceDate);
    let formattedDate = `${receiptDate.toLocaleDateString(
      "de-DE"
    )}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`Invoice Date: ${formattedDate}`, 14, 36);
    doc.text(`Customer Number: TL-Customer-${InvoiceDto?.customerId}`, 14, 42);
    doc.text(`Contact Person: Friedrich Gauss`, 14, 48);
    doc.text(`Contact E-Mail: friedrichgauss8888@gmail.com`, 14, 54);
    doc.line(14, 22 + 40, 200, 22 + 40);

    // Billed To / From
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

    // Linie unter Adressen
    doc.line(14, 100, 200, 100);

    // Event info
    doc.setFont("helvetica", "bold");
    doc.text("Event:", 14, 110);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceDto?.eventName}`, 32, 110);

    doc.setFont("helvetica", "bold");
    doc.text("Location:", 14, 116);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceDto?.venueEvent}`, 38, 116);

    doc.setFont("helvetica", "bold");
    doc.text("Date & Time:", 14, 122);
    doc.setFont("helvetica", "normal");
    receiptDate = new Date(InvoiceDto?.performanceDate);
    formattedDate = `${receiptDate.toLocaleDateString(
      "de-DE"
    )}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`${formattedDate}`, 42, 122);

    // Linie unter Event Info
    doc.line(14, 127, 200, 127);

    // Tabelle der Tickets
    autoTable(doc, {
      startY: 134,
      head: [["Description", "Quantity", "Unit Price", "USt.", "Amount"]],
      body: InvoiceDto.order.map((ticket) => [
        `${ticket?.seatCategory} Ticket - Row ${ticket.seatRowNumber}, Seat ${ticket.seatColNumber}`,
        "1",
        `€ ${ticket?.price.toFixed(2)}`,
        "20%",
        `€ ${ticket?.price.toFixed(2)}`,
      ]),
      styles: { halign: "left" },
      headStyles: {
        fillColor: [200, 200, 200],
        textColor: 20,
      },
    });

    // Linie unter Tabelle
    const finalY = doc.lastAutoTable?.finalY || 140;
    doc.line(14, finalY + 9, 200, finalY + 9);

    // Gesamtsumme & Details
    doc.text(`Order Details TL-Order: ${InvoiceDto?.orderId}`, 14, finalY + 18);
    receiptDate = new Date(InvoiceDto?.orderDate);
    formattedDate = `${receiptDate.toLocaleDateString(
      "de-DE"
    )}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`Order Date: ${formattedDate}`, 14, finalY + 24);

    // 1. Subtotal berechnen aus allen Ticketpreisen
    const subtotal = InvoiceDto.order.reduce(
      (sum, ticket) => sum + ticket.price / 1.2,
      0
    );

    // 2. Steuerbeträge (USt. 20%) nach einzigartigen Preisen gruppieren
    const taxByPrice: { [price: number]: number } = {};
    InvoiceDto.order.forEach((ticket) => {
      const price = ticket.price;
      if (!taxByPrice[price]) {
        taxByPrice[price] = price * 0.2;
      }
    });

    // 3. Gesamte Steuer berechnen (optional – für Total)
    const totalTax = Object.entries(taxByPrice).reduce(
      (sum, [, tax]) => sum + tax,
      0
    );

    // 4. Ausgabe ins PDF
    doc.setFont("helvetica", "bold");
    doc.text("Subtotal:", 163, finalY + 18, { align: "right" });
    doc.text(`€ ${subtotal.toFixed(2)}`, 185, finalY + 18, { align: "right" });

    // 5. USt. je Preisstufe (einmalig je Preis anzeigen)
    doc.setFont("helvetica", "normal");
    let taxY = finalY + 24;
    Object.entries(taxByPrice).forEach(([price, tax]) => {
      doc.text(`USt. 20% (${Number(price).toFixed(2)} €):`, 163, taxY, {
        align: "right",
      });
      doc.text(`€ ${tax.toFixed(2)}`, 185, taxY, { align: "right" });
      taxY += 6;
    });

    doc.setFont("helvetica", "bold");
    doc.text("Total:", 163, finalY + 30, { align: "right" });
    doc.text(`€ ${InvoiceDto?.totalPrice}`, 185, finalY + 30, {
      align: "right",
    });

    // Fußnote
    doc.setFontSize(9);
    doc.setFont("helvetica", "italic");
    doc.text(
      "Please note that tickets can only be cancelled up to 24 hours before the event. Thank your for your pruchase",
      26,
      finalY + 50
    );

    doc.save("ticketline_invoice.pdf");
  }

  generateCancellationPDF(InvoiceCancellationDto: InvoiceCancellationDto) {
    const doc = new jsPDF() as jsPDF & {
      lastAutoTable?: {
        finalY?: number;
      };
    };

    // Logo / Titel
    doc.setFontSize(18);
    doc.setTextColor(44, 62, 80);
    doc.setFont("helvetica", "bold");
    doc.text("Ticketline Invoice", 14, 20);

    // Linie unter Titel

    // Allgemeine Infos
    doc.setFontSize(11);
    doc.setFont("helvetica", "normal");
    const year = new Date(
      InvoiceCancellationDto?.invoiceCancellationDate
    ).getFullYear();
    doc.text(
      `Invoice Number: #INV-${year}–${InvoiceCancellationDto?.invoiceCancellationId}`,
      14,
      30
    );
    let receiptDate = new Date(InvoiceCancellationDto?.invoiceCancellationDate);
    let formattedDate = `${receiptDate.toLocaleDateString(
      "de-DE"
    )}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`Invoice Date: ${formattedDate}`, 14, 36);
    doc.text(
      `Customer Number: TL-Customer-${InvoiceCancellationDto?.customerId}`,
      14,
      42
    );
    doc.text(`Contact Person: Friedrich Gauss`, 14, 48);
    doc.text(`Contact E-Mail: friedrichgauss8888@gmail.com`, 14, 54);
    doc.line(14, 22 + 40, 200, 22 + 40);

    // Billed To / From
    doc.setFont("helvetica", "bold");
    doc.text("Billed To", 14, 70);
    doc.text("From", 110, 70);

    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceCancellationDto?.customerName}`, 14, 76);
    doc.text(`${InvoiceCancellationDto?.customerEmail}`, 14, 82);
    doc.text(
      `${InvoiceCancellationDto?.customerStreet} ${InvoiceCancellationDto?.customerHouseNumber}`,
      14,
      88
    );
    doc.text(
      `${InvoiceCancellationDto?.customerCountry}, ${InvoiceCancellationDto?.customerCity}`,
      14,
      94
    );

    doc.text("Ticketline GmbH", 110, 76);
    doc.text("USt-IdNr AUT123455789", 110, 82);
    doc.text("Favoritenstraße 13", 110, 88);
    doc.text("Austria, Vienna", 110, 94);

    // Linie unter Adressen
    doc.line(14, 100, 200, 100);

    // Event info
    doc.setFont("helvetica", "bold");
    doc.text("Event:", 14, 110);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceCancellationDto?.eventName}`, 32, 110);

    doc.setFont("helvetica", "bold");
    doc.text("Location:", 14, 116);
    doc.setFont("helvetica", "normal");
    doc.text(`${InvoiceCancellationDto?.venueEvent}`, 38, 116);

    doc.setFont("helvetica", "bold");
    doc.text("Date & Time:", 14, 122);
    doc.setFont("helvetica", "normal");
    receiptDate = new Date(InvoiceCancellationDto?.performanceDate);
    formattedDate = `${receiptDate.toLocaleDateString(
      "de-DE"
    )}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`${formattedDate}`, 42, 122);

    // Linie unter Event Info
    doc.line(14, 127, 200, 127);

    // Tabelle der Tickets
    autoTable(doc, {
      startY: 134,
      head: [["Description", "Quantity", "Unit Price", "USt.", "Amount"]],
      body: InvoiceCancellationDto.order.map((ticket) => [
        `${ticket?.seatCategory} Ticket - Row ${ticket.seatRowNumber}, Seat ${ticket.seatColNumber}`,
        "1",
        `- € ${ticket?.price.toFixed(2)}`,
        "20%",
        `- € ${ticket?.price.toFixed(2)}`,
      ]),
      styles: { halign: "left" },
      headStyles: {
        fillColor: [200, 200, 200],
        textColor: 20,
      },
    });

    // Linie unter Tabelle
    const finalY = doc.lastAutoTable?.finalY || 140;
    doc.line(14, finalY + 9, 200, finalY + 9);

    // Gesamtsumme & Details
    doc.text(
      `Order Details TL-Order: ${InvoiceCancellationDto?.orderId}`,
      14,
      finalY + 18
    );
    receiptDate = new Date(InvoiceCancellationDto?.orderDate);
    formattedDate = `${receiptDate.toLocaleDateString(
      "de-DE"
    )}, ${receiptDate.toLocaleTimeString("de-DE", {
      hour: "2-digit",
      minute: "2-digit",
    })}`;
    doc.text(`Order Date: ${formattedDate}`, 14, finalY + 24);
    // 1. Subtotal berechnen aus allen Ticketpreisen
    const subtotal = InvoiceCancellationDto.order.reduce(
      (sum, ticket) => sum + ticket.price / 1.2,
      0
    );

    // 2. Steuerbeträge (USt. 20%) nach einzigartigen Preisen gruppieren
    const taxByPrice: { [price: number]: number } = {};
    InvoiceCancellationDto.order.forEach((ticket) => {
      const price = ticket.price;
      if (!taxByPrice[price]) {
        taxByPrice[price] = price * 0.2;
      }
    });

    // 3. Gesamte Steuer berechnen (optional – für Total)
    const totalTax = Object.entries(taxByPrice).reduce(
      (sum, [, tax]) => sum + tax,
      0
    );

    // 4. Ausgabe ins PDF
    doc.setFont("helvetica", "bold");
    doc.text("Subtotal:", 163, finalY + 18, { align: "right" });
    doc.text(`€ ${subtotal.toFixed(2)}`, 185, finalY + 18, { align: "right" });

    // 5. USt. je Preisstufe (einmalig je Preis anzeigen)
    doc.setFont("helvetica", "normal");
    let taxY = finalY + 24;
    Object.entries(taxByPrice).forEach(([price, tax]) => {
      doc.text(`USt. 20% (${Number(price).toFixed(2)} €):`, 163, taxY, {
        align: "right",
      });
      doc.text(`€ ${tax.toFixed(2)}`, 185, taxY, { align: "right" });
      taxY += 6;
    });

    doc.setFont("helvetica", "bold");
    doc.text("Total:", 163, finalY + 30, { align: "right" });
    doc.text(`- € ${InvoiceCancellationDto?.totalPrice}`, 185, finalY + 30, {
      align: "right",
    });

    // Fußnote
    doc.setFontSize(9);
    doc.setFont("helvetica", "italic");
    doc.text(
      `This cancellation refers to the original invoice #INV-${year}–${InvoiceCancellationDto?.invoiceId} dated ${formattedDate} and cancels it completely.\nThe total amount of the original invoice was € ${InvoiceCancellationDto?.totalPrice}.`,
      14,
      finalY + 50
    );

    doc.save("ticketline_invoice.pdf");
  }
}
