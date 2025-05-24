package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class TicketValidatorUnitTest {

    private final TicketValidator validator;

    @Autowired
    public TicketValidatorUnitTest(TicketValidator validator) {
        this.validator = validator;
    }

    @ParameterizedTest
    @ValueSource(strings = { "PAYED", "ALL", "RESERVED", "CANCELLED" })
    void validInputShouldPass(String category) {
        SearchMyTicketsDto dto = new SearchMyTicketsDto("user@example.com", "concert", category);
        assertDoesNotThrow(() -> validator.validateForSearch(dto));
    }

    @ParameterizedTest
    @CsvSource({
        "user@example.com, con%cert, PAYED",
        "user@example.com, con_cert, RESERVED"
    })
    void inputWithWildcardShouldFail(String email, String input, String category) {
        SearchMyTicketsDto dto = new SearchMyTicketsDto(email, input, category);
        assertThrows(ValidationException.class, () -> validator.validateForSearch(dto));
    }

    @Test
    void inputTooLongShouldFail() {
        String longInput = "a".repeat(256);
        SearchMyTicketsDto dto = new SearchMyTicketsDto("user@example.com", longInput, "ALL");
        assertThrows(ValidationException.class, () -> validator.validateForSearch(dto));
    }

    @Test
    void invalidCategoryShouldFail() {
        SearchMyTicketsDto dto = new SearchMyTicketsDto("user@example.com", "concert", "INVALID");
        assertThrows(ValidationException.class, () -> validator.validateForSearch(dto));
    }

    @Test
    void nullEmailShouldFail() {
        SearchMyTicketsDto dto = new SearchMyTicketsDto(null, "concert", "ALL");
        assertThrows(ValidationException.class, () -> validator.validateForSearch(dto));
    }

    @Test
    void emptyEmailShouldFail() {
        SearchMyTicketsDto dto = new SearchMyTicketsDto("   ", "concert", "ALL");
        assertThrows(ValidationException.class, () -> validator.validateForSearch(dto));
    }

    @Test
    void emailTooLongShouldFail() {
        String longEmail = "a".repeat(250) + "@a.com";
        SearchMyTicketsDto dto = new SearchMyTicketsDto(longEmail, "concert", "ALL");
        assertThrows(ValidationException.class, () -> validator.validateForSearch(dto));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "plainaddress",
        "missingatsign.com",
        "user@.com",
        "user@com",
        "user@com.",
        "user@com..com"
    })
    void invalidEmailFormatShouldFail(String invalidEmail) {
        SearchMyTicketsDto dto = new SearchMyTicketsDto(invalidEmail, "concert", "ALL");
        assertThrows(ValidationException.class, () -> validator.validateForSearch(dto));
    }
}
