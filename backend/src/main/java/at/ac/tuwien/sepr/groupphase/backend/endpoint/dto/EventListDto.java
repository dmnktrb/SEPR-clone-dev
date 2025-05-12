package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDate;

public record EventListDto(
    Long id,
    String name,
    String description
) {
}
