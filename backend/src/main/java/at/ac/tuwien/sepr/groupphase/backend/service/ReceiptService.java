package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceMerchDto;

public interface ReceiptService {

    InvoiceDto fetchCreateInvoiceByOrderId(Long orderId);

    InvoiceMerchDto fetchCreateInvoiceMerchByOrderId(Long orderId);

}
