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
    @NotNull String title,
    @NotNull LocalDateTime date, //startDate
    @NotNull LocalDateTime endDate,
    @Min(0) Long minAvailablePrice,
    @NotNull String venue,
    @NotNull String floorplanName,
    @NotNull Long economicalPrice,
    @NotNull Long standardPrice,
    @NotNull Long vipPrice,
    @NotNull Long standingPrice
) {}
