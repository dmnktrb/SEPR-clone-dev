package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.mapstruct.Builder;

import java.math.BigDecimal;

public record TicketDto(
    Long id,
    SeatCategory seatCategory,
    int seatColNumber,
    int seatRowNumber,
    Long price
) {


}
