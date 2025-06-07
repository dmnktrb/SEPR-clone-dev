package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

public record MerchInfoDto(
    @NotNull Long merchId,
    @NotNull Long price,
    @NotNull boolean isReward,
    @NotNull String name,
    @NotNull String description,
    String artistName
) {
}
