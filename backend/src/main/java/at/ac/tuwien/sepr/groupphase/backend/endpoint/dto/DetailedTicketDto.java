package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DetailedTicketDto(
    Long id,
    Long performanceId,
    SeatCategory seatCategory,
    int seatColNumber,
    int seatRowNumber,
    Long price,
    String nameOfEvent,
    LocalDateTime startDateOfPerformance
) {
}
