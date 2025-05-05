package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;

import jakarta.validation.Valid;

/**
 * DTO used by admins to create or update news.
 */
public record CreateNewsDto(
    @Valid NewsInfoDto createdNews,
    boolean isDraft
) {}
