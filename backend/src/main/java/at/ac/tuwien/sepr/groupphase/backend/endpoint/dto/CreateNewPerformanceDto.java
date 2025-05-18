package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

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
    @NotNull(message = "artistIds is required")
    @NotEmpty(message = "At least one artistId is required")
    List<Long> artistIds,
    @NotNull(message = "floorplan is required")
    @Size(max = 100, message = "floorplan cannot exceed 100 characters")
    String floorplan,
    Long economicalPrice,
    Long standardPrice,
    Long vipPrice,
    Long standingPrice
) {}