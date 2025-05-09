package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class PerformanceValidator {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public void validateForSearch(SearchForPerformanceDto filters) throws ValidationException {
        LOG.debug("Validating performance search filters: {}", filters);
        List<String> errors = new ArrayList<>();

        // Date validation
        if (filters.startDate() != null && filters.endDate() != null) {
            if (filters.startDate().isAfter(filters.endDate())) {
                errors.add("Start date must be before or equal to end date");
            }
            if (filters.startDate().isBefore(LocalDate.now())) {
                errors.add("Start date cannot be in the past");
            }
        } else if (filters.startDate() != null && filters.startDate().isBefore(LocalDate.now())) {
            errors.add("Start date cannot be in the past");
        }

        // Price validation
        if (filters.price() != null) {
            if (filters.price() < 0) {
                errors.add("Price cannot be negative");
            }
            if (filters.price() > 100000) { // Example upper limit (1000.00 in currency)
                errors.add("Maximum price limit exceeded");
            }
        }

        // ID validation
        if (filters.eventId() != null && filters.eventId() <= 0) {
            errors.add("Event ID must be positive");
        }
        if (filters.venueId() != null && filters.venueId() <= 0) {
            errors.add("Venue ID must be positive");
        }

        if (!errors.isEmpty()) {
            LOG.warn("Validation failed with {} errors: {}", errors.size(), errors);
            throw new ValidationException("Invalid performance search parameters", errors);
        }

        LOG.debug("Validation successful");
    }
}
