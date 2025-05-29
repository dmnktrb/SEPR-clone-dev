package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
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

        if (dto.maxPrice() != null && dto.maxPrice() < 0) {
            validationErrors.add("Max price must not be negative");
        }

        if (dto.category() != null) {
            try {
                MerchCategory.valueOf(dto.category().toUpperCase());
            } catch (IllegalArgumentException e) {
                validationErrors.add("Invalid category: " + dto.category());
            }
        }

        // `isReward` is @NotNull, so validation framework will catch nulls before this,
        // but we can still log it.
        LOG.debug("Reward flag is: {}", dto.isReward());

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Invalid merch search", validationErrors);
        }
    }
}
