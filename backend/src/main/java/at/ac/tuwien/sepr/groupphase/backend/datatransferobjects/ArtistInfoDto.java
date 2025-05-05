package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO representing an artist and their associated events.
 */
public record ArtistInfoDto(
    @NotNull Long artistId,
    List<String> imageUrls,
    @NotNull List<@Valid EventInfoDto> events,
    String artistFirstName,
    String artistSecondName,
    String bandName,
    String stageName
) {}
