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
        return "UserRegistrationDto["
            + "firstName='" + firstName + '\''
            + ", lastName='" + lastName + '\''
            + ", email='" + email + '\''
            + ", street='" + street + '\''
            + ", houseNr=" + houseNr
            + ", zipCode=" + zipCode
            + ", country='" + country + '\''
            + ']';
    }

    public static UserUpdateDtoBuilder builder() {
        return new UserUpdateDtoBuilder();
    }

    public static final class UserUpdateDtoBuilder {
        private String firstName;
        private String lastName;
        private String email;
        private String street;
        private String houseNr;
        private Integer zipCode;
        private String country;

        private UserUpdateDtoBuilder() {
        }

        public UserUpdateDtoBuilder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UserUpdateDtoBuilder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UserUpdateDtoBuilder withEmail(String email) {
            this.email = email;
            return this;
        }

        public UserUpdateDtoBuilder withStreet(String street) {
            this.street = street;
            return this;
        }

        public UserUpdateDtoBuilder withHouseNr(String houseNr) {
            this.houseNr = houseNr;
            return this;
        }

        public UserUpdateDtoBuilder withZipCode(Integer zipCode) {
            this.zipCode = zipCode;
            return this;
        }

        public UserUpdateDtoBuilder withCountry(String country) {
            this.country = country;
            return this;
        }

        public UserUpdateDto build() {
            return new UserUpdateDto(
                firstName,
                lastName,
                email,
                street,
                houseNr,
                zipCode,
                country
            );
        }
    }
}
