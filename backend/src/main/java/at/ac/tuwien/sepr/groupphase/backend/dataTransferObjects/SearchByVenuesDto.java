package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;


/**
 * DTO used to search for venues.
 */
public record SearchByVenuesDto(
    String name,
    String street,
    String city,
    String country,
    String zip
) {}