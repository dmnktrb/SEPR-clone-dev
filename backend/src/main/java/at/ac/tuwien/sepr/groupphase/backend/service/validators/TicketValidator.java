package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class TicketValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public boolean validateTicketPurchaseDtoForPurchase(PurchaseTicketDto purchaseTicketDto) throws ValidationException {
        LOGGER.info("Validating the purchaseTicketDto for purchasing ticket");

        List<String> errors = new ArrayList<>();

        if (purchaseTicketDto.userId() == null && purchaseTicketDto.saveCard()) {
            errors.add("Cannot save Card because user id is null");
        }


        List<CreateTicketDto> createTicketDto = purchaseTicketDto.createTicketDto();

        createTicketDto.forEach(ticket -> {
            if (ticket.isReservation() && purchaseTicketDto.paymentCardForPaymentDto() != null) {
                errors.add("Tickets are labelled as Reservations but PaymentCard was given");
            }
            if (ticket.seatSelectionRequired()) {
                //TODO: Checken ob sitz reserviert ist
            }
            if (ticket.price() <= 0) {
                errors.add("Ticket price must be greater than 0");
            }
        });

        PaymentCardForPaymentDto paymentCardForPaymentDto = purchaseTicketDto.paymentCardForPaymentDto();

        Long cardNumber = paymentCardForPaymentDto.cardNumber();

        if (cardNumber == null) {
            errors.add("No card number given");
        }
        if (String.valueOf(cardNumber).length() != 16) {
            errors.add("Invalid card number");
        }
        if (luhnCheck(cardNumber)) {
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

        return sum % 10 == 0;
    }
}
