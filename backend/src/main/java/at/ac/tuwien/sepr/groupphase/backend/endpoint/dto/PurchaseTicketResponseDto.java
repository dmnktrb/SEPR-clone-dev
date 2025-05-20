package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import java.util.List;
import java.util.UUID;

/**
 * DTO containing download URL and reservation number after ticket action.
 */
public record PurchaseTicketResponseDto(
    List<UUID> uuids
) {}