package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public interface TicketProjection {

    Long getTicketId();

    Double getTicketPrice();

    String getPaymentStatus();

    String getSeatCategory();

    Double getOrderPrice();

    String getOrderType();

    LocalDateTime getPerformanceDate();
}