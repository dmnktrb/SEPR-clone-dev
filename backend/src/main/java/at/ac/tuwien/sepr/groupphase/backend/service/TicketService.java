package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.stream.Stream;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import jakarta.mail.MessagingException;
import org.springframework.web.multipart.MultipartFile;


import java.util.List;

/**
 * Service interface defining ticket-related business operations.
 */
public interface TicketService {

    /**
     * Retrieves a list of tickets for a user filtered by event name, category, and input.
     *
     * @param searchForEventsDto DTO containing search parameters such as user email, category, and input string
     * @return a list of {@link MyTicketDto} matching the search criteria
     * @throws ValidationException if the search parameters are invalid
     */
    List<MyTicketDto> getTicketsOfUserByNameAndCategory(SearchMyTicketsDto searchForEventsDto) throws ValidationException;

    PurchaseTicketResponseDto createPaidTicket(PurchaseTicketDto purchaseTicketDto) throws ValidationException, MessagingException;

    void deleteTicketsBasedOrderId(Long orderId);

    public PurchaseTicketResponseDto createReservedTicket(ReserveTicketDto reserveTicketDto) throws ValidationException, MessagingException;

    List<TicketDto> getAllTicketsBasedOnOrderId(Long orderId);

    /**
     * Returns a list straem of the seats that are either reserved or paid.
     *
     * @param performanceId the id of the performance to return the seats for
     * @return a stream of seatsinfos
     */
    public Stream<SeatInfoDto> getSeatingInfoForPerformance(Long performanceId);

    /**
     * Cancels Tickets based on the id.
     *
     * @param ticketIds the ids of the tickets being cancelled.
     * @param orderId the id of the order to which the tickets belong.
     */
    void removeTicketsFromOrderBasedOnIds(List<Long> ticketIds, Long orderId) throws ValidationException, MessagingException;

    /**
     * Purchases all tickets form a reserved order.
     *
     * @param orderId the id of the order.
     * @return information about the purchased tickets, in particular the uuid.
     */
    PurchaseTicketResponseDto purchaseReservedTickets(Long orderId) throws ValidationException, MessagingException;


    List<String> generateQrCodesForTickets(Long orderId, List<Long> ticketIds);

    String validateTicket(String hash, String ticketUuid, String qrCodeUuid);

    DetailedTicketDto getTicketByUuid(String ticketUuid);

    /**
     * Returns the orderId of a given ticket based on the ticketId.
     *
     * @param ticketId the id of the ticket.
     * @return the id of ther order as a long.
     */
    Long getOrderIdByTicketId(Long ticketId);

    /**
     * Sends a mail for purchase confirmation with the Qr-Codes attached.
     *
     * @param tickedIds the ids of the tickets purchased.
     * @param qr the pdfs containing the generated Qr-Codes
     */
    void sendPurchaseEmail(Long[] tickedIds, MultipartFile[] qr) throws MessagingException;
}
