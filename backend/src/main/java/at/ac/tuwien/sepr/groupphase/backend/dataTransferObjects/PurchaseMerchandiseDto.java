package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO used to purchase merchandise.
 */
public record PurchaseMerchandiseDto(
    @NotNull Long merchId,
    @Min(1) int quantity,
    boolean usePoints
) {}