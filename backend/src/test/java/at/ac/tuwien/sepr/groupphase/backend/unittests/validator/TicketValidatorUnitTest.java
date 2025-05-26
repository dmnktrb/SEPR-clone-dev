package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TicketServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class TicketValidatorUnitTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private ApplicationUserRepository applicationUserRepository;

    @InjectMocks
    private TicketValidator validator;

    private Ticket futureTicket;
    private Ticket pastTicket;

    @BeforeEach
    void setUp() {
        futureTicket = new Ticket();
        futureTicket.setPerformance(new Performance() {{
            setStartDate(LocalDateTime.now().plusDays(2));
            setEndDate(LocalDateTime.now().plusDays(2).plusHours(3));
        }});
        futureTicket.setPaymentStatus(PaymentStatus.PAYED);

        pastTicket = new Ticket();
        pastTicket.setPerformance(new Performance() {{
            setStartDate(LocalDateTime.now().minusDays(2));
            setEndDate(LocalDateTime.now().minusDays(2).plusHours(3));
        }});
        pastTicket.setPaymentStatus(PaymentStatus.PAYED);
    }

    @Test
    void validateTicketForCancellation_noErrors() {
        assertDoesNotThrow(() -> validator.validateTicketForCancellation(futureTicket));
    }

    @Test
    void validateTicketForCancellation_pastStartDate_throwsValidationException() {
        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> validator.validateTicketForCancellation(pastTicket)
        );
        assertTrue(ex.getMessage().contains("lies in the past"));
    }

    @Test
    void validateTicketForCancellation_within24hAfterStart_throwsValidationException() {
        Ticket t = new Ticket();
        t.setPerformance(new Performance() {{
            setStartDate(LocalDateTime.now().minusHours(12));
            setEndDate(LocalDateTime.now().minusHours(1));
        }});
        t.setPaymentStatus(PaymentStatus.PAYED);

        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> validator.validateTicketForCancellation(t)
        );
        assertTrue(ex.getMessage().contains("latest be cancelled 24h"));
    }

    @Test
    void validateTicketForCancellation_alreadyCancelled_throwsValidationException() {
        Ticket t = new Ticket();
        t.setPerformance(new Performance() {{
            setStartDate(LocalDateTime.now().plusDays(1));
            setEndDate(LocalDateTime.now().plusDays(1).plusHours(2));
        }});
        t.setPaymentStatus(PaymentStatus.CANCELLED);

        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> validator.validateTicketForCancellation(t)
        );
        assertTrue(ex.getMessage().contains("already cancelled"));
    }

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

    @Test
    public void validateReservedTicketsForPurchase_negativeOrderId_throwsValidationException() {
        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> validator.validateReservedTicketsForPurchase(-5L),
            "Expected a ValidationException for negative orderId"
        );
        assertTrue(ex.errors().contains("OrderId must not be negative"),
            "Error list should mention that orderId must not be negative");
    }

    @Test
    public void validateReservedTicketsForPurchase_positiveOrderId_noException() {
        assertDoesNotThrow(
            () -> validator.validateReservedTicketsForPurchase(123L),
            "No exception should be thrown for a valid (positive) orderId"
        );
    }
}