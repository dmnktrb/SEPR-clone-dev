package at.ac.tuwien.sepr.groupphase.backend.dataTransferObjects;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO used to register a new user (for customers or administrators).
 *
 * @param firstName First name of the user
 * @param lastName Last name of the user
 * @param password Raw password (will be hashed server-side)
 * @param mail Email address (must be valid format)
 */
// * @param address Optional user address
// * @param paymentDetails Optional payment details
public record RegisterUserDto(
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotBlank String password,
    @Email @NotBlank String mail
    //Address address,
    //PaymentDetails paymentDetails
) {}
