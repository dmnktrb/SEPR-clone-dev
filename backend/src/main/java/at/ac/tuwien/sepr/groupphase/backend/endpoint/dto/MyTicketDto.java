package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record MyTicketDto(
    Long orderId,
    List<TicketDto> order,
    BigDecimal totalPriceOrder,
    String eventName,
    PaymentStatus paymentStatusEnum,
    LocalDateTime performanceDate
) {
}
