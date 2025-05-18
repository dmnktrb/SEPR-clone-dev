package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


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

    //private final Set<String> VALID_COUNTRIES = new HashSet<>();

    /*
    Missing Bean for API

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

     */

    /*
     public RegistrationValidator(RestTemplate restTemplate) {
         List<String> countries = fetchCountriesFromApi(restTemplate);
         this.validCountries = new HashSet<>(countries);
     }
    */

    private static final Set<String> VALID_COUNTRIES =
        Arrays.stream(Locale.getISOCountries())
            .map(code -> new Locale("", code).getDisplayCountry(Locale.ENGLISH)) // Get full country name
            .collect(Collectors.toSet());



    /*
     * Fetches a list of country names from the REST API https://restcountries.com/v3.1/all.
     *
     * @param restTemplate the RestTemplate used to perform the HTTP request
     * @return a list of country names (in English), or an empty list if an error occurs
     */
    /*
   /*
    private List<String> fetchCountriesFromApi(RestTemplate restTemplate) {
        try {
            String url = "https://restcountries.com/v3.1/all";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(response.getBody());

            List<String> countryNames = new ArrayList<>();
            for (JsonNode country : root) {
                String commonName = country.path("name").path("common").asText(null);
                if (commonName != null) {
                    countryNames.add(commonName);
                }
            }
            return countryNames;
        } catch (Exception e) {
            LOGGER.error("Error fetching countries: {}", e.getMessage());
            return List.of(); // Fallback: leer
        }
    }
    */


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
            if (!VALID_COUNTRIES.contains(data.country())) {
                validationErrors.add("Invalid country: " + data.country());
            }
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of user for registration failed", validationErrors);
        }
    }
}
