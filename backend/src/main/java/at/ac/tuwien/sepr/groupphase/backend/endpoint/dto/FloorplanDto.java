package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

/**
 * DTO representing a floorplan for an event.
 */
public record FloorplanDto(
    @NotNull Map<Long, SeatCategory> pricePerSeat,
    @NotNull List<SeatCategory> typeOfSeats,
    @NotNull Long[][] seatingPlan
) {}