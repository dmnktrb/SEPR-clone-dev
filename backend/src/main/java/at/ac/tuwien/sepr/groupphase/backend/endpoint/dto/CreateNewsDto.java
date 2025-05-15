package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.Valid;

/**
 * DTO used by admins to create or update news.
 */
public record CreateNewsDto(
    @Valid SimpleNewsPageDto createdNews,
    boolean isDraft
) {}
