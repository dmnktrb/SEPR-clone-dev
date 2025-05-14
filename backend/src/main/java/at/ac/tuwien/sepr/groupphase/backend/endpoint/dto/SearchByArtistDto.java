package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


/**
 * DTO used to search for artists.
 */
public record SearchByArtistDto(
    Long id,
    String firstname,
    String lastname,
    String artistname
) {}