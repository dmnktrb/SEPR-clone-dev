package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.ApplicationUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class UserServiceUnitTest {
    @Autowired
    private ApplicationUserService userService;

    @Autowired
    private ApplicationUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private NewsPageRepository newsPageRepository;

    private final String email = "test@example.com";
    private final String rawPassword = "securePassword123";

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();

        ApplicationUser user = new ApplicationUser.Builder()
            .withFirstName("Test")
            .withLastName("User")
            .withEmail(email)
            .withPassword(passwordEncoder.encode(rawPassword))
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(0)
            .withReadNews(List.of())
            .build();

        userRepository.save(user);
    }

    @Test
    public void login_withCorrectCredentials_returnsToken() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword(rawPassword)
            .build();

        String token = userService.login(loginDto);

        assertAll(
            () -> assertNotNull(token),
            () -> assertTrue(token.startsWith("Bearer ey"), "JWT token should typically start with 'ey'")
        );
    }

    @Test
    public void login_withWrongPassword_throwsException() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword("wrongPassword")
            .build();

        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () -> {
            userService.login(loginDto);
        });

        assertAll(
            () -> assertNotNull(exception),
            () -> assertTrue(exception.getMessage().contains(ApplicationUserService.GENERIC_LOGIN_ERROR))
        );
    }

    @Test
    public void login_withNonexistentEmail_throwsException() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail("nonexistent@example.com")
            .withPassword("irrelevant")
            .build();

        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () -> {
            userService.login(loginDto);
        });

        assertAll(
            () -> assertNotNull(exception),
            () -> assertTrue(exception.getMessage().contains(ApplicationUserService.GENERIC_LOGIN_ERROR))
        );
    }

    @Test
    public void login_with5FailedAttempts_userGetsBanned() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword("wrongPassword")
            .build();

        for (int i = 0; i < 5; i++) {
            try {
                userService.login(loginDto);
            } catch (BadCredentialsException ignored) {
            }
        }

        ApplicationUser user = userRepository.findUserByEmail(email);

        assertAll(
            () -> assertNotNull(user),
            () -> assertEquals(5, user.getFailedLoginAttempts(), "Expected 5 failed login attempts"),
            () -> assertTrue(user.isBanned(), "User should be banned after 5 failed attempts")
        );
    }

    @Test
    public void login_with2FailedAttempts_failedLoginAttemptsIs2() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword("wrongPassword")
            .build();

        for (int i = 0; i < 2; i++) {
            try {
                userService.login(loginDto);
            } catch (BadCredentialsException ignored) {
            }
        }

        ApplicationUser user = userRepository.findUserByEmail(email);

        assertAll(
            () -> assertNotNull(user),
            () -> assertEquals(2, user.getFailedLoginAttempts(), "Expected 2 failed login attempts"),
            () -> assertFalse(user.isBanned(), "User should not be banned after only 2 failed attempts")
        );
    }

    @Test
    public void login_CorrectAfter2FailedAttempts_failedLoginAttemptsIs0() {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword("wrongPassword")
            .build();

        for (int i = 0; i < 2; i++) {
            try {
                userService.login(loginDto);
            } catch (BadCredentialsException ignored) {
            }
        }

        UserLoginDto loginDtoCorrect = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword(rawPassword)
            .build();

        String token = userService.login(loginDtoCorrect);
        ApplicationUser user = userRepository.findUserByEmail(email);
        assertAll(
            () -> assertNotNull(token),
            () -> assertTrue(token.startsWith("Bearer ey"), "JWT token should typically start with 'ey'"),
            () -> assertEquals(0, user.getFailedLoginAttempts(), "Expected 0 failed login attempts")
        );
    }


    @Test
    public void registration_withValidData_createsUserAndReturnsToken() throws ValidationException {
        String newEmail = "newuser@example.com";
        String pw = "newPassword123";
        UserRegistrationDto registrationDto = UserRegistrationDto.builder().withFirstName("Max")
            .withLastName("Mustermann")
            .withEmail(newEmail)
            .withPassword(pw)
            .withConfirmPassword(pw)
            .withStreet("Main Street")
            .withHouseNr("10")
            .withCountry("Germany")
            .withZipCode(1010)
            .build();

        String token = userService.registration(registrationDto);

        ApplicationUser createdUser = userRepository.findUserByEmail(newEmail);

        assertAll(
            () -> assertNotNull(token),
            () -> assertTrue(token.startsWith("Bearer ey"), "JWT token should typically start with 'ey'"),
            () -> assertNotNull(createdUser),
            () -> assertEquals("Max", createdUser.getFirstName()),
            () -> assertEquals("Mustermann", createdUser.getLastName()),
            () -> assertEquals("Germany", createdUser.getCountry()),
            () -> assertTrue(passwordEncoder.matches(pw, createdUser.getPassword()), "Password should be encoded and match original")
        );
    }

    @Test
    public void registration_withDuplicateEmail_throwsAuthenticationServiceException() {
        UserRegistrationDto duplicateDto = UserRegistrationDto.builder()
            .withFirstName("Max")
            .withLastName("Mustermann")
            .withEmail(email)
            .withPassword(rawPassword)
            .withConfirmPassword(rawPassword)
            .withStreet("Main Street")
            .withHouseNr("10")
            .withCountry("Germany")
            .withZipCode(1010)
            .build();


        AuthenticationServiceException exception = assertThrows(AuthenticationServiceException.class, () -> {
            userService.registration(duplicateDto);
        });

        assertTrue(exception.getMessage().contains("Email is already used"));
    }

    @Test
    public void registration_withNonMatchingPasswords_throwsValidationException() {
        UserRegistrationDto invalidDto = UserRegistrationDto.builder()
            .withFirstName("Max")
            .withLastName("Mustermann")
            .withEmail("example@mail.com")
            .withPassword("Password1")
            .withConfirmPassword("Password12")
            .withStreet("Main Street")
            .withHouseNr("10")
            .withCountry("Germany")
            .withZipCode(1010)
            .build();

        assertThrows(ValidationException.class, () -> {
            userService.registration(invalidDto);
        });
    }

    @Test
    public void markNewsPageAsRead_withValidData_marksNewsAsRead() {
        NewsPage news = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title")
            .withSummary("Example Summary")
            .withText("Example text")
            .build();

        newsPageRepository.save(news);

        NewsPage toMarkAsRead = newsPageRepository.findNewsPageById(news.getId());
        userService.markNewsPageAsRead(toMarkAsRead.getId(), email);

        ApplicationUser user = userRepository.findUserByEmail(email);
        List<NewsPage> readNews = user.getReadNews();

        assertAll(
            () -> assertFalse(readNews.isEmpty()),
            () -> assertTrue(readNews.contains(toMarkAsRead))
        );
    }

    @Test
    public void markNewsPageAsRead_withNotValidNewsPage_throwsNotFoundException() {
        ApplicationUser user = userRepository.findUserByEmail(email);

        assertThrows(NotFoundException.class, () -> {
            userService.markNewsPageAsRead(-100, user.getEmail());
        });
    }

    @Test
    public void markNewsPageAsRead_withNotValidUser_throwsUsernameNotFoundException() {
        NewsPage news = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title")
            .withSummary("Example Summary")
            .withText("Example text")
            .build();

        newsPageRepository.save(news);

        assertThrows(UsernameNotFoundException.class, () -> {
            userService.markNewsPageAsRead(news.getId(),"invalidEmail@email.at");
        });
    }


    @Test
    public void updateUserData_withValidDto_updatesUserDataCorrectly() throws ValidationException {
        UserUpdateDto dto = new UserUpdateDto(
            "NewFirst", "NewLast", "Vienna", "Street", "10", 1020, "Austria"
        );

        userService.updateUserData(email, dto);

        ApplicationUser updatedUser = userRepository.findUserByEmail(email);

        assertAll(
            () -> assertEquals("NewFirst", updatedUser.getFirstName()),
            () -> assertEquals("NewLast", updatedUser.getLastName()),
            () -> assertEquals("Vienna", updatedUser.getCity()),
            () -> assertEquals("Street", updatedUser.getStreet()),
            () -> assertEquals("10", updatedUser.getHouseNr()),
            () -> assertEquals(1020, updatedUser.getZipCode()),
            () -> assertEquals("Austria", updatedUser.getCountry())
        );
    }

    @Test
    public void updateUserData_withInvalidCountry_updatesUserDataCorrectly() throws ValidationException {
        UserUpdateDto dto = new UserUpdateDto(
            "NewFirst", "NewLast", "Vienna", "Street", "10", 1020, "Atlantis"
        );

        assertThrows(ValidationException.class, () -> userService.updateUserData(email, dto));
    }

    @Test
    public void updateUserData_withNullFields_doesNotChangeThoseFields() throws ValidationException {
        ApplicationUser originalUser = userRepository.findUserByEmail(email);

        UserUpdateDto dto = new UserUpdateDto(
            null, null, "NewCity", null, null, 9999, "Austria"
        );

        userService.updateUserData(email, dto);
        ApplicationUser updatedUser = userRepository.findUserByEmail(email);

        assertAll(
            () -> assertEquals(originalUser.getFirstName(), updatedUser.getFirstName()),
            () -> assertEquals(originalUser.getLastName(), updatedUser.getLastName()),
            () -> assertEquals("NewCity", updatedUser.getCity()),
            () -> assertEquals(originalUser.getStreet(), updatedUser.getStreet()),
            () -> assertEquals(originalUser.getHouseNr(), updatedUser.getHouseNr()),
            () -> assertEquals(9999, updatedUser.getZipCode()),
            () -> assertEquals("Austria", updatedUser.getCountry())
        );
    }
}
