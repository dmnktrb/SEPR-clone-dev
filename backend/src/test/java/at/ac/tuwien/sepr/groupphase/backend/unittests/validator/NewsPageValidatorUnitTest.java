package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.NewsPagevalidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class NewsPageValidatorUnitTest {

    private NewsPagevalidator validator;

    @BeforeEach
    void setup() {
        validator = new NewsPagevalidator();
    }

    @Test
    public void validateForCreation_validInput_shouldNotThrow() {
        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(1L);
        dto.setTitle("Valid Title");
        dto.setSummary("Valid Summary");
        dto.setText("Valid text");

        assertDoesNotThrow(() -> validator.validateForCreation(dto));
    }

    @Test
    public void validateForCreation_invalidFields_shouldThrowValidationException() {
        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(-1L);
        dto.setTitle("");
        dto.setSummary(null);
        dto.setText("");

        ValidationException exception = assertThrows(ValidationException.class,
            () -> validator.validateForCreation(dto));

        assertAll(
            () -> assertTrue(exception.getMessage().contains("Title is required")),
            () -> assertTrue(exception.getMessage().contains("Summary is required")),
            () -> assertTrue(exception.getMessage().contains("Text is required")),
            () -> assertTrue(exception.getMessage().contains("Valid ID is required! Check Id generation in the backend!"))
        );
    }

    @Test
    public void validateForUpdate_validInput_shouldNotThrow() {
        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(2L);
        dto.setTitle("Update Title");
        dto.setSummary("Update Summary");
        dto.setText("Updated text");

        assertDoesNotThrow(() -> validator.validateForUpdate(dto));
    }

    @Test
    public void validateForUpdate_invalidFields_shouldThrowValidationException() {
        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(-4L
        );
        dto.setTitle("");
        dto.setSummary("");
        dto.setText("");

        ValidationException exception = assertThrows(ValidationException.class,
            () -> validator.validateForUpdate(dto));

        assertAll(
            () -> assertTrue(exception.getMessage().contains("Title is required")),
            () -> assertTrue(exception.getMessage().contains("Summary is required")),
            () -> assertTrue(exception.getMessage().contains("Text is required")),
            () -> assertTrue(exception.getMessage().contains("Valid ID is required! Check Id generation in the backend!"))
        );
    }

    @Test
    public void validateId_valid_shouldNotThrow() {
        assertDoesNotThrow(() -> validator.validateId(10L));
    }

    @Test
    public void validateId_invalid_shouldThrowValidationException() {
        ValidationException exception = assertThrows(ValidationException.class,
            () -> validator.validateId(-10L));

        assertTrue(exception.getMessage().contains("Valid ID is required Check Id generation in the backend!"));
    }
}
