package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;

import jakarta.validation.constraints.NotNull;

/**
 * DTO representing a floorplan for an event.
 */
public record FloorplanDto(
    //@NotNull Map<Long, SeatCategoryEnum> pricePerSeat,
    //@NotNull List<SeatCategoryEnum> typeOfSeats,
    @NotNull Long[][] seatingPlan
) {}