package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO representing an artist and their associated events.
 */
public record ArtistInfoDto(
    @NotNull Long id,
    @NotNull List<@Valid EventInfoDto> events,
    @NotNull String artistName,
    String firstName,
    String secondName


) {}
