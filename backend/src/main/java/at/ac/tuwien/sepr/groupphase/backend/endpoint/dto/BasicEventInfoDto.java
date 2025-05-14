package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BasicEventInfoDto(
    @NotBlank String title,
    @NotBlank String summary,
    @NotNull Long id
){}
