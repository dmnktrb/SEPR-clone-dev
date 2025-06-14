package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Dto used by the merch filter to get tailored merch suggestions.
 */
public record SearchForMerchDto(
    String productName,
    String artistName,
    Long maxPrice,
    String category,
    @NotNull boolean isReward
) {
}
