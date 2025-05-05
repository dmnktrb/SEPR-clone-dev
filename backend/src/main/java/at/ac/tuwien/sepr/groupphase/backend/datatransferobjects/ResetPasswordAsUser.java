package at.ac.tuwien.sepr.groupphase.backend.datatransferobjects;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO used for users initiating a password reset.
 */
public record ResetPasswordAsUser(
    @Email @NotBlank String mail
) {}