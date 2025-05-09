package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import java.time.LocalDate;

/**
 * DTO used to search for performances by filters.
 */
public record SearchForPerformanceDto(
    LocalDate startDate,
    LocalDate endDate,
    Long price,
    Long eventId,
    Long venueId
) {}