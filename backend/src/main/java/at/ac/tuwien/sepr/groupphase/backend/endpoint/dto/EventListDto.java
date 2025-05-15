package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record EventListDto(
    Long id,
    String name,
    String artist,
    String description
) {
}
