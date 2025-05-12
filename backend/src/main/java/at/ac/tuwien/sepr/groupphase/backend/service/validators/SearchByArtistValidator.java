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
     * @param searchByArtistDto information about the artist who is being used as filter
     */
    public void validateSearchForEventsByArtists(SearchByArtistDto searchByArtistDto) throws ValidationException {
        LOGGER.info("Validating search for events by artists");

        List<String> validationErrors = new ArrayList<>();

        LOGGER.info("Validating at least one parameter is given");
        if (isBlank(searchByArtistDto.artistFirstName())
            && isBlank(searchByArtistDto.artistSecondName())
            && isBlank(searchByArtistDto.bandName())
            && isBlank(searchByArtistDto.stageName())) {
            validationErrors.add("Please enter at least one search parameter.");
        }

        LOGGER.info("Validating search parameters dont exceed 100 characters");
        if (searchByArtistDto.stageName() != null && searchByArtistDto.stageName().length() > 100) {
            validationErrors.add("Stage name must be shorter than 100 characters.");
        }
        if (searchByArtistDto.artistFirstName() != null && searchByArtistDto.artistFirstName().length() > 100) {
            validationErrors.add("First name must be shorter than 100 characters.");
        }
        if (searchByArtistDto.artistSecondName() != null && searchByArtistDto.artistSecondName().length() > 100) {
            validationErrors.add("Second name must be shorter than 100 characters.");
        }
        if (searchByArtistDto.bandName() != null && searchByArtistDto.bandName().length() > 100) {
            validationErrors.add("Band name must be shorter than 100 characters.");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Validation failed due to following errors: ", validationErrors);
        }

    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
