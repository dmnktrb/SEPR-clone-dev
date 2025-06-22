package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ResetPassword;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.ApplicationUserService;
import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.PaymentCardService;
import com.lowagie.text.DocumentException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/register")
@Tag(name = "Registration", description = "Endpoint for user registration")
public class RegistrationEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserService userService;
    private final EmailService emailService;
    private final PaymentCardService paymentCardService;

    public RegistrationEndpoint(ApplicationUserService userService, EmailService emailService, PaymentCardService paymentCardService) {
        this.userService = userService;
        this.emailService = emailService;
        this.paymentCardService = paymentCardService;
    }

    @PermitAll
    @PostMapping
    @Operation(
        summary = "Register a new user",
        description = "Registers a user and returns a JWT token if successful."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User successfully registered",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "409", description = "Email already in use",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "422", description = "Validation Errors, e.g password does not match confirmation password field",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data, e.g not a valid email",
            content = @Content(schema = @Schema(implementation = String.class)))
    })
    public ResponseEntity<String> registration(
        @Valid @RequestBody UserRegistrationDto userRegistrationDto,
        @RequestParam(value = "sendMail", required = false, defaultValue = "false") boolean sendMail) throws ValidationException {
        LOGGER.info("UserRegistrationDTO: {}", userRegistrationDto);
        try {
            String token = userService.registration(userRegistrationDto);
            emailService.sendRegistrationEmailAsHtml(userRegistrationDto.email(), "Welcome to Ticketline", userRegistrationDto.firstName() + " " + userRegistrationDto.lastName());
            if (sendMail) {
                ResetPassword resetPassword = new ResetPassword();
                resetPassword.setUser(this.userService.findApplicationUserByEmail(userRegistrationDto.email()));
                resetPassword.setUuid(UUID.randomUUID());
                resetPassword.setValidUntil(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)));
                userService.saveResetpassword(resetPassword);
                emailService.sendForgotEmailAsHtml(resetPassword, "New User");
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(token);
        } catch (AuthenticationServiceException | MessagingException | DocumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @Secured("ROLE_ADMIN")
    @PostMapping(path = "/admin")
    @Operation(
        summary = "Register a new admin",
        description = "Registers a admin and returns a JWT token if successful."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User successfully registered",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "409", description = "Email already in use",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "422", description = "Validation Errors, e.g password does not match confirmation password field",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data, e.g not a valid email",
            content = @Content(schema = @Schema(implementation = String.class)))
    })
    public ResponseEntity<String> registrationOfAdmin(
        @Valid @RequestBody UserRegistrationDto userRegistrationDto) throws ValidationException {
        LOGGER.info("UserRegistrationDTO: {}", userRegistrationDto);
        try {
            final String token = userService.registrationOfAdmin(userRegistrationDto);
            emailService.sendRegistrationEmailAsHtml(userRegistrationDto.email(), "Welcome to Ticketline", userRegistrationDto.firstName() + " " + userRegistrationDto.lastName());
            ResetPassword resetPassword = new ResetPassword();
            resetPassword.setUser(this.userService.findApplicationUserByEmail(userRegistrationDto.email()));
            resetPassword.setUuid(UUID.randomUUID());
            resetPassword.setValidUntil(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)));
            emailService.sendForgotEmailAsHtml(resetPassword, "New Admin");
            return ResponseEntity.status(HttpStatus.CREATED).body(token);
        } catch (AuthenticationServiceException | MessagingException | DocumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

}