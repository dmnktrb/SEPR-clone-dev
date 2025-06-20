package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReadNewsByUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserManagmentDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.BannFailedException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NoAdminRemainingException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.ApplicationUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/v1/user")
public class ApplicationUserEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserService applicationUserService;
    private final ApplicationUserMapper applicationUserMapper;

    @Autowired
    public ApplicationUserEndpoint(ApplicationUserService applicationUserService, ApplicationUserMapper applicationUserMapper) {
        this.applicationUserService = applicationUserService;
        this.applicationUserMapper = applicationUserMapper;
    }

    @Secured(value = "ROLE_USER")
    @GetMapping(value = "/readNews/{email}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get all read newsPages by a user", security = @SecurityRequirement(name = "apiKey"))
    @ApiResponse(
        responseCode = "200",
        description = "Got all read newsPages of the user",
        content = @Content(schema = @Schema(implementation = ReadNewsByUserDto.class))
    )
    public ReadNewsByUserDto getAllReadNews(@PathVariable(name = "email") String email) {
        return applicationUserMapper.applicationUserToReadNewsByUserDto(applicationUserService.findApplicationUserByEmail(email));
    }

    @Secured(value = "ROLE_USER")
    @PutMapping(value = "/readNews/{email}/{newsPageId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "adds a read newsPage to the readNewsPages", security = @SecurityRequirement(name = "apiKey"))
    @ApiResponse(
        responseCode = "200",
        description = "Added a read newsPage to a user's readNewsPage attribute",
        content = @Content()
    )
    public void markNewsPageAsRead(@PathVariable(name = "newsPageId") Long newsPageId, @PathVariable(name = "email") String email) {
        try {
            applicationUserService.markNewsPageAsRead(newsPageId, email);
        } catch (NotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }


    @Secured("ROLE_USER")
    @GetMapping(value = "/userData")
    @Operation(summary = "Get the registered Info by a user", security = @SecurityRequirement(name = "apiKey"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User profile successfully loaded",
            content = @Content(schema = @Schema(implementation = UserDataDto.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    public UserDataDto getDataFromUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return applicationUserMapper.applicationUserToUserDataDto(
            applicationUserService.findApplicationUserByEmail(auth.getName())
        );
    }


    @Secured("ROLE_USER")
    @PutMapping(value = "/updateData")
    @Operation(
        summary = "Update a user profile",
        description = "Updates a user profile and returns a JWT token if successful."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User profile successfully updated",
            content = @Content()),
        @ApiResponse(responseCode = "409", description = "Email already in use",
            content = @Content()),
        @ApiResponse(responseCode = "422", description = "Validation Errors, e.g country is wrong",
            content = @Content()),
        @ApiResponse(responseCode = "400", description = "Invalid input data, e.g not a valid email",
            content = @Content())
    })
    public ResponseEntity<Void> updateUserData(@Valid @RequestBody UserUpdateDto userUpdateDto) throws ValidationException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        LOGGER.info("User updates profile: {}", auth.getName());
        try {
            applicationUserService.updateUserData(auth.getName(), userUpdateDto);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (AuthenticationServiceException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Secured("ROLE_ADMIN")
    @PutMapping(value = "/banUser/{id}")
    @Operation(
        summary = "Bans a user",
        description = "Updates a user profile to set the user as banned. Only accessible to admins."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User successfully banned", content = @Content()),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content()),
        @ApiResponse(responseCode = "409", description = "Ban failed due to conflict", content = @Content()),
        @ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content())
    })
    public ResponseEntity<Void> banUser(@PathVariable("id") Long id) {
        try {
            applicationUserService.banUser(id);
            LOGGER.info("User with ID {} successfully banned.", id);
            return ResponseEntity.ok().build();
        } catch (NotFoundException e) {
            LOGGER.warn("Attempted to ban non-existent user with ID {}. Error: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (BannFailedException e) {
            LOGGER.error("Ban failed for user with ID {}. Error: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            LOGGER.error("Unexpected error while banning user with ID {}. Error: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Secured("ROLE_ADMIN")
    @PutMapping(value = "/unbanUser/{id}")
    @Operation(
        summary = "Unbans a user",
        description = "Removes a ban from a user. Only accessible to admins."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User successfully unbanned", content = @Content()),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content()),
        @ApiResponse(responseCode = "400", description = "Unexpected error", content = @Content())
    })
    public ResponseEntity<Void> unBanUser(@PathVariable("id") Long id) {
        try {
            applicationUserService.unBanUser(id);
            LOGGER.info("User with ID {} successfully unbanned.", id);
            return ResponseEntity.ok().build();
        } catch (NotFoundException e) {
            LOGGER.warn("Attempted to unban non-existent user with ID {}. Error: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            LOGGER.error("Unexpected error while unbanning user with ID {}. Error: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{id}")
    @Secured("ROLE_ADMIN")
    @Operation(
        summary = "Delete user by ID",
        description = "Deletes a user from the system using their ID. Throws 404 if user is not found.",
        responses = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted"),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Cannot delete the last remaining admin"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)

        }
    )
    public ResponseEntity<Void> deleteUserById(@PathVariable("id") Long id) {
        try {
            applicationUserService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            LOGGER.error("Attempted to delete non-existent user with ID {}. Error: {}", id, e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (NoAdminRemainingException e) {
            LOGGER.error("Attempted to delete user, but he is the last remainging admin. Admin user has ID {}. Error: {}", id, e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
        }
    }

    @DeleteMapping("delete/{email}")
    @Secured("ROLE_ADMIN")
    @Operation(
        summary = "Delete user by Email",
        description = "Deletes a user from the system using their email. Throws 404 if user is not found.",
        responses = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted"),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Cannot delete the last remaining admin"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)

        }
    )
    public ResponseEntity<Void> deleteUserByEmail(@PathVariable("email") String email) {
        try {
            ApplicationUser user = applicationUserService.findApplicationUserByEmail(email);
            applicationUserService.deleteUser(user.getId());
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            LOGGER.error("Attempted to delete non-existent user with Email {}. Error: {}", email, e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (NoAdminRemainingException e) {
            LOGGER.error("Attempted to delete user, but he is the last remainging admin. Admin user has Emailj {}. Error: {}", email, e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
        }
    }

    @Secured("ROLE_USER")
    @GetMapping(value = "/loyaltyPoints")
    @Operation(summary = "Get the loyalty points of a user", security = @SecurityRequirement(name = "apiKey"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User loyalty successfully loaded",
            content = @Content(schema = @Schema(implementation = UserDataDto.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized access"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public int getLoyaltyPoints() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        LOGGER.info("get Loyalty Points: {}", auth.getName());
        try {
            return applicationUserService.getLoyaltyPoints(auth.getName());
        } catch (UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @PermitAll
    @Operation(
        summary = "Sends a password reset email",
        description = "Sends a password reset link to the given email address. Accessible to any user."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reset email successfully sent", content = @Content()),
        @ApiResponse(responseCode = "404", description = "No user found with the given email", content = @Content()),
        @ApiResponse(responseCode = "400", description = "Unexpected error", content = @Content())
    })
    @PutMapping("/send/Forgot/{email}")
    public ResponseEntity<Void> sendForgotEmail(
        @PathVariable("email") String email,
        @RequestBody Map<String, String> body) {
        String location = body.get("location");
        LOGGER.info("Sending Forgot Email to {} {}", email, location);
        try {
            this.applicationUserService.sendForgotEmail(email, location);
            return ResponseEntity.ok().build();
        } catch (MessagingException e) {
            return ResponseEntity.status(404).build();
        }
    }

    @PermitAll
    @PutMapping(path = "/reset/{password}/{uuid}")
    public boolean resetPassword(@PathVariable("password") String password, @PathVariable("uuid") String uuid) {
        LOGGER.info("Attempting to reset password for user with uuid {}.", uuid);
        try {
            return this.applicationUserService.resetPassword(password, uuid);
        } catch (NotFoundException e) {
            LOGGER.info("Token for this reset does not exist anymore.");
            return false;
        }
    }

    @Secured("ROLE_ADMIN")
    @GetMapping(path = "/allUsers/WithoutCurrent/{email}")
    public List<UserManagmentDataDto> getAllUsersWithoutCurrent(@PathVariable("email") String email) {
        LOGGER.info("Attempting to get all users without current email. {}", email);
        return this.applicationUserService.getAllWithoutCurrent(email);
    }

    @Secured("ROLE_ADMIN")
    @PostMapping(path = "/searchedUsers/WithoutCurrent")
    public List<UserManagmentDataDto> searchUsers(@RequestBody SearchForUserDto dto) throws ValidationException {
        LOGGER.info("Searching users with filters: {}", dto);
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return this.applicationUserService.getSearchedWithoutCurrent(userEmail, dto);
    }


}