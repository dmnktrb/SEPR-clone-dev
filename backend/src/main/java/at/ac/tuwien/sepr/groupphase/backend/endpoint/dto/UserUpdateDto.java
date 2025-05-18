package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for user profile update without password fields.
 */
public record UserUpdateDto(
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    String firstName,

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    String lastName,

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    String email,

    // Optional address fields
    String street,

    @Pattern(regexp = "^[0-9]{1,5}([a-zA-Z]{0,2})?([/\\- ][0-9a-zA-Z]{1,4})?$",
        message = "Invalid house number format")
    String houseNr,

    @Max(value = 9999, message = "Zip code must be at most 9999")
    Integer zipCode,

    @Size(max = 100, message = "Country cannot exceed 100 characters")
    String country
) {
    @Override
    public String toString() {
        return "UserUpdateDto["
            + "firstName='" + firstName + '\''
            + ", lastName='" + lastName + '\''
            + ", email='" + email + '\''
            + ", street='" + street + '\''
            + ", houseNr=" + houseNr
            + ", zipCode=" + zipCode
            + ", country='" + country + '\''
            + ']';
    }
}
