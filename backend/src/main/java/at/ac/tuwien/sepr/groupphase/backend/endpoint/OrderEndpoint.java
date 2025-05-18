package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/orders")
public class OrderEndpoint {
    private final OrderService orderService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public OrderEndpoint(OrderService orderService) {
        this.orderService = orderService;
    }

    @Secured("ROLE_USER")
    @GetMapping("/invoice/{orderId}")
    public ResponseEntity<InvoiceDto> fetchInvoiceByOrderId(@PathVariable("orderId") String orderId) {
        InvoiceDto invoiceDto = this.orderService.fetchInvoiceByOrderId(orderId);
        return ResponseEntity.ok(invoiceDto);
    }

    @Secured("ROLE_USER")
    @GetMapping("/invoice/cancellation/{orderId}")
    public ResponseEntity<InvoiceCancellationDto> fetchInvoiceCancellationByOrderId(@PathVariable("orderId") String orderId) {
        InvoiceCancellationDto invoiceCancellationDto = this.orderService.fetchInvoiceCancellationByOrderId(orderId);
        return ResponseEntity.ok(invoiceCancellationDto);
    }
}
