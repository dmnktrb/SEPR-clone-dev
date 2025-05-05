package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;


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