package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;

public interface OrderService {

    /**
     * Deletes an entire order based on its Id.
     *
     * @param orderId the Id of the order being deleted.
     */
    void deleteCompleteORderBasedOnId(Long orderId);
}
