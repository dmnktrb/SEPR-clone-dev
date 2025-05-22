package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/orders")
public class OrderEndpoint {
    private final OrderService orderService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public OrderEndpoint(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Cancels an entire order.
     * Sets the order and all tickets in the order to "cancelled".
     *
     * @param orderId the id of the order being cancelled
     */
    @Secured("ROLE_USER")
    @PutMapping(path = "/deleteCompleteOrder/{id}")
    public void deleteCompleteOrderBasedOnId(@PathVariable("id") Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderService.changeWholeOrderToCancelled(orderId);
    }
}
