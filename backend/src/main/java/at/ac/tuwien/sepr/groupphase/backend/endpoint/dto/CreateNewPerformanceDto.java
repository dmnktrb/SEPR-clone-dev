package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * DTO used to create a new event by an admin.
 */
public record CreateNewPerformanceDto(
    @NotNull(message = "startDate of performance is required")
    LocalDateTime startDate,
    @NotNull(message = "endDate of performance is required")
    LocalDateTime endDate,
    @NotNull(message = "venue of Performance is required")
    Long venueId,
    Long economicalPrice,
    Long standardPrice,
    Long vipPrice,
    Long standingPrice
) {}