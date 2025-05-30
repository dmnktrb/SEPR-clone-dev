package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record PurchaseTicketDto(
    List<CreateTicketDto> createTicketDtos,
    PaymentCardForPaymentDto paymentCardForPaymentDto,
    boolean saveCard,
    String street,
    String city,
    String country,
    String firstname,
    String lastname,
    String houseNr,
    int zipCode
) {
}
