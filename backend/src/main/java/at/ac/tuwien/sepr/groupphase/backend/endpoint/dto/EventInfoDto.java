package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO representing a single event.
 */
public record EventInfoDto(
    @NotBlank String title,
    @NotBlank String summary,
    @NotNull LocalDate date,
    @Min(1) int duration,
    List<Artist> artists,
    @NotNull Long eventId,
    // @Valid FloorplanDto floorplan,
    @NotNull List<@Valid Performance> performances
) {}