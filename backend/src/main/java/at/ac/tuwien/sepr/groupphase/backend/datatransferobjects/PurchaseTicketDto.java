package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;


import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO used to purchase or reserve a ticket.
 */
public record PurchaseTicketDto(
    @NotNull Long performanceId,
    boolean seatSelectionRequired,
    List<List<Long>> seatingPositions,
    boolean isReservation
) {}