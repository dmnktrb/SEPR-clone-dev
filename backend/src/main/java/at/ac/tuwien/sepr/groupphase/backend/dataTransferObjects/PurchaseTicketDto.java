package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;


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