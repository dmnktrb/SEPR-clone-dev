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
    @NotNull(message = "category is required")
    Category category,
    @NotNull(message = "description is required")
    String description,

    @NotNull(message = "startDate is required")
    LocalDate startDate,
    @NotNull (message = "endDate is required")
    LocalDate endDate,
    @Valid
    @NotNull(message = "performance is required")
    List<CreateNewPerformanceDto> performances,
    String stageName,
    byte[] image,
    String mediaType
) {}