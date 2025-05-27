package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.PaymentCardService;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/paymentCard")
public class PaymentCardEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PaymentCardService paymentCardService;

    @Autowired
    public PaymentCardEndpoint(PaymentCardService paymentCardService) {
        this.paymentCardService = paymentCardService;
    }

    @Secured("ROLE_USER")
    @GetMapping(value = "/user")
    @Operation(
        summary = "Get all payment cards of the current user",
        description = "Retrieves all saved payment cards for the currently authenticated user.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of saved cards returned"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public List<SavedCardDisplayDto> getCardsOfUser() {
        try {
            LOGGER.info("GET /api/v1/paymentCard/user");
            return paymentCardService.getCardsOfUser();
        } catch (UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (ValidationException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @Secured("ROLE_USER")
    @PostMapping
    @Operation(
        summary = "Save a new payment card",
        description = "Stores a new card for the currently authenticated user.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card successfully saved"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public void saveCard(@RequestBody PaymentCardForPaymentDto paymentCardForPaymentDto) {
        try {
            LOGGER.info("POST /api/v1/paymentCard/{}", paymentCardForPaymentDto);
            paymentCardService.saveCard(paymentCardForPaymentDto);
        } catch (ValidationException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @Secured("ROLE_USER")
    @DeleteMapping(path = "/{id}")
    @Operation(
        summary = "Delete a saved card",
        description = "Deletes a saved card by its ID for the authenticated user.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Card or user not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public void deleteCard(@PathVariable("id") Long id) {
        try {
            LOGGER.info("DELETE /api/v1/paymentCard/{}", id);
            paymentCardService.deleteCard(id);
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

    @Secured(value = "ROLE_USER")
    @GetMapping(path = "/{id}")
    @Operation(
        summary = "Get a saved card by ID",
        description = "Fetches a saved card belonging to the authenticated user using the card ID.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Card successfully fetched"),
        @ApiResponse(responseCode = "404", description = "Card or user not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public PaymentCardForPaymentDto getCardWithId(@PathVariable("id") Long id) {
        try {
            LOGGER.info("GET /api/v1/paymentCard/{}", id);
            return paymentCardService.getCardWithId(id);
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

}
