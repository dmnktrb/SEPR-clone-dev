package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;


/**
 * DTO used to search for artists.
 */
public record SearchByArtistDto(
    String artistFirstName,
    String artistSecondName,
    String bandName,
    String stageName
) {}