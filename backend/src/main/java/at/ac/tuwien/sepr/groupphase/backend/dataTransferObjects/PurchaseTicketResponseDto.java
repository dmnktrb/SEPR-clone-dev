package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO containing download URL and reservation number after ticket action.
 */
public record PurchaseTicketResponseDto(
    @NotBlank String downloadUrl,
    Long reservationNumber
) {}