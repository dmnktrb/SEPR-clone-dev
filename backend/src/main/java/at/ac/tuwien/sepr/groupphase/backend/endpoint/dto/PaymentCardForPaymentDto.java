package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDate;

public record PaymentCardForPaymentDto(
    String cardHolderName,
    Long cardNumber,
    Long cvvNumber,
    LocalDate expiryDate
) {
}
