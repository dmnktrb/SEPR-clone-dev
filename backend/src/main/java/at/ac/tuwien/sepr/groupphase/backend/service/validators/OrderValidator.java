package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class OrderValidator {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Validates if an order can be cancelled.
     *
     * @param order the order being cancelled.
     * @throws ValidationException if there are problems with the order.
     */
    public void validateForCancellation(Order order) throws ValidationException {
        LOG.info("Validation Order for Cancellation {}", order);
        List<String> validationErrors = new ArrayList<>();

        if (order == null) {
            validationErrors.add("Order is null");
            throw new ValidationException("Cancellation of Order failed ", validationErrors);
        }

        if (order.getOrderDate().isAfter(LocalDateTime.now().minusDays(1)) && order.getOrderDate().isBefore(LocalDateTime.now())) {
            validationErrors.add("Tickets may only be cancelled at the latest 24 hours before the Start of the Event");
        }

        if (order.getId() < 0L) {
            validationErrors.add("Order id is invalid");
            throw new ValidationException("Cancellation of Order failed ", validationErrors);
        }

        if (order.getOrderDate().isBefore(LocalDateTime.now())) {
            validationErrors.add("Order date is before current date");
        }

        if (order.getOrderDate().isAfter(LocalDateTime.now().minusDays(1)) && order.getOrderDate().isBefore(LocalDateTime.now())) {
            validationErrors.add("Tickets may only be cancelled at the latest 24 hours before the Start of the Event");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Cancellation of Order failed ", validationErrors);
        }
    }
}

