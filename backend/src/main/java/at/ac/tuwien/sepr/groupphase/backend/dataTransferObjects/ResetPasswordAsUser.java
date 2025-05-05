package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO used for users initiating a password reset.
 */
public record ResetPasswordAsUser(
    @Email @NotBlank String mail
) {}