package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO representing a single performance linked to an event.
 */
public record PerformanceInfoDto(
    @NotNull Long performanceId,
    @NotNull LocalDateTime startDate,
    @NotNull LocalDateTime endDate,
    @Min(0) Long price,
    @NotNull Long eventId,
    @NotNull Long venueId,
    @NotBlank String fullText

) {}
