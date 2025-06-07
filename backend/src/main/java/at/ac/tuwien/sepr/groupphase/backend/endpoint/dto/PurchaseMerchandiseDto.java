package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;


/**
 * DTO used to purchase merchandise.
 */
public record PurchaseMerchandiseDto(
    List<Long> idList,
    PaymentCardForPaymentDto paymentCardForPaymentDto,
    boolean saveCard,
    String street,
    String city,
    String country,
    String firstname,
    String lastname,
    String houseNr,
    int zipCode
) {}