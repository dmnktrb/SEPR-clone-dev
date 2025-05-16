package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for user data.
 */
public record UserDataDto(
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

    @Pattern(
        regexp = "^[A-ZÄÖÜ][a-zäöüßA-ZÄÖÜ\\-'. ]{1,49}$",
        message = "Invalid city name format"
    )
    String city,

    @Pattern(
        regexp = "^[A-ZÄÖÜa-zäöüß0-9][A-Za-zÄÖÜäöüß0-9 '\\-.]{1,49}$",
        message = "Invalid street name format"
    )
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
        return "UserDataDto["
            + "firstName='" + firstName + '\''
            + ", lastName='" + lastName + '\''
            + ", email='" + email + '\''
            + ", city='" + city + '\''
            + ", street='" + street + '\''
            + ", houseNr=" + houseNr
            + ", zipCode=" + zipCode
            + ", country='" + country + '\''
            + ']';
    }
}
