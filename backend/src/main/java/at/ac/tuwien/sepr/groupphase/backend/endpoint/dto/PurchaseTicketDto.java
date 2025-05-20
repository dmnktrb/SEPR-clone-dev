package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record PurchaseTicketDto(
    List<CreateTicketDto> createTicketDto,
    PaymentCardForPaymentDto paymentCardForPaymentDto,
    Long userId,
    boolean saveCard
) {
}
