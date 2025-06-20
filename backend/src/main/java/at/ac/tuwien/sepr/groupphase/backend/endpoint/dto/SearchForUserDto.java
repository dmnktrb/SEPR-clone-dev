package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record SearchForUserDto(
    String email,
    Boolean admin,
    Boolean banned
) {}
