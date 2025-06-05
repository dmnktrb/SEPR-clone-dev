package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record PurchaseMerchandiseMixedDto(
    List<Long> idListCard,
    PaymentCardForPaymentDto paymentCardForPaymentDto,
    boolean saveCard,
    List<Long> idListPoints,
    String street,
    String city,
    String country,
    String firstname,
    String lastname,
    String houseNr,
    int zipCode
) {
}
