package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class PerformanceValidator {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public void validateForSearch(SearchForPerformanceDto filters) throws ValidationException {
        List<String> errors = new ArrayList<>();

        if (filters == null) {
            errors.add("Filter can not be null");
        }

        LocalDate now = LocalDate.now();

        LocalDate startDate = filters.startDate();
        LocalDate endDate = filters.endDate();
        Long maxPrice = filters.price();
        Long eventId = filters.eventId();
        Long venueId = filters.venueId();

        // Date range consistency
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            errors.add("Start date must be before or equal to end date");
        }

        // No past dates allowed
        if (startDate != null && startDate.isBefore(now)) {
            errors.add("Start date cannot be in the past");
        }
        if (endDate != null && endDate.isBefore(now)) {
            errors.add("End date cannot be in the past");
        }

        // Price validation
        if (maxPrice != null && maxPrice < 0) {
            errors.add("Max price cannot be negative");
        }

        // ID validation
        if (eventId != null && eventId <= 0) {
            errors.add("Event ID must be positive");
        }
        if (venueId != null && venueId <= 0) {
            errors.add("Venue ID must be positive");
        }

        if(!errors.isEmpty()) {
            throw new ValidationException("Errors while validating filter parameters:", errors);
        }
    }
}
