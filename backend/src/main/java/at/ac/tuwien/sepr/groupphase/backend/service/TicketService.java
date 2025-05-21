package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;


public interface TicketService {

    /**
     * Creates a List of paid tickets with a Dto that contains payment info + ticket info.
     *
     * @param purchaseTicketDto a Dto that contains payment info + ticket info
     * @throws ValidationException if Validationg the ticket information or the paymentdetails fails
     */
    public PurchaseTicketResponseDto createPaidTicket(PurchaseTicketDto purchaseTicketDto) throws ValidationException;

}
