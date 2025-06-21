package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.CustomUserDetailService;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Rollback
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserServiceIntegrationTest {

    @Autowired
    private CustomUserDetailService userService;

    @Autowired
    private ApplicationUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private NewsPageRepository newsPageRepository;

    private ApplicationUser testUser;

    @BeforeEach
    public void setUp() {
        // Clear all data before each test
        newsPageRepository.deleteAll();
        userRepository.deleteAll();

        // Create a test user
        testUser = new ApplicationUser();
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password"));
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setFailedLoginAttempts(0);
        testUser.setBanned(false);
        userRepository.save(testUser);
    }


    @BeforeEach
    void setupRequestContext() {
        MockHttpServletRequest mockRequest = new MockHttpServletRequest();
        mockRequest.addHeader("Origin", "http://localhost:4200");
        mockRequest.addHeader("Host", "localhost:8080");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));
    }

    @AfterEach
    void cleanupRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void login_withValidCredentials_returnsToken() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("test@example.com")
            .withPassword("password").build();

        String token = userService.login(loginDto);

        assertAll(
            () -> assertNotNull(token)
        );
    }

    @Test
    void login_withInvalidPassword_throwsBadCredentialsException() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("test@example.com")
            .withPassword("wrong password").build();

        assertThrows(BadCredentialsException.class, () -> userService.login(loginDto));
    }

    @Test
    void login_withNonExistentEmail_throwsBadCredentialsException() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("nonexisitent@example.com")
            .withPassword("password").build();

        assertThrows(BadCredentialsException.class, () -> userService.login(loginDto));
    }

    @Test
    void login_withBannedAccount_throwsBadCredentialsException() {
        testUser.setBanned(true);
        userRepository.save(testUser);
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("test@example.com")
            .withPassword("password").build();

        BadCredentialsException exception = assertThrows(BadCredentialsException.class,
            () -> userService.login(loginDto));
        assertThat(exception.getMessage()).contains("Invalid");
    }

    @Test
    void registration_withValidData_createsUserAndReturnsToken() {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("new@example.com")
            .withPassword("password")
            .withConfirmPassword("password")
            .build();

        String token = null;
        try {
            token = userService.registration(registrationDto);
        } catch (ValidationException ignored){

        }

        assertAll(
            () -> assertThat(userRepository.findUserByEmail("new@example.com")).isNotNull()
        );
    }

    @Test
    void registration_withExistingEmail_throwsAuthenticationServiceException() {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("test@example.com")
            .withPassword("password")
            .withConfirmPassword("password")
            .build();

        assertThrows(org.springframework.security.authentication.AuthenticationServiceException.class,
            () -> userService.registration(registrationDto));
    }

    @Test
    void updateUserData_withValidData_updatesUser() throws ValidationException {
        UserUpdateDto updateDto = new UserUpdateDto(
            "Updated",
            "Name",
            "City",
            "Street",
            "123",
            1010,
            "Germany"
        );

        userService.updateUserData("test@example.com", updateDto);
        ApplicationUser updatedUser = userRepository.findUserByEmail("test@example.com");

        assertAll(
            () -> assertThat(updatedUser.getFirstName()).isEqualTo("Updated"),
            () -> assertThat(updatedUser.getLastName()).isEqualTo("Name"),
            () -> assertThat(updatedUser.getStreet()).isEqualTo("Street"),
            () -> assertThat(updatedUser.getHouseNr()).isEqualTo("123"),
            () -> assertThat(updatedUser.getCity()).isEqualTo("City"),
            () -> assertThat(updatedUser.getZipCode()).isEqualTo(1010),
            () -> assertThat(updatedUser.getCountry()).isEqualTo("Germany")
        );
    }

    @Test
    void updateUserData_forNonExistentUser_throwsNotFoundException() {
        UserUpdateDto updateDto = new UserUpdateDto(
            "First",
            "Last",
            null, null, null, null, null
        );

        assertThrows(NotFoundException.class,
            () -> userService.updateUserData("nonexistent@example.com", updateDto));
    }

    @Test
    void loadUserByUsername_withExistingUser_returnsUserDetails() {
        var userDetails = userService.loadUserByUsername("test@example.com");

        assertAll(
            () -> assertThat(userDetails).isNotNull(),
            () -> assertThat(userDetails.getUsername()).isEqualTo("test@example.com")
        );
    }

    @Test
    void loadUserByUsername_withNonExistentUser_throwsUsernameNotFoundException() {
        assertThrows(UsernameNotFoundException.class,
            () -> userService.loadUserByUsername("nonexistent@example.com"));
    }

    @Test
    void findApplicationUserByEmail_withExistingUser_returnsUser() {
        ApplicationUser user = userService.findApplicationUserByEmail("test@example.com");

        assertAll(
            () -> assertThat(user).isNotNull(),
            () -> assertThat(user.getEmail()).isEqualTo("test@example.com")
        );
    }

    @Test
    void findApplicationUserByEmail_withNonExistentUser_throwsNotFoundException() {
        assertThrows(NotFoundException.class,
            () -> userService.findApplicationUserByEmail("nonexistent@example.com"));
    }

    @Test
    void failedLoginAttempts_increaseAndBanAfterMaxAttempts() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("test@example.com")
            .withPassword("wrongpassword").build();

        for (int i = 1; i < CustomUserDetailService.MAX_FAILED_ATTEMPTS; i++) {
            assertThrows(BadCredentialsException.class, () -> userService.login(loginDto));
            ApplicationUser user = userRepository.findUserByEmail("test@example.com");
            assertThat(user.getFailedLoginAttempts()).isEqualTo(i);
            assertThat(user.isBanned()).isFalse();
        }

        BadCredentialsException exception = assertThrows(BadCredentialsException.class,
            () -> userService.login(loginDto));
        assertThat(exception.getMessage()).contains("Invalid");

        ApplicationUser bannedUser = userRepository.findUserByEmail("test@example.com");
        assertAll(
            () -> assertThat(bannedUser.getFailedLoginAttempts()).isEqualTo(CustomUserDetailService.MAX_FAILED_ATTEMPTS),
            () -> assertThat(bannedUser.isBanned()).isTrue()
        );
    }

    @Test
    void successfulLogin_afterFailedAttempts_resetsCounter() {
        UserLoginDto wrongLogin = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("test@example.com")
            .withPassword("wrongpassword").build();

        assertThrows(BadCredentialsException.class, () -> userService.login(wrongLogin));
        assertThrows(BadCredentialsException.class, () -> userService.login(wrongLogin));

        ApplicationUser userBefore = userRepository.findUserByEmail("test@example.com");
        assertThat(userBefore.getFailedLoginAttempts()).isEqualTo(2);

        // When - successful login
        UserLoginDto correctLogin = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("test@example.com")
            .withPassword("password").build();

        userService.login(correctLogin);

        // Then
        ApplicationUser userAfter = userRepository.findUserByEmail("test@example.com");
        assertAll(
            () -> assertThat(userAfter.getFailedLoginAttempts()).isZero(),
            () -> assertThat(userAfter.isBanned()).isFalse()
        );
    }

    @Test
    void getLoyaltyPoints_ofValidUser_returnsLoyaltyPoints() {
        ApplicationUser user = userRepository.findUserByEmail("test@example.com");
        user.setLoyaltyPoints(500);
        userRepository.save(user);

        int result = userService.getLoyaltyPoints(user.getEmail());

        assertAll(
            () -> assertEquals(user.getLoyaltyPoints(),result),
            () -> assertEquals(500,result)
        );
    }

    @Test
    void getLoyaltyPoints_ofNonExistentUser_throwsUsernameNotFoundException() {
        assertThrows(UsernameNotFoundException.class,
            () -> userService.getLoyaltyPoints("invalid@example.com")
        );
    }

    @Test
    void registrationOfAdmin_withValidData_createsUserAndReturnsToken() {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("new@example.com")
            .withPassword("password")
            .withConfirmPassword("password")
            .build();

        String token = null;
        try {
            token = userService.registrationOfAdmin(registrationDto);
        } catch (ValidationException | MessagingException ignored){

        }

        assertAll(
            () -> assertThat(userRepository.findUserByEmail("new@example.com")).isNotNull(),
            () -> assertTrue(userRepository.findUserByEmail("new@example.com").isAdmin())
        );
    }

    @Test
    void registrationOfAdmin_withExistingEmail_throwsAuthenticationServiceException() {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("test@example.com")
            .withPassword("password")
            .withConfirmPassword("password")
            .build();

        assertThrows(org.springframework.security.authentication.AuthenticationServiceException.class,
            () -> userService.registrationOfAdmin(registrationDto));
    }

    @Test
    void registrationOfAdmin_withInvalidData_throwsvalidationException() {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("")
            .withEmail("new@example.com")
            .withPassword("password")
            .withConfirmPassword("passord")
            .build();

        assertThrows(ValidationException.class,
            () -> userService.registrationOfAdmin(registrationDto));
    }
}