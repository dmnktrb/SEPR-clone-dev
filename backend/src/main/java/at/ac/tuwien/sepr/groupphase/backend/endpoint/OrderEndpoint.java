package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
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
    @Operation(
        summary = "Cancel an entire order",
        description = "Cancels the entire order, including all associated tickets, by setting their status to 'cancelled'.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order successfully cancelled"),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "400", description = "Invalid order ID")
    })
    public void deleteCompleteOrderBasedOnId(@PathVariable("id") Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderService.changeWholeOrderToCancelled(orderId);
    }
}
