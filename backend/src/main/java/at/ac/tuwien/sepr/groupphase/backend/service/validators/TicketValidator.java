package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Class used to validate the search input of the search by Events
 */
@Component
public class TicketValidator {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public void validateForSearch(SearchMyTicketsDto searchForEventsDto) throws ValidationException {
        LOG.debug("Validating ticket search filters: {}", searchForEventsDto);
        List<String> errors = new ArrayList<>();

        if (searchForEventsDto.input() != null && searchForEventsDto.input().matches(".*[%_].*")) {
            errors.add("Input must not contain SQL wildcard characters like % or _.");
        }

        if(searchForEventsDto.input() != null  && searchForEventsDto.input().length() > 255) {
            errors.add("Input is not allowed to be longer than 255 characters");
        }

        List<String> validCategories = List.of("PAYED", "ALL", "RESERVED", "CANCELLED");
        if(!validCategories.contains(searchForEventsDto.category().trim().toUpperCase())) {
            errors.add("Filter is not possible");
        }

        if (searchForEventsDto.email() == null) {
            errors.add("Email must not be null.");
        }

        if (searchForEventsDto.email() != null && searchForEventsDto.email().trim().isEmpty()) {
            errors.add("Email must not be empty.");
        }

        if (searchForEventsDto.email() != null && searchForEventsDto.email().length() > 255) {
            errors.add("Email must not be longer than 255 characters.");
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        if (searchForEventsDto.email() != null && !searchForEventsDto.email().matches(emailRegex)) {
            errors.add("Email format is invalid.");
        }


        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed due to the following errors:", errors);
        }


        LOG.debug("Validation successful");
    }
}
