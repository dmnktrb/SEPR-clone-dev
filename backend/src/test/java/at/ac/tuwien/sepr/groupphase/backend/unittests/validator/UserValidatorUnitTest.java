package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.NewsPagevalidator;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.RegistrationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;


@ExtendWith(MockitoExtension.class)
public class UserValidatorUnitTest {
    private RegistrationValidator validator;

    @BeforeEach
    void setup() {
        validator = new RegistrationValidator();
    }


    @Test
    void validateForUpdatingProfile_withValidCountry_doesNotThrow() {
        UserUpdateDto dto = new UserUpdateDto(
            "Max", "Mustermann", "Vienna", "Street", "10", 1010, "Austria"
        );

        assertDoesNotThrow(() -> validator.validateForUpdatingProfile(dto));
    }

    @Test
    void validateForUpdatingProfile_withInvalidCountry_throwsValidationException() {
        UserUpdateDto dto = new UserUpdateDto(
            "Max", "Mustermann", "Vienna", "Street", "10", 1010, "Neverland"
        );

        assertThatThrownBy(() -> validator.validateForUpdatingProfile(dto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Invalid country: " + dto.country());
    }

    @Test
    void validateForUpdatingProfile_withEmptyCountry_doesNotThrow() {
        UserUpdateDto dto = new UserUpdateDto(
            "Max", "Mustermann", "Vienna", "Street", "10", 1010, ""
        );

        assertDoesNotThrow(() -> validator.validateForUpdatingProfile(dto));
    }

    @Test
    void validateForUpdatingProfile_withNullCountry_doesNotThrow() {
        UserUpdateDto dto = new UserUpdateDto(
            "Max", "Mustermann", "Vienna", "Street", "10", 1010, null
        );

        assertDoesNotThrow(() -> validator.validateForUpdatingProfile(dto));
    }


}
