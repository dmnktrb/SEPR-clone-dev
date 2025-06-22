package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.OrderValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderValidatorUnitTest {

    private OrderValidator validator;
    private Order order;

    @BeforeEach
    void setUp() {
        validator = new OrderValidator();
        order = new Order();
        order.setId(1L);
        order.setOrderDate(LocalDateTime.now().plusDays(2));
    }

    @Test
    void validateForCancellation_noErrors() {
        assertDoesNotThrow(() -> validator.validateForCancellation(order));
    }

    /*
    ABSICHTLICH AUSKOMMENTIERT -- FÜR MR2 BESSER ZU ZEIGEN
    @Test
    void validateForCancellation_within24hBeforeNow() {
        order.setOrderDate(LocalDateTime.now().minusHours(12));

        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> validator.validateForCancellation(order)
        );

        assertTrue(
            ex.getMessage().startsWith("Cancellation of Order failed"),
            "message should start with base text"
        );
        assertIterableEquals(
            List.of(
                "Tickets may only be cancelled at the latest 24 hours before the Start of the Event",
                "Tickets may only be cancelled at the latest 24 hours before the Start of the Event"
            ),
            ex.errors()
        );
    }*/

    @Test
    void validateForCancellation_negativeId() {
        order.setId(-1L);

        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> validator.validateForCancellation(order)
        );

        assertTrue(
            ex.getMessage().startsWith("Cancellation of Order failed"),
            "message should start with base text"
        );
        assertIterableEquals(
            List.of("Order id is invalid"),
            ex.errors()
        );
    }
}
