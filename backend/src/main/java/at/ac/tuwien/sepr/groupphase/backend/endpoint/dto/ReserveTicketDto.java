package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record ReserveTicketDto(
    List<CreateTicketDto> createTicketDtos
) {
}
