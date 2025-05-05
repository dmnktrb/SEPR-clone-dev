package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Response wrapper DTO for a list of events.
 *
 * @param events All upcoming or filtered events
 */
public record GetEventInfoResponseDto(
    @NotNull List<@Valid EventInfoDto> events
) {}