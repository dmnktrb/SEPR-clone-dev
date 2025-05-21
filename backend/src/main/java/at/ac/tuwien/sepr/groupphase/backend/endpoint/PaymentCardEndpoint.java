package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.PaymentCardService;
import io.swagger.v3.oas.annotations.Operation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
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
    @Operation(summary = "Get list of all Performances in a venue")
    public List<SavedCardDisplayDto> getCardsOfUser() {
        try {
            LOGGER.info("GET /api/v1/paymentCard/user");
            return paymentCardService.getCardsOfUser();
        } catch (UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @Secured("ROLE_USER")
    @PostMapping
    @Operation(summary = "Saves a news card for a User")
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

    public void deleteCard(Long id) {
        return;
    }

    public void getCardWithId(Long id) {
        return;
    }

}
