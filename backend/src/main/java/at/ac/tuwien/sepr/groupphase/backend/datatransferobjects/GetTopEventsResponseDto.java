package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Response DTO showing top events by tickets and categories.
 */
public record GetTopEventsResponseDto(
    @NotNull List<@Valid EventInfoDto> topEventsByTickets,
    @NotNull List<@Valid EventInfoDto> topEventsByCategories
) {}
