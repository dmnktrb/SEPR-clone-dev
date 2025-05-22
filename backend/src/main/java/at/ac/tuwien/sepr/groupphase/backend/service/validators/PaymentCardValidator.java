package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;

import java.util.List;

@Component
public class PaymentCardValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public boolean validatePaymentCardForPaymentDtoForSaving(PaymentCardForPaymentDto paymentCardForPaymentDto) throws ValidationException {

        List<String> errors = new ArrayList<>();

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
            errors.add("Invalid card number, luhn check failed");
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
        if (number == null) {
            return false;
        }
        String numberStr = Long.toString(Math.abs(number));

        int[] digits = new int[numberStr.length()];

        for (int i = 0; i < numberStr.length(); i++) {
            digits[i] = Character.getNumericValue(numberStr.charAt(i));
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


