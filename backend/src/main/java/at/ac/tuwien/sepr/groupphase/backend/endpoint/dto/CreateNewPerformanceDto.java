package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

/**
 * DTO used to create a new event by an admin.
 */
public record CreateNewPerformanceDto(
    LocalDateTime startDate,
    LocalDateTime endDate,
    Long venueId,
    Long economicalPrice,
    Long standardPrice,
    Long vipPrice,
    Long standingPrice
) {}