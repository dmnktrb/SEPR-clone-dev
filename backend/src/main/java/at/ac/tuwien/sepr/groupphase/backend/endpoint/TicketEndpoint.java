package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.PermitAll;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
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
import org.springframework.web.multipart.MultipartFile;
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
    @Operation(summary = "Search tickets of user by name, category, and user input")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved tickets"),
        @ApiResponse(responseCode = "422", description = "Validation error")
    })
    public ResponseEntity<List<MyTicketDto>> getTicketsOfUserByNameAndCategoryAndInput(@RequestBody SearchMyTicketsDto searchForEventsDto) throws ValidationException {
        LOGGER.info("POST /api/v1/tickets/search/{}", searchForEventsDto);
        LOGGER.debug("request parameters: {}", searchForEventsDto);
        List<MyTicketDto> myTickets = ticketService.getTicketsOfUserByNameAndCategory(searchForEventsDto);
        return ResponseEntity.ok(myTickets);
    }


    @Secured("ROLE_USER")
    @PostMapping(path = "/buy")
    @Operation(summary = "Create a new paid ticket from purchase data")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully purchased ticket"),
        @ApiResponse(responseCode = "422", description = "Validation failed"),
        @ApiResponse(responseCode = "404", description = "User or data not found")
    })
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
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    @PermitAll
    @PostMapping(path = "/reserve")
    @Operation(summary = "Reserve a ticket without payment")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ticket reserved successfully"),
        @ApiResponse(responseCode = "422", description = "Validation failed"),
        @ApiResponse(responseCode = "404", description = "Data not found")
    })
    public PurchaseTicketResponseDto createReservedTicket(@RequestBody ReserveTicketDto reserveTicketDto) {
        try {
            LOGGER.info("POST /api/v1/ticket/reserve{}", reserveTicketDto);
            return ticketService.createReservedTicket(reserveTicketDto);
        } catch (ValidationException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (NotFoundException | MessagingException e) {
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
    @Operation(summary = "Purchase tickets from a reserved order")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tickets purchased successfully"),
        @ApiResponse(responseCode = "422", description = "Validation failed"),
        @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public PurchaseTicketResponseDto purchaseReservedTicket(@PathVariable(name = "orderId") Long orderId, @RequestBody PaymentCardForPaymentDto paymentCardForPaymentDto) throws ValidationException, MessagingException {
        return this.ticketService.purchaseReservedTickets(orderId);
    }



    @Secured("ROLE_USER")
    @GetMapping(path = "/allTickest/fromOrderId/{orderId}")
    @Operation(summary = "Get all reserved tickets for an order")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved tickets"),
        @ApiResponse(responseCode = "404", description = "Order not found")
    })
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
    @Operation(summary = "Cancel selected tickets from an order based on id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tickets successfully cancelled"),
        @ApiResponse(responseCode = "422", description = "Validation error"),
        @ApiResponse(responseCode = "404", description = "Order or tickets not found")
    })
    public void removeTicketsFromOrderBasedOnIds(
        @PathVariable("orderId") Long orderId,
        @RequestBody List<Long> ticketIds) throws ValidationException, MessagingException {
        LOGGER.info("PUT /api/v1/tickets/{} for order/{}", ticketIds, orderId);
        this.ticketService.removeTicketsFromOrderBasedOnIds(ticketIds, orderId);

    }

    @PermitAll
    @PostMapping(path = "/qrCode/{orderId}")
    @Operation(summary = "Generate QR codes for selected tickets of an order")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "QR codes successfully generated"),
        @ApiResponse(responseCode = "422", description = "Validation error - request understood but contains invalid data"),
        @ApiResponse(responseCode = "404", description = "Order or tickets not found")
    })
    public List<String> generateQrCodes(@PathVariable("orderId") Long orderId, @RequestBody List<Long> ticketIds) {
        return ticketService.generateQrCodesForTickets(orderId, ticketIds);
    }

    @Secured("ROLE_ADMIN")
    @PutMapping(path = "/validate/ticket/{hash}/{qrCodeUuid}/{ticketUuid}")
    @Operation(summary = "Validate a ticket using hash, QR code UUID, and ticket UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ticket successfully validated"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Ticket not found"),
    })
    public String validateTicket(
        @PathVariable(name = "hash") String hash,
        @PathVariable(name = "qrCodeUuid") String qrCodeUuid,
        @PathVariable(name = "ticketUuid") String ticketUuid) {
        return this.ticketService.validateTicket(hash, ticketUuid, qrCodeUuid);
    }

    @PermitAll
    @GetMapping(path = "/ticket/basedOn/uuid/{uuid}")
    @Operation(summary = "Retrieve detailed ticket information by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ticket successfully retrieved"),
        @ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    public DetailedTicketDto getTicketBasedOnUuid(@PathVariable("uuid") String uuid) {
        return this.ticketService.getTicketByUuid(uuid);
    }

    @PermitAll
    @GetMapping(path = "/orderId/FromTicketId/{ticketId}")
    @Operation(summary = "Get order ID by ticket ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order ID successfully retrieved"),
        @ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    public Long getOrderIdByTicketId(@PathVariable("ticketId") Long ticketId) {
        LOGGER.info("Getting OrderId based on ticketId {}", ticketId);
        return this.ticketService.getOrderIdByTicketId(ticketId);
    }

    @PermitAll
    @PostMapping(path = "/purchase/email")
    @Operation(summary = "Send purchase confirmation email with attachments")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Email sent successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "422", description = "Validation error"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public void sendPurchaseEmail(
        @RequestParam("ticketIds") String ticketIdsJson,
        @RequestParam("files") MultipartFile[] files) throws JsonProcessingException, MessagingException {
        ObjectMapper objectMapper = new ObjectMapper();
        Long[] ticketIds = objectMapper.readValue(ticketIdsJson, Long[].class);
        this.ticketService.sendPurchaseEmail(ticketIds, files);
    }



}
