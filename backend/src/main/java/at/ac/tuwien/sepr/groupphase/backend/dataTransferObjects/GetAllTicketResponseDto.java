package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * DTO representing grouped ticket information for a user.
 */
public record GetAllTicketResponseDto(
    //@NotNull List<@Valid Ticket> pastTickets,
    //@NotNull List<@Valid Ticket> upcomingTickets,
    //@NotNull List<@Valid Ticket> reservedTickets
) {}
