package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;

public interface OrderService {
    InvoiceDto fetchInvoiceByOrderId(String orderId);

    InvoiceCancellationDto fetchInvoiceCancellationByOrderId(String orderId);
}
