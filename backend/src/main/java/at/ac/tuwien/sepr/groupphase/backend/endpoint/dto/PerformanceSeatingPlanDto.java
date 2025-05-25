package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record PerformanceSeatingPlanDto(
    @NotNull String title,
    @NotNull LocalDateTime date, //startDate
    @NotNull LocalDateTime endDate,
    @NotNull String venue,
    @NotNull String floorplanName,
    @NotNull Long economicalPrice,
    @NotNull Long standardPrice,
    @NotNull Long vipPrice,
    @NotNull Long standingPrice,
    @NotNull int numberOfCols,
    @NotNull int numberOfRows,
    @NotNull int endVipRow,
    @NotNull int endStandardRow,
    @NotNull int endEconomicalRow
) {
}
