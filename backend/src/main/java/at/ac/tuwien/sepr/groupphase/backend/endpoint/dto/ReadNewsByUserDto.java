package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO representing a List of News that the user already read.
 */
public record ReadNewsByUserDto(
    @NotNull long id,
    @NotNull List<NewsPageCreationResponseDto> readNews
) {
}


