package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;

/**
 * DTO used to search for events by metadata.
 */
public record SearchForEventsDto(
    String name,
    Integer duration,
    String content
) {}