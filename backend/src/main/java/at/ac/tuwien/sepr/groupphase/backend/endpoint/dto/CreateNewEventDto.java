package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO used to create a new event by an admin.
 */
public record CreateNewEventDto(
    @NotNull(message = "name is required")
    @Size(max = 255, message = "name cannot exceed 100 characters")
    String name,
    @NotNull(message = "category is required")
    Category category,
    @NotNull(message = "description is required")
    @Size(max = 1500, message = "name cannot exceed 1500 characters")
    String description,
    @Valid
    @NotNull(message = "performance is required")
    @NotEmpty(message = "At least one artistId is required")
    List<CreateNewPerformanceDto> performances,
    byte[] image,
    String mediaType
) {}