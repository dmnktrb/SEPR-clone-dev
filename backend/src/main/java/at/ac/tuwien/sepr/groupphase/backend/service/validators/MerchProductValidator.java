package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseMixedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class MerchProductValidator {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Validates the SearchForMerchDto for logical correctness.
     *
     * @param dto the DTO to validate
     * @throws ValidationException if validation fails
     */
    public void validateForFilter(SearchForMerchDto dto) throws ValidationException {
        LOG.info("Validating SearchForMerchDto {}", dto);
        List<String> validationErrors = new ArrayList<>();

        if (dto == null) {
            validationErrors.add("Search DTO must not be null");
            throw new ValidationException("Invalid merch search", validationErrors);
        }

        if (dto.category() != null && !dto.category().isEmpty()) {
            try {
                MerchCategory.valueOf(dto.category().toUpperCase());
            } catch (IllegalArgumentException e) {
                validationErrors.add("Invalid category: " + dto.category());
            }
        }

        if (dto.maxPrice() != null && dto.maxPrice() < 0) {
            validationErrors.add("Negative price not allowed: " + dto.category());
        }

        // `isReward` is @NotNull, so validation framework will catch nulls before this,
        // but we can still log it.
        LOG.debug("Reward flag is: {}", dto.isReward());

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Invalid merch search", validationErrors);
        }
    }

    public boolean validatePurchaseMerchandiseDto(PurchaseMerchandiseDto purchaseMerchandiseDto) throws ValidationException {
        LOG.info("Validating the purchaseTicketDto for purchasing merch");

        List<String> errors = new ArrayList<>();

        if (isNullOrBlank(purchaseMerchandiseDto.firstname())) {
            errors.add("Firstname is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.lastname())) {
            errors.add("Lastname is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.street())) {
            errors.add("Street is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.houseNr())) {
            errors.add("House number is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.city())) {
            errors.add("City is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.country())) {
            errors.add("Country is required");
        }
        if (purchaseMerchandiseDto.zipCode() <= 0) {
            errors.add("Zip code must be a positive number");
        }

        PaymentCardForPaymentDto paymentCardForPaymentDto = purchaseMerchandiseDto.paymentCardForPaymentDto();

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

    public boolean validatePurchaseMerchandiseMixedDto(PurchaseMerchandiseMixedDto purchaseMerchandiseMixedDto) throws ValidationException {
        LOG.info("Validating the purchaseTicketDto for purchasing merch");

        List<String> errors = new ArrayList<>();

        if (isNullOrBlank(purchaseMerchandiseMixedDto.firstname())) {
            errors.add("Firstname is required");
        }
        if (isNullOrBlank(purchaseMerchandiseMixedDto.lastname())) {
            errors.add("Lastname is required");
        }
        if (isNullOrBlank(purchaseMerchandiseMixedDto.street())) {
            errors.add("Street is required");
        }
        if (isNullOrBlank(purchaseMerchandiseMixedDto.houseNr())) {
            errors.add("House number is required");
        }
        if (isNullOrBlank(purchaseMerchandiseMixedDto.city())) {
            errors.add("City is required");
        }
        if (isNullOrBlank(purchaseMerchandiseMixedDto.country())) {
            errors.add("Country is required");
        }
        if (purchaseMerchandiseMixedDto.zipCode() <= 0) {
            errors.add("Zip code must be a positive number");
        }

        PaymentCardForPaymentDto paymentCardForPaymentDto = purchaseMerchandiseMixedDto.paymentCardForPaymentDto();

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

    public boolean validatePurchaseMerchandiseWithLoyaltyPointsDto(PurchaseMerchandiseWithLoyaltyPointsDto purchaseMerchandiseDto) throws ValidationException {
        LOG.info("Validating the purchaseTicketWithLoyaltyPointsDto for purchasing merch");

        List<String> errors = new ArrayList<>();

        if (isNullOrBlank(purchaseMerchandiseDto.firstname())) {
            errors.add("Firstname is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.lastname())) {
            errors.add("Lastname is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.street())) {
            errors.add("Street is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.houseNr())) {
            errors.add("House number is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.city())) {
            errors.add("City is required");
        }
        if (isNullOrBlank(purchaseMerchandiseDto.country())) {
            errors.add("Country is required");
        }
        if (purchaseMerchandiseDto.zipCode() <= 0) {
            errors.add("Zip code must be a positive number");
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
        LOG.info(String.valueOf(sum));
        return sum % 10 == 0;
    }

    private boolean isNullOrBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
