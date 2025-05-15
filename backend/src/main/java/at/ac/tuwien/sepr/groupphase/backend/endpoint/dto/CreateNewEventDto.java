package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO used to create a new event by an admin.
 */
public record CreateNewEventDto(
    @NotNull(message = "name is required")
    String name,
    Category category,
    String description,

    @NotNull(message = "startDate is required")
    LocalDate startDate,
    @NotNull (message = "endDate is required")
    LocalDate endDate,
    @NotNull(message = "performance is required")
    List<CreateNewPerformanceDto> performances,
    String stageName,
    byte[] image,
    String mediaType
) {}