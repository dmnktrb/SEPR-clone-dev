package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;


import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TicketService ticketService;

    @Autowired
    public TicketEndpoint(TicketService ticketService) {
        this.ticketService = ticketService;
    }


    @Secured("ROLE_USER")
    @PostMapping("/search")
    public ResponseEntity<List<MyTicketDto>> getTicketsOfUserByNameAndCategoryAndInput(@RequestBody SearchMyTicketsDto searchForEventsDto) throws ValidationException {
        LOGGER.info("POST /api/v1/tickets/search/{}", searchForEventsDto);
        LOGGER.debug("request parameters: {}", searchForEventsDto);
        List<MyTicketDto> myTickets = ticketService.getTicketsOfUserByNameAndCategory(searchForEventsDto);
        return ResponseEntity.ok(myTickets);
    }


    @Secured("ROLE_USER")
    @PostMapping(path = "/buy")
    @Operation(summary = "Creates a new payed ticket with a Dto that contains all needed data")
    public PurchaseTicketResponseDto createPaidTicket(@RequestBody PurchaseTicketDto purchaseTicketDto) {
        try {
            LOGGER.info("POST /api/v1/ticket/buy/{}", purchaseTicketDto);
            return ticketService.createPaidTicket(purchaseTicketDto);
        } catch (UsernameNotFoundException | NotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (ValidationException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @PermitAll
    @PostMapping(path = "/reserve")
    @Operation(summary = "Creates a new reserved Ticket with a Dto that contains all needed data")
    public PurchaseTicketResponseDto createReservedTicket(@RequestBody ReserveTicketDto reserveTicketDto) {
        try {
            LOGGER.info("POST /api/v1/ticket/reserve{}", reserveTicketDto);
            return ticketService.createReservedTicket(reserveTicketDto);
        } catch (ValidationException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (NotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    /**
     * Purchases all tickets from a reserved order.
     *
     * @param orderId the id of the order.
     * @return information about the Tickets, in particular the uuid.
     */
    @PermitAll
    @PutMapping(path = "/buy/reserved/{orderId}")
    public PurchaseTicketResponseDto purchaseReservedTicket(@PathVariable(name = "orderId") Long orderId) throws ValidationException {
        return this.ticketService.purchaseReservedTickets(orderId);
    }

    /**
     * Cancels a selection of tickets from a given order.
     *
     * @param orderId the id of the order containing the tickets.
     * @param ticketIds the ids of all Tickets to be cancelled.
     */

    @Secured("ROLE_USER")
    @PutMapping(path = "/cancelTicketsBasedOnId/{orderId}")
    public void removeTicketsFromOrderBasedOnIds(
        @PathVariable("orderId") Long orderId,
        @RequestBody List<Long> ticketIds) throws ValidationException {
        LOGGER.info("PUT /api/v1/tickets/{} for order/{}", ticketIds, orderId);
        this.ticketService.removeTicketsFromOrderBasedOnIds(ticketIds, orderId);



    @Secured("ROLE_USER")
    @GetMapping(path ="/allTickest/fromOrderId/{orderId}")
    public List<TicketDto> getAllReservedTicketsBasedOnOrderId(@PathVariable(name = "orderId") Long orderId) {
        LOGGER.info("GET /api/v1/ticket/allTickest/fromOrderId/{}", orderId);
        return this.ticketService.getAllTicketsBasedOnOrderId(orderId);
    }


    /**
     * Cancels a selection of tickets from a given order.
     *
     * @param orderId the id of the order containing the tickets.
     * @param ticketIds the ids of all Tickets to be cancelled.
     */
    @Secured("ROLE_USER")
    @PutMapping(path = "/cancelTicketsBasedOnId/{orderId}")
    public void removeTicketsFromOrderBasedOnIds(
        @PathVariable("orderId") Long orderId,
        @RequestBody List<Long> ticketIds) throws ValidationException {
        LOGGER.info("PUT /api/v1/tickets/{} for order/{}", ticketIds, orderId);
        this.ticketService.removeTicketsFromOrderBasedOnIds(ticketIds, orderId);

    }


}
