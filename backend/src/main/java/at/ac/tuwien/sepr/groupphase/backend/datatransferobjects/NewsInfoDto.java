package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO representing a full news article or message.
 */
public record NewsInfoDto(
    @NotNull Long newsId,
    @NotBlank String fullText,
    List<String> imageUrls,
    String furtherDetails
) {}
