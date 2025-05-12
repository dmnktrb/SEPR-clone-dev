package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.SearchByArtistValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.*;

@ActiveProfiles("test")
class SearchByArtistValidatorUnitTest {

    //    private SearchByArtistValidator validator;

    //     @BeforeEach
    // void setUp() {
    // validator = new SearchByArtistValidator();
    // }

    // /**
    //  * Tests that validation passes when at least one field is filled.
    // */
    // @Test
    // void validate_shouldPass_whenAtLeastOneFieldIsFilled() {
    //    SearchByArtistDto dto = new SearchByArtistDto("John", "", "");
    //    assertThatCode(() -> validator.validateSearchForEventsByArtists(dto))
    //         .doesNotThrowAnyException();
    // }

    //   /**
    //   * Tests that validation fails when all fields are blank or null.
    //   */
    //   @Test
    //    void validate_shouldThrow_whenAllFieldsAreBlank() {
    //        SearchByArtistDto dto = new SearchByArtistDto(" ", null, "");
    //        assertThatThrownBy(() -> validator.validateSearchForEventsByArtists(dto))
    //            .isInstanceOf(ValidationException.class)
    //            .hasMessageContaining("Please enter at least one search parameter.");
    //   }

    //  /**
    //    * Tests that validation fails when the stage name exceeds the maximum allowed length.
    //    */
    //   @Test
    //  void validate_shouldThrow_whenStageNameIsTooLong() {
    //      String longName = "x".repeat(101);
    //      SearchByArtistDto dto = new SearchByArtistDto(longName, null, null);
    //       assertThatThrownBy(() -> validator.validateSearchForEventsByArtists(dto))
    //          .isInstanceOf(ValidationException.class)
    //           .hasMessageContaining("First name must be shorter than 100 characters.");
    //   }

}
