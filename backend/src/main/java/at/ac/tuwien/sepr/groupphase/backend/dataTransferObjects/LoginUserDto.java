package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO used for user login.
 *
 * @param email User email
 * @param password Raw password
 */
public record LoginUserDto(
    @Email @NotBlank String email,
    @NotBlank String password
) {}