package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO representing a venue and the events hosted there.
 */
public record VenueInfoDto(
        @NotNull Long venueId,
        @NotBlank String name,
        @NotBlank String street,
        @NotBlank String city,
        @NotBlank String country,
        @NotBlank String zip,
        @NotNull List<@Valid EventInfoDto> events
    ) {
}