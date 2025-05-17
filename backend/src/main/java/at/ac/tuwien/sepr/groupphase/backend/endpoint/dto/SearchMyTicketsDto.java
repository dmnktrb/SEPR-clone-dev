package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record SearchMyTicketsDto(
    String email,
    String input,
    String category
) {
}
