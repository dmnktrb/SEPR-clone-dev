package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

/**
 * Data Transfer Object for user registration implemented as a record.
 */
public record UserRegistrationDto(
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

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    String password,

    @NotBlank(message = "Password confirmation is required")
    String confirmPassword,

    // Optional address fields
    String street,
    @Positive(message = "House number must be positive")
    @Max(value = 9999, message = "House number cannot exceed 9999")
    Integer houseNr,

    @Pattern(
        regexp = "^\\d{4,5}$", // Covers 4-5 digit ZIPs (e.g., Austria: 4, US: 5)
        message = "ZIP code must be 4 or 5 digits"
    )
    Integer zipCode,

    @Size(max = 100, message = "Country cannot exceed 100 characters")
    String country
) {
    /**
     * Custom toString method to hide sensitive information.
     */
    @Override
    public String toString() {
        return "UserRegistrationDto["
            + "firstName='" + firstName + '\''
            + ", lastName='" + lastName + '\''
            + ", email='" + email + '\''
            + ", password='[PROTECTED]'"
            + ", confirmPassword='[PROTECTED]'"
            + ", street='" + street + '\''
            + ", houseNr=" + houseNr
            + ", zipCode=" + zipCode
            + ", country='" + country + '\''
            + ']';
    }

    public static UserRegistrationDtoBuilder builder() {
        return new UserRegistrationDtoBuilder();
    }

    public static final class UserRegistrationDtoBuilder {
        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private String confirmPassword;
        private String street;
        private Integer houseNr;
        private Integer zipCode;
        private String country;

        private UserRegistrationDtoBuilder() {
        }

        public UserRegistrationDtoBuilder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UserRegistrationDtoBuilder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UserRegistrationDtoBuilder withEmail(String email) {
            this.email = email;
            return this;
        }

        public UserRegistrationDtoBuilder withPassword(String password) {
            this.password = password;
            return this;
        }

        public UserRegistrationDtoBuilder withConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
            return this;
        }

        public UserRegistrationDtoBuilder withStreet(String street) {
            this.street = street;
            return this;
        }

        public UserRegistrationDtoBuilder withHouseNr(Integer houseNr) {
            this.houseNr = houseNr;
            return this;
        }

        public UserRegistrationDtoBuilder withZipCode(Integer zipCode) {
            this.zipCode = zipCode;
            return this;
        }

        public UserRegistrationDtoBuilder withCountry(String country) {
            this.country = country;
            return this;
        }

        public UserRegistrationDto build() {
            return new UserRegistrationDto(
                firstName,
                lastName,
                email,
                password,
                confirmPassword,
                street,
                houseNr,
                zipCode,
                country
            );
        }
    }
}