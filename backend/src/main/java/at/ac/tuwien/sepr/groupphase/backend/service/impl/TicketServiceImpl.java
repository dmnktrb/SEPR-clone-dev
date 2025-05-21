package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link TicketService} that handles ticket-related business logic.
 */
 @Service
public class TicketServiceImpl implements TicketService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TicketRepository ticketRepository;
    private final TicketValidator validator;

    /**
     * Constructs a new TicketServiceImpl with the given repository and validator.
     *
     * @param ticketRepository the repository to access ticket data
     * @param validator the validator to verify input data correctness
     */
    @Autowired
    public TicketServiceImpl(TicketRepository ticketRepository, TicketValidator validator) {
        this.ticketRepository = ticketRepository;
        this.validator = validator;
    }

    /**
     * Retrieves a list of tickets owned by a user filtered by event name, category, and input string.
     *
     * @param searchForEventsDto DTO containing search parameters like user email, category, and input text
     * @return a list of {@link MyTicketDto} representing the user's matching tickets
     * @throws ValidationException if the search criteria fail validation rules
     * @throws NotFoundException if no matching tickets or orders are found
     */
    public List<MyTicketDto> getTicketsOfUserByNameAndCategory(SearchMyTicketsDto searchForEventsDto) throws ValidationException {

        this.validator.validateForSearch(searchForEventsDto);

        List<Long> orderIdsOfUser = null;
        PaymentStatus status = null;
        if (!("ALL".equalsIgnoreCase(searchForEventsDto.category().trim()))) {
            status = mapStringToPaymentStatus(searchForEventsDto.category());
        }


        if ("ALL".equalsIgnoreCase(searchForEventsDto.category().trim())) {
            orderIdsOfUser = this.ticketRepository.findOrderIdsByUserEmailAndOptionalInput(searchForEventsDto.email(), searchForEventsDto.input());
        } else {
            orderIdsOfUser = this.ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle(
                searchForEventsDto.email(), status, searchForEventsDto.input());
        }

        List<MyTicketDto> listOfMyTicketDtos = new ArrayList<>();
        if (orderIdsOfUser != null && !orderIdsOfUser.isEmpty()) {
            for (Long id : orderIdsOfUser) {
                List<TicketDto> order = this.ticketRepository.findTicketDtosByOrderId(id);
                if (order != null &&  !order.isEmpty()) {
                    LocalDateTime date = this.ticketRepository.findPerformanceDateByTicketId(order.get(0).id());
                    BigDecimal totalPrice = this.ticketRepository.findTotalPriceByOrderId(id);
                    String eventName = this.ticketRepository.findEventNameByTicketId(order.get(0).id());
                    if (searchForEventsDto.category().equals("ALL")) {
                        status = this.ticketRepository.getPaymentStatusOfTicketWithId(order.get(0).id());
                    }
                    listOfMyTicketDtos.add(new MyTicketDto(id, order, totalPrice, eventName, status, date));
                }

            }
        }

        return listOfMyTicketDtos;
    }

    /**
     * Converts a status string to its corresponding {@link PaymentStatus} enum value.
     *
     * @param statusString the status string to convert (case-insensitive)
     * @return the corresponding {@link PaymentStatus} enum value, or null if the input is null or blank
     */
    private PaymentStatus mapStringToPaymentStatus(String statusString) {
        if (statusString == null || statusString.isBlank()) {
            return null;
        }
        return PaymentStatus.valueOf(statusString.toUpperCase());
    }

}
