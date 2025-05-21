package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
public class EventValidator {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Validate a event for creation.
     *
     * @param eventDto the newspage being created
     * @throws ValidationException if the event violates constraints
     */
    public void validateForCreation(CreateNewEventDto eventDto) throws ValidationException {
        LOG.debug("validateForCreation " + eventDto);
        List<String> validationErrors = new ArrayList<>();

        int counter = 0;
        for (CreateNewPerformanceDto performanceDto : eventDto.performances()) {
            if (performanceDto.startDate().isAfter(performanceDto.endDate()) || performanceDto.startDate().isEqual(performanceDto.endDate())) {
                validationErrors.add("Start date in performance at index " + counter +  "must be before end date");
            }
            ++counter;
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Creation of Newspage failed ", validationErrors);
        }
    }
}
