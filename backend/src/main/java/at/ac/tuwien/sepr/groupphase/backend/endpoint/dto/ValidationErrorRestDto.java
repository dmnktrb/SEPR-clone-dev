package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

/**
 * Represents a Data Transfer Object (DTO) for validation errors returned in REST responses.
 * This record encapsulates a summary message along with a list of specific validation errors.
 *
 * @param message The summary message
 * @param errors The specific validation errors
 */
public record ValidationErrorRestDto(
    String message,
    List<String> errors
) {
}
