package at.ac.tuwien.sepr.groupphase.backend.service.validators;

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

    private static final String COUNTRY_API_URL = "https://restcountries.com/v3.1/all";

    private Set<String> validCountries = null;

    /*
     * Fetches a list of country names from the REST API https://restcountries.com/v3.1/all.
     *
     * @param restTemplate the RestTemplate used to perform the HTTP request
     * @return a list of country names (in English), or an empty list if an error occurs
     */
    private void loadValidCountries() {
        if (validCountries != null) {
            return;
        }

        try {
            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(COUNTRY_API_URL, String.class);

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(response);

            Set<String> countrySet = new HashSet<>();
            for (JsonNode country : root) {
                String name = country.path("name").path("common").asText(null);
                if (name != null && !name.isBlank()) {
                    countrySet.add(name);
                }
            }

            validCountries = countrySet;
            LOGGER.info("Loaded {} countries from API", validCountries.size());

        } catch (Exception e) {
            LOGGER.error("Failed to load countries from API: {}", e.getMessage());
            validCountries = Set.of(); // fallback to empty list
        }
    }


    /**
     * Validates an owner before creating, ensuring all fields meet constraints.
     *
     * @param data the owner that need to be validated
     * @throws ValidationException if a field does not meet its contraint
     */
    public void validateForRegistration(UserRegistrationDto data) throws ValidationException {

        LOGGER.trace("validateForRegistration({})", data);
        loadValidCountries();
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
        loadValidCountries();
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
}
