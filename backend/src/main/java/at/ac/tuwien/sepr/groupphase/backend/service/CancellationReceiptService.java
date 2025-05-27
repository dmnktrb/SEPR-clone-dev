package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;

public interface CancellationReceiptService {

    InvoiceCancellationDto fetchCreateInvoiceCancellationByOrderId(Long orderId);
}
