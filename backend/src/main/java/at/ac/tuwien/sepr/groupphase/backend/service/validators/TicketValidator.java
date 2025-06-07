package at.ac.tuwien.sepr.groupphase.backend.service.validators;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * Class used to validate the search input of the search by Events.
 */
@Component
public class TicketValidator {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private TicketRepository ticketRepository;

    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    public TicketValidator(TicketRepository ticketRepository, ApplicationUserRepository applicationUserRepository) {
        this.ticketRepository = ticketRepository;
        this.applicationUserRepository = applicationUserRepository;
    }

    public void validateForSearch(SearchMyTicketsDto searchForEventsDto) throws ValidationException {
        LOG.debug("Validating ticket search filters: {}", searchForEventsDto);
        List<String> errors = new ArrayList<>();

        if (searchForEventsDto.input() != null && searchForEventsDto.input().matches(".*[%_].*")) {
            errors.add("Input must not contain SQL wildcard characters like % or _.");
        }

        if (searchForEventsDto.input() != null && searchForEventsDto.input().length() > 255) {
            errors.add("Input is not allowed to be longer than 255 characters");
        }

        List<String> validCategories = List.of("PAYED", "ALL", "RESERVED", "CANCELLED");
        if (!validCategories.contains(searchForEventsDto.category().trim().toUpperCase())) {
            errors.add("Filter is not possible");
        }

        if (searchForEventsDto.email() == null) {
            errors.add("Email must not be null.");
        }

        if (searchForEventsDto.email() != null && searchForEventsDto.email().trim().isEmpty()) {
            errors.add("Email must not be empty.");
        }

        if (searchForEventsDto.email() != null && searchForEventsDto.email().length() > 255) {
            errors.add("Email must not be longer than 255 characters.");
        }

        String email = searchForEventsDto.email();
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (email != null) {
            if (!email.matches(emailRegex)) {
                errors.add("Email format is invalid.");
            } else {
                String[] parts = email.split("@");
                if (parts.length != 2 || parts[0].contains("..") || parts[1].contains("..")) {
                    errors.add("Email format is invalid.");
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed due to the following errors:", errors);
        }


        LOG.debug("Validation successful");

    }


    public boolean validateTicketPurchaseDtoForPurchase(PurchaseTicketDto purchaseTicketDto) throws ValidationException {
        LOG.info("Validating the purchaseTicketDto for purchasing ticket");

        List<String> errors = new ArrayList<>();

        // Pflichtfelder validieren
        if (isNullOrBlank(purchaseTicketDto.firstname())) {
            errors.add("Firstname is required");
        }
        if (isNullOrBlank(purchaseTicketDto.lastname())) {
            errors.add("Lastname is required");
        }
        if (isNullOrBlank(purchaseTicketDto.street())) {
            errors.add("Street is required");
        }
        if (isNullOrBlank(purchaseTicketDto.houseNr())) {
            errors.add("House number is required");
        }
        if (isNullOrBlank(purchaseTicketDto.city())) {
            errors.add("City is required");
        }
        if (isNullOrBlank(purchaseTicketDto.country())) {
            errors.add("Country is required");
        }
        if (purchaseTicketDto.zipCode() <= 0) {
            errors.add("Zip code must be a positive number");
        }

        List<CreateTicketDto> createTicketDto = purchaseTicketDto.createTicketDtos();

        createTicketDto.forEach(ticket -> {
            if (ticket.isReservation() && purchaseTicketDto.paymentCardForPaymentDto() != null) {
                errors.add("Tickets are labelled as Reservations but PaymentCard was given");
            }
            List<Ticket> ticketList = ticketRepository.findBySeatPositionAndPerformance(ticket.seatRow(), ticket.seatColumn(), ticket.performanceId());
            if (!ticketList.isEmpty()) {
                errors.add("Seat is already reserved");
            }
        });

        PaymentCardForPaymentDto paymentCardForPaymentDto = purchaseTicketDto.paymentCardForPaymentDto();

        Long cardNumber = paymentCardForPaymentDto.cardNumber();

        if (paymentCardForPaymentDto.expiryDate().isBefore(LocalDate.now())) {
            errors.add("Card is experied");
        }

        if (cardNumber == null) {
            errors.add("No card number given");
        }
        if (String.valueOf(cardNumber).length() != 16) {
            errors.add("Invalid card number");
        }
        if (!luhnCheck(cardNumber)) {
            errors.add("Invalid card number");
        }

        Long cvvNumber = paymentCardForPaymentDto.cvvNumber();

        if (cvvNumber == null) {
            errors.add("No cvv number given");
        }
        if (String.valueOf(cvvNumber).length() != 3) {
            errors.add("Invalid cvv number");
        }
        if (paymentCardForPaymentDto.cardHolderName() == null) {
            errors.add("No card holder name given");
        }

        if (errors.isEmpty()) {
            return true;
        } else {
            throw new ValidationException("Validation for creating tickets failed", errors);
        }
    }

    public void validateReservedTicketsForPurchase(Long orderId) throws ValidationException {
        LOG.info("Validating the purchaseTicketDto for purchasing ticket");
        List<String> errors = new ArrayList<>();

        if (orderId == null) {
            errors.add("OrderId must not be null");
        } else {
            if (orderId < 0) {
                errors.add("OrderId must not be negative");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Failed to purchase ticket! ", errors);
        }
    }


    public boolean validateReserveTicketDtoForReservation(ReserveTicketDto reserveTicketDto) throws ValidationException {
        List<String> errors = new ArrayList<>();

        List<CreateTicketDto> createTicketDtos = reserveTicketDto.createTicketDtos();

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        ApplicationUser user = applicationUserRepository.findUserByEmail(email);

        if (createTicketDtos.size() > 4 || ticketRepository.countTicketsByUserAndPerformanceAndStatus(createTicketDtos.getFirst().performanceId(), user.getId(), PaymentStatus.RESERVED) > 4) {
            errors.add("You cannot reserve more than 4 Seats");
        }

        createTicketDtos.forEach(ticket -> {
            if (!ticket.isReservation()) {
                errors.add("Tickets are labelled as paid but no payment details given");
            }
            List<Ticket> ticketList = ticketRepository.findBySeatPositionAndPerformance(ticket.seatRow(), ticket.seatColumn(), ticket.performanceId());
            if (!ticketList.isEmpty()) {
                errors.add("Seat is already reserved");
            }
        });

        if (errors.isEmpty()) {
            return true;
        } else {
            throw new ValidationException("Validation for creating tickets failed", errors);
        }
    }

    private boolean luhnCheck(Long number) {
        String numberStr = String.valueOf(Math.abs(number));
        int[] digits = new int[numberStr.length()];

        for (int i = 0; i < numberStr.length(); i++) {
            digits[i] = numberStr.charAt(i) - '0';
        }

        int sum = 0;
        int length = digits.length;

        for (int i = 0; i < length; i++) {
            int digit = digits[length - i - 1];
            if (i % 2 == 1) {
                digit *= 2;
            }

            sum += digit > 9 ? digit - 9 : digit;
        }
        LOG.info(String.valueOf(sum));
        return sum % 10 == 0;
    }


    /**
     * Validates a Ticket for cancellation.
     *
     * @param ticket the ticket being cancelled.
     * @throws ValidationException if there are problems while cancelling.
     */
    public void validateTicketForCancellation(Ticket ticket) throws ValidationException {
        LOG.info("Validating Ticket for Cancellation {}", ticket);
        List<String> errors = new ArrayList<>();

        /*
        if (ticket.getPerformance().getStartDate().isBefore(LocalDateTime.now())) {
            errors.add("Ticket lies in the past and cannot be canceled");
        }

        if (ticket.getPerformance().getStartDate().isAfter(LocalDateTime.now().minusDays(1)) && ticket.getPerformance().getEndDate().isBefore(LocalDateTime.now())) {
            errors.add("Tickets can at the latest be cancelled 24h before the Start of the Event");
        }
        */

        if (ticket.getPaymentStatus().equals(PaymentStatus.CANCELLED)) {
            errors.add("Ticket is already cancelled");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validation for cancelling tickets failed", errors);
        }
    }

    private boolean isNullOrBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
