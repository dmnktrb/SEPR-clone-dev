package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import jakarta.validation.constraints.NotNull;

/**
 * DTO used to purchase or reserve a ticket.
 */
public record CreateTicketDto(
    @NotNull Long performanceId,
    boolean seatSelectionRequired,
    int seatRow,
    int seatColumn,
    long price,
    boolean isReservation
) {}