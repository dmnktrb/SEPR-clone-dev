package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;


import jakarta.validation.Valid;

/**
 * DTO used to create a new event by an admin.
 */
public record CreateNewEventDto(
    @Valid EventInfoDto eventInfo,
    @Valid FloorplanDto floorplan,
    boolean isDraft
) {}