package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

public record FloorplanListDto(
    @NotNull(message = "Name cannot be null")
    String name
) {
}
