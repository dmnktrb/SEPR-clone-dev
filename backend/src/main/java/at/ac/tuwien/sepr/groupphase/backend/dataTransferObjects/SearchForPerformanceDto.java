package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;


import java.time.LocalDate;

/**
 * DTO used to search for performances by filters.
 */
public record SearchForPerformanceDto(
    LocalDate date,
    Long price,
    Long eventId,
    Long venueId
) {}