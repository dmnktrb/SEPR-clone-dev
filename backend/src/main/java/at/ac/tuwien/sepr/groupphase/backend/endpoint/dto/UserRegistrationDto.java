package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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

    String city,

    String street,

    @Nullable
    @Pattern(regexp = "^$|^[0-9]{1,5}([a-zA-Z]{0,2})?([/\\- ][0-9a-zA-Z]{1,4})?$",
        message = "Invalid house number format")
    String houseNr,

    @Max(value = 99999, message = "Zip code must be at most 99999")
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
            + ", city='" + city + '\''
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
        private String city;
        private String street;
        private String houseNr;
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


        public UserRegistrationDtoBuilder withCity(String city) {
            this.city = city;
            return this;
        }

        public UserRegistrationDtoBuilder withStreet(String street) {
            this.street = street;
            return this;
        }

        public UserRegistrationDtoBuilder withHouseNr(String houseNr) {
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
                city,
                street,
                houseNr,
                zipCode,
                country
            );
        }
    }
}