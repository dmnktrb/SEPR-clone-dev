package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


/**
 * DTO used to search for events by metadata.
 */
public record SearchForEventsDto(
    String name,
    Integer duration,
    String content,
    String type
) {}