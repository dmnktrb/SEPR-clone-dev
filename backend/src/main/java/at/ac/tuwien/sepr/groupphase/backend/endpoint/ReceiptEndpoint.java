package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.service.CancellationReceiptService;
import at.ac.tuwien.sepr.groupphase.backend.service.ReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/receipts")
public class ReceiptEndpoint {
    private final ReceiptService receiptService;
    private final  CancellationReceiptService receiptCancelService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public ReceiptEndpoint(ReceiptService receiptService, CancellationReceiptService receiptCancelService) {
        this.receiptService = receiptService;
        this.receiptCancelService = receiptCancelService;
    }

    @Secured("ROLE_USER")
    @PostMapping("/invoice/{orderId}")
    @Operation(summary = "Get list of Invoices with orderId", security = @SecurityRequirement(name = "apiKey"))
    public ResponseEntity<InvoiceDto> fetchCreateInvoiceByOrderId(@PathVariable("orderId") Long orderId) {
        InvoiceDto invoiceDto = this.receiptService.fetchCreateInvoiceByOrderId(orderId);
        return ResponseEntity.ok(invoiceDto);
    }

    @Secured("ROLE_USER")
    @PostMapping("/invoice/cancellation/{orderId}")
    @Operation(summary = "Get list of Cancellation Invoice with orderId", security = @SecurityRequirement(name = "apiKey"))
    public ResponseEntity<InvoiceCancellationDto> fetchCreateInvoiceCancellationByOrderId(@PathVariable("orderId") Long orderId) {
        InvoiceCancellationDto invoiceCancellationDto = this.receiptCancelService.fetchCreateInvoiceCancellationByOrderId(orderId);
        return ResponseEntity.ok(invoiceCancellationDto);
    }
}
