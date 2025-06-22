package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import jakarta.validation.constraints.NotBlank;

import java.util.Date;


/**
 * DTO representing a single event.
 */
public record EventInfoDto(
    @NotBlank String name,
    @NotBlank Date startDate,
    @NotBlank Date endDate,
    @NotBlank Artist firstArtist
) {}