package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record PurchaseTicketDto(
    List<CreateTicketDto> createTicketDtos,
    PaymentCardForPaymentDto paymentCardForPaymentDto,
    boolean saveCard
) {
}
