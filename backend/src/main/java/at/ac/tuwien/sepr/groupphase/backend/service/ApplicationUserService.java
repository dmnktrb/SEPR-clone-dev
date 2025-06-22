package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserManagmentDataDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ResetPassword;
import at.ac.tuwien.sepr.groupphase.backend.exception.NoAdminRemainingException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.BannFailedException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import jakarta.mail.MessagingException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

public interface ApplicationUserService extends UserDetailsService {
    int MAX_FAILED_ATTEMPTS = 5;
    String GENERIC_LOGIN_ERROR = "Invalid email or password.";

    /**
     * Find a user in the context of Spring Security based on the email address.
     * <br>
     * For more information have a look at this tutorial:
     * https://www.baeldung.com/spring-security-authentication-with-a-database
     *
     * @param email the email address
     * @return a Spring Security user
     * @throws UsernameNotFoundException is thrown if the specified user does not exists
     */
    @Override
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;

    /**
     * Find an application user based on the email address.
     *
     * @param email the email address
     * @return a application user
     */
    at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser findApplicationUserByEmail(String email);

    /**
     * Log in a user.
     *
     * @param userLoginDto login credentials
     * @return the JWT, if successful
     * @throws BadCredentialsException if credentials are bad
     */
    String login(UserLoginDto userLoginDto) throws BadCredentialsException;

    /**
     * Register a user.
     *
     * @param userRegistrationDto data of user to register
     * @return the JWT, if successful
     * @throws ValidationException if there exists a ValidationException (e.g. password does not match confirm pw)
     * @throws AuthenticationServiceException if there already exists a user with that email
     */
    String registration(UserRegistrationDto userRegistrationDto) throws ValidationException, AuthenticationServiceException;

    /**
     * Register a admin.
     *
     * @param userRegistrationDto data of user to register
     * @return the JWT, if successful
     * @throws ValidationException if there exists a ValidationException (e.g. password does not match confirm pw)
     * @throws AuthenticationServiceException if there already exists a user with that email
     */
    String registrationOfAdmin(UserRegistrationDto userRegistrationDto) throws ValidationException, AuthenticationServiceException, MessagingException;

    /**
     * Update a user profile.
     *
     * @param email the email of the user
     * @param userUpdateDto data of an updating user
     * @throws AuthenticationServiceException if there already exists a user with that email
     * @throws ValidationException if there exists a ValidationException (e.g. wrong country)
     */
    void updateUserData(String email, UserUpdateDto userUpdateDto) throws AuthenticationServiceException, ValidationException;

    /**
     * marks a newspage with a specified id as read.
     *
     * @param newsPageId the id of the newspage that should be marked as read
     * @param email the email of the user who read the newsPage
     */
    void markNewsPageAsRead(long newsPageId, String email);

    /**
     * Banns a user.
     *
     * @param id the user that should be banned
     * @throws NotFoundException if the user with id id does not exist
     */
    void banUser(Long id) throws NotFoundException;

    /**
     * Unbans a user.
     *
     * @param id the user that should be unbaned
     * @throws NotFoundException if the user with id id does not exist
     * @throws BannFailedException  if the user could not get baned
     */
    void unBanUser(Long id) throws NotFoundException, BannFailedException;

    /**
     * Sends an email with a reset link to the user.
     *
     * @param email the address where the user want the mail to be sent to.
     * @param location the url of the user asking to reset the password.
     */
    void sendForgotEmail(String email, String location) throws MessagingException;

    /**
     * Resets the password of the user to the given password.
     *
     * @param password the new password.
     * @param uuid the uuid of the instance of password reset.
     * @return true if uuid is valid, false otherwise.
     */
    boolean resetPassword(String password, String uuid);

    /**
     * Returns a list of all users in the system without the current user.
     *
     * @param email the mail of the current user.
     * @return a list of all other users.
     */
    List<UserManagmentDataDto> getAllWithoutCurrent(String email);

    /**
     * Returns a list of searched users in the system without the current user.
     *
     * @param email the mail of the current user.
     * @return a list of all other users.
     * @throws ValidationException when input is wrong.
     */
    List<UserManagmentDataDto> getSearchedWithoutCurrent(String email, SearchForUserDto dto) throws ValidationException;

    /**
     * Gets the loyalty points of a user.
     *
     * @param email the email of the user
     * @return the loyalty points a user has
     */
    int getLoyaltyPoints(String email);

    /**
     * Deletes a user.
     *
     * @param id the user that should be deleted
     * @throws NotFoundException if the user with id id does not exist
     * @throws NoAdminRemainingException if this is the last admin
     */
    void deleteUser(Long id) throws NotFoundException, NoAdminRemainingException;

    /**
     * Saves the ResetPassword into the database.
     *
     * @param resetPassword the resetPassword to save.
     */
    void saveResetpassword(ResetPassword resetPassword);
}
