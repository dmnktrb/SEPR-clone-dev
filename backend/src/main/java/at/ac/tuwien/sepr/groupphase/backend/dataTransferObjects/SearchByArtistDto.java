package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;


/**
 * DTO used to search for artists.
 */
public record SearchByArtistDto(
    String artistFirstName,
    String artistSecondName,
    String bandName,
    String stageName
) {}