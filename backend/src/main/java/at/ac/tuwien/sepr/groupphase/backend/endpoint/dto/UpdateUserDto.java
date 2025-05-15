package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.Valid;

/**
 * DTO used to update user profile.
 *
 * @param newInfo Complete user registration info, even if some fields remain unchanged
 */
public record UpdateUserDto(
    @Valid UserRegistrationDto newInfo
) {}
