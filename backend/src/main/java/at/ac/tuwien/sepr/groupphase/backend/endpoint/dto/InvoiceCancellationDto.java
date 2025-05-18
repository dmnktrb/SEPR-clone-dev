package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;

import java.time.LocalDateTime;
import java.util.List;

public record InvoiceCancellationDto(
    Long invoiceCancellationId,
    Long invoiceId,
    Long orderId,
    Long customerId,
    String customerName,
    String customerEmail,
    String customerAdress,
    String customerCountry,
    String customerStreet,
    String customerHouseNumber,
    String customerCity,
    String eventName,
    String venueEvent,
    LocalDateTime performanceDate,
    LocalDateTime invoiceDate,
    LocalDateTime invoiceCancellationDate,
    LocalDateTime orderDate,
    Long totalPrice,
    List<TicketDto> order,
    PaymentStatus paymentStatusEnum

) {
}
