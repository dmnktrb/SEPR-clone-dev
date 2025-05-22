package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.PaymentCardType;

import java.util.Date;

public record SavedCardDisplayDto(
    Long id,
    String lastFourDigits,
    String cartHolderName,
    Date expiryDate,
    PaymentCardType paymentCardType
){}

