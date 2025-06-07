package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;

import java.time.LocalDateTime;
import java.util.List;

public record InvoiceMerchDto(
    Long invoiceId,
    Long orderId,
    Long customerId,
    String customerName,
    String customerEmail,
    String customerCountry,
    String customerStreet,
    String customerHouseNumber,
    String customerCity,
    LocalDateTime invoiceDate,
    LocalDateTime orderDate,
    Long totalPrice,
    List<MerchInfoDto> order
) {
}
