package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

/**
 * Class used to validate the search input of the search by artist search.
 */
@Component
public class SearchByArtistValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Validates a search for events when filtering by artists.
     *
     * @param dto information about the artist who is being used as filter
     */
    public void validateSearchForEventsByArtists(SearchByArtistDto dto) throws ValidationException {
        LOGGER.info("Validating search for events by artists");

        List<String> errors = new ArrayList<>();

        if (isBlank(dto.firstname()) && isBlank(dto.lastname()) && isBlank(dto.artistname())) {
            errors.add("Please enter at least one search parameter.");
        }

        if (dto.firstname() != null && dto.firstname().length() > 100) {
            errors.add("First name must be shorter than 100 characters.");
        }

        if (dto.lastname() != null && dto.lastname().length() > 100) {
            errors.add("Last name must be shorter than 100 characters.");
        }

        if (dto.artistname() != null && dto.artistname().length() > 100) {
            errors.add("Artist name must be shorter than 100 characters.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed due to the following errors:", errors);
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}
