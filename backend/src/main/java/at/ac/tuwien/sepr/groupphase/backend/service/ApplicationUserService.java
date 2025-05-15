package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UpdateUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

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
     * Updates a user profile.
     *
     * @param userRegistrationDto data of user to update profile
     * @return the JWT, if successful
     * @throws ValidationException if there exists a ValidationException (e.g. password does not match confirm pw)
     * @throws AuthenticationServiceException if there already exists a user with that email
     */
    String updateUserData(UserUpdateDto userUpdateDto) throws ValidationException, AuthenticationServiceException;

    /**
     * marks a newspage with a specified id as read.
     *
     * @param newsPageId the id of the newspage that should be marked as read
     * @param email the email of the user who read the newsPage
     */
    void markNewsPageAsRead(long newsPageId, String email);
}
