package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;


import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RegistrationValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final Set<String> validCountries = Set.of(
        "Afghanistan", "Albania", "Algeria", "American Samoa", "Andorra", "Angola", "Anguilla",
            "Antarctica", "Antigua and Barbuda", "Argentina", "Armenia", "Aruba", "Australia", "Austria",
            "Azerbaijan", "Bahamas", "Bahrain", "Bangladesh", "Barbados", "Belarus", "Belgium", "Belize",
            "Benin", "Bermuda", "Bhutan", "Bolivia", "Bosnia and Herzegovina", "Botswana", "Brazil",
            "British Indian Ocean Territory", "Brunei", "Bulgaria", "Burkina Faso", "Burundi", "Cabo Verde",
            "Cambodia", "Cameroon", "Canada", "Cayman Islands", "Central African Republic", "Chad", "Chile",
            "China", "Christmas Island", "Cocos (Keeling) Islands", "Colombia", "Comoros", "Congo",
            "Congo (Democratic Republic)", "Cook Islands", "Costa Rica", "Croatia", "Cuba", "Cyprus",
            "Czechia", "Denmark", "Djibouti", "Dominica", "Dominican Republic", "Ecuador", "Egypt",
            "El Salvador", "Equatorial Guinea", "Eritrea", "Estonia", "Eswatini", "Ethiopia",
            "Falkland Islands", "Faroe Islands", "Fiji", "Finland", "France", "French Guiana",
            "French Polynesia", "French Southern Territories", "Gabon", "Gambia", "Georgia", "Germany",
            "Ghana", "Gibraltar", "Greece", "Greenland", "Grenada", "Guadeloupe", "Guam", "Guatemala",
            "Guernsey", "Guinea", "Guinea-Bissau", "Guyana", "Haiti", "Honduras", "Hong Kong", "Hungary",
            "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", "Isle of Man", "Israel", "Italy",
            "Ivory Coast", "Jamaica", "Japan", "Jersey", "Jordan", "Kazakhstan", "Kenya", "Kiribati",
            "Kuwait", "Kyrgyzstan", "Laos", "Latvia", "Lebanon", "Lesotho", "Liberia", "Libya",
            "Liechtenstein", "Lithuania", "Luxembourg", "Macao", "Madagascar", "Malawi", "Malaysia",
            "Maldives", "Mali", "Malta", "Marshall Islands", "Martinique", "Mauritania", "Mauritius",
            "Mayotte", "Mexico", "Micronesia", "Moldova", "Monaco", "Mongolia", "Montenegro", "Montserrat",
            "Morocco", "Mozambique", "Myanmar", "Namibia", "Nauru", "Nepal", "Netherlands",
            "New Caledonia", "New Zealand", "Nicaragua", "Niger", "Nigeria", "Niue", "Norfolk Island",
            "North Korea", "North Macedonia", "Northern Mariana Islands", "Norway", "Oman", "Pakistan",
            "Palau", "Palestine", "Panama", "Papua New Guinea", "Paraguay", "Peru", "Philippines",
            "Pitcairn Islands", "Poland", "Portugal", "Puerto Rico", "Qatar", "Réunion", "Romania",
            "Russia", "Rwanda", "Saint Barthélemy", "Saint Helena", "Saint Kitts and Nevis", "Saint Lucia",
            "Saint Martin", "Saint Pierre and Miquelon", "Saint Vincent and the Grenadines", "Samoa",
            "San Marino", "São Tomé and Príncipe", "Saudi Arabia", "Senegal", "Serbia", "Seychelles",
            "Sierra Leone", "Singapore", "Slovakia", "Slovenia", "Solomon Islands", "Somalia",
            "South Africa", "South Georgia and the South Sandwich Islands", "South Korea", "South Sudan",
            "Spain", "Sri Lanka", "Sudan", "Suriname", "Svalbard and Jan Mayen", "Sweden", "Switzerland",
            "Syria", "Taiwan", "Tajikistan", "Tanzania", "Thailand", "Timor-Leste", "Togo", "Tokelau",
            "Tonga", "Trinidad and Tobago", "Tunisia", "Turkey", "Turkmenistan", "Tuvalu", "Uganda",
            "Ukraine", "United Arab Emirates", "United Kingdom", "United States", "Uruguay", "Uzbekistan",
            "Vanuatu", "Vatican City", "Venezuela", "Vietnam", "Western Sahara", "Yemen", "Zambia", "Zimbabwe");


    /**
     * Validates an owner before creating, ensuring all fields meet constraints.
     *
     * @param data the owner that need to be validated
     * @throws ValidationException if a field does not meet its contraint
     */
    public void validateForRegistration(UserRegistrationDto data) throws ValidationException {

        LOGGER.trace("validateForRegistration({})", data);
        List<String> validationErrors = new ArrayList<>();

        if (!data.password().equals(data.confirmPassword())) {
            validationErrors.add("Password does not match field 'Confirm password'");
        }

        // Country validation (if provided)
        if (data.country() != null && !data.country().isBlank()) {
            if (!validCountries.contains(data.country())) {
                validationErrors.add("Invalid country: " + data.country());
            }
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of user for registration failed", validationErrors);
        }
    }

    /**
     * Validates an owner before updating profile, ensuring all fields meet constraints.
     *
     * @param data the owner that need to be validated
     * @throws ValidationException if a field does not meet its contraint
     */
    public void validateForUpdatingProfile(UserUpdateDto data) throws ValidationException {

        LOGGER.trace("validateForUpdateProfile({})", data);
        List<String> validationErrors = new ArrayList<>();

        // Country validation (if provided)
        if (data.country() != null && !data.country().isBlank()) {
            if (!validCountries.contains(data.country())) {
                validationErrors.add("Invalid country: " + data.country());
            }
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of user for registration failed", validationErrors);
        }
    }

    /**
     * Validates the SearchForUserDto for logical correctness.
     *
     * @param dto the DTO to validate
     * @throws ValidationException if validation fails
     */
    public void validateForFilter(SearchForUserDto dto) throws ValidationException {
        LOGGER.trace("validateForFilter({})", dto);
        List<String> validationErrors = new ArrayList<>();

        if (dto == null) {
            validationErrors.add("Search DTO must not be null");
            throw new ValidationException("Invalid user search", validationErrors);
        }

        if (dto.email() != null && dto.email().trim().isEmpty()) {
            validationErrors.add("Email must not be empty if provided");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Invalid user search", validationErrors);
        }
    }


}
