package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
public class RegistrationValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Validates a owner before creating, ensuring all fields meet constraints.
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

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation of owners for creation failed", validationErrors);
        }
    }
}
