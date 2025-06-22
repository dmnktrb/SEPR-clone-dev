package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.SearchByArtistValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
class SearchByArtistValidatorUnitTest {

    private SearchByArtistValidator validator;

    @BeforeEach
    void setUp() {
        validator = new SearchByArtistValidator();
    }

    @Test
    void validInput_shouldNotThrowException() {
        SearchByArtistDto dto = new SearchByArtistDto(null, "John", "Doe", "Johnny");
        assertThatCode(() -> validator.validateSearchForEventsByArtists(dto)).doesNotThrowAnyException();
    }

    @Test
    void inputWithLongFirstName_shouldThrowValidationException() {
        String longName = "A".repeat(101);
        SearchByArtistDto dto = new SearchByArtistDto(null, longName, "Doe", "Johnny");

        assertThatThrownBy(() -> validator.validateSearchForEventsByArtists(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("First name must be shorter than 100 characters.");
    }

    @Test
    void inputWithLongLastName_shouldThrowValidationException() {
        String longName = "B".repeat(101);
        SearchByArtistDto dto = new SearchByArtistDto(null, "John", longName, "Johnny");

        assertThatThrownBy(() -> validator.validateSearchForEventsByArtists(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Last name must be shorter than 100 characters.");
    }

    @Test
    void inputWithLongArtistName_shouldThrowValidationException() {
        String longName = "C".repeat(101);
        SearchByArtistDto dto = new SearchByArtistDto(null, "John", "Doe", longName);

        assertThatThrownBy(() -> validator.validateSearchForEventsByArtists(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Artist name must be shorter than 100 characters.");
    }

    @Test
    void inputWithMultipleViolations_shouldListAllErrors() {
        String longName = "X".repeat(101);
        SearchByArtistDto dto = new SearchByArtistDto(null, longName, longName, longName);

        assertThatThrownBy(() -> validator.validateSearchForEventsByArtists(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("First name must be shorter than 100 characters.")
            .hasMessageContaining("Last name must be shorter than 100 characters.")
            .hasMessageContaining("Artist name must be shorter than 100 characters.");
    }
}
