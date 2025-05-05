package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO representing a single performance linked to an event.
 */
public record PerformanceInfoDto(
    @NotNull Long performanceId,
    @NotNull LocalDate date,
    @Min(0) Long price,
    @NotNull Long eventId,
    @NotNull Long venueId,
    @NotBlank String fullText
) {}
