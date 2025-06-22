package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.BannFailedException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NoAdminRemainingException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ResetPasswordRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.CustomUserDetails;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.CustomUserDetailService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.RegistrationValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceUnitTest {

    @Mock
    private ApplicationUserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private NewsPageRepository newsPageRepository;
    @Mock
    private JwtTokenizer jwtTokenizer;
    @Mock
    private RegistrationValidator registrationValidator;
    @Mock
    private EmailService emailService;
    @Mock
    private ApplicationUserMapper userMapper; // Add this to your mocks
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ReceiptRepository receiptRepository;
    @Mock
    private ResetPasswordRepository resetPasswordRepository;
    @Mock
    private PaymentCardRepository paymentCardRepository;

    @InjectMocks
    private CustomUserDetailService userService;

    private final String email = "test@example.com";
    private final String rawPassword = "securePassword123";
    private ApplicationUser testUser;

    @BeforeEach
    public void setup() {
        testUser = new ApplicationUser.Builder()
            .withFirstName("Test")
            .withLastName("User")
            .withEmail(email)
            .withPassword("encodedPassword")
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(0)
            .withFailedLoginAttempts(0)
            .withReadNews(Collections.emptyList())
            .build();
    }

    @Test
    public void login_withCorrectCredentials_returnsToken() {
        // Arrange
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword(rawPassword)
            .build();

        when(userRepository.findUserByEmail(email)).thenReturn(testUser);
        when(passwordEncoder.matches(rawPassword, testUser.getPassword())).thenReturn(true);
        when(jwtTokenizer.getAuthToken(anyString(), anyList())).thenReturn("mockToken"); // Add this line

        // Act
        String token = userService.login(loginDto);

        // Assert
        assertNotNull(token);
        verify(userRepository, times(1)).save(testUser); // Verify login attempts are reset
    }

    @Test
    public void login_withWrongPassword_throwsException() {
        // Arrange
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword("Wrong password")
            .build();
        when(userRepository.findUserByEmail(email)).thenReturn(testUser);
        when(passwordEncoder.matches("Wrong password", testUser.getPassword())).thenReturn(false); // Changed to match test case

        // Act & Assert
        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () -> {
            userService.login(loginDto);
        });

        assertEquals(CustomUserDetailService.GENERIC_LOGIN_ERROR, exception.getMessage());
        verify(userRepository, times(1)).save(testUser); // Verify failed attempt is recorded
    }

    @Test
    public void login_withBannedAccount_throwsException() {
        // Arrange
        testUser.setBanned(true);
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword(rawPassword)
            .build();

        when(userRepository.findUserByEmail(email)).thenReturn(testUser);
        when(passwordEncoder.matches(rawPassword, testUser.getPassword())).thenReturn(true);

        // Act & Assert
        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () -> {
            userService.login(loginDto);
        });

        assertEquals("Invalid email or password.", exception.getMessage());
    }

    @Test
    public void login_with5FailedAttempts_userGetsBanned() throws Exception {
        // Arrange
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail(email)
            .withPassword("Wrong password")
            .build();

        when(userRepository.findUserByEmail(email)).thenReturn(testUser);
        when(passwordEncoder.matches("Wrong password", testUser.getPassword())).thenReturn(false); // Changed to match test case

        // Capture saved users
        ApplicationUser[] savedUsers = new ApplicationUser[5];
        when(userRepository.save(any(ApplicationUser.class))).thenAnswer(invocation -> {
            ApplicationUser user = invocation.getArgument(0);
            for (int i = 0; i < savedUsers.length; i++) {
                if (savedUsers[i] == null) {
                    savedUsers[i] = user;
                    break;
                }
            }
            return user;
        });

        // Act - 5 failed attempts
        for (int i = 0; i < 5; i++) {
            try {
                userService.login(loginDto);
            } catch (BadCredentialsException ignored) {
            }
        }

        // Assert
        verify(userRepository, times(5)).save(any(ApplicationUser.class));
        verify(emailService, times(1)).sendEmailWhenUsergetsBlocked(anyString(), anyString(), anyString());

        // Verify the final saved user is banned
        assertTrue(savedUsers[4].isBanned(), "User should be banned after 5 attempts");
        assertEquals(5, savedUsers[4].getFailedLoginAttempts(), "Should have 5 failed attempts");
    }

    @Test
    public void registration_withValidData_createsUserAndReturnsToken() throws ValidationException {
        // Arrange
        UserRegistrationDto registrationDto = new UserRegistrationDto(
            "Max", "Mustermann", "new@example.com", "password", "password",
            "Street", "10", "City", 1010, "Country"
        );

        ApplicationUser newUser = new ApplicationUser.Builder()
            .withFirstName("Max")
            .withLastName("Mustermann")
            .withEmail("new@example.com")
            .withPassword("password")
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(0)
            .withFailedLoginAttempts(0)
            .withReadNews(Collections.emptyList())
            .build();

        ApplicationUser savedUser = new ApplicationUser.Builder()
            .withFirstName("Max")
            .withLastName("Mustermann")
            .withEmail("new@example.com")
            .withPassword("encodedPassword")
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(0)
            .withFailedLoginAttempts(0)
            .withReadNews(Collections.emptyList())
            .build();

        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail("new@example.com")
            .withPassword("password")
            .build();

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        // Mock repository and mapper behavior
        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
        when(userMapper.userRegistrationDtoToApplicationUser(any(UserRegistrationDto.class))).thenReturn(newUser);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(ApplicationUser.class))).thenReturn(savedUser);
        when(userMapper.userRegistrationDtoToUserLoginDto(registrationDto)).thenReturn(loginDto);
        when(userRepository.findUserByEmail("new@example.com")).thenReturn(savedUser);
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);
        when(jwtTokenizer.getAuthToken("new@example.com", List.of("ROLE_USER"))).thenReturn("mockToken");

        // Act
        String token = userService.registration(registrationDto);

        // Assert
        assertNotNull(token);
        assertEquals("mockToken", token);

        verify(userRepository).existsByEmailIgnoreCase("new@example.com");
        verify(passwordEncoder).encode("password");
        verify(userRepository, times(2)).save(any(ApplicationUser.class));  // <-- Allow 2 saves here
        verify(jwtTokenizer).getAuthToken("new@example.com", List.of("ROLE_USER"));
    }




    @Test
    public void markNewsPageAsRead_withValidData_marksNewsAsRead() {
        // Arrange
        NewsPage news = new NewsPage();
        news.setId(1L);
        testUser.setReadNews(new java.util.ArrayList<>()); // Ensure mutable list

        when(newsPageRepository.findNewsPageById(1L)).thenReturn(news);
        when(userRepository.findUserByEmail(email)).thenReturn(testUser);
        when(userRepository.save(any(ApplicationUser.class))).thenReturn(testUser);

        // Act
        userService.markNewsPageAsRead(1L, email);

        // Assert
        verify(userRepository).save(argThat(user ->
            user.getReadNews() != null && user.getReadNews().contains(news)
        ));
    }

    @Test
    public void updateUserData_withValidDto_updatesUserDataCorrectly() throws ValidationException {
        // Arrange
        UserUpdateDto dto = new UserUpdateDto(
            "NewFirst", "NewLast", "Vienna", "Street", "10", 1020, "Austria"
        );

        when(userRepository.findUserByEmail(email)).thenReturn(testUser);
        doNothing().when(registrationValidator).validateForUpdatingProfile(dto);

        // Act
        userService.updateUserData(email, dto);

        // Assert
        verify(userRepository).save(argThat(user ->
            "NewFirst".equals(user.getFirstName()) &&
                "NewLast".equals(user.getLastName()) &&
                "Vienna".equals(user.getCity()) &&
                "Street".equals(user.getStreet()) &&
                "10".equals(user.getHouseNr()) &&
                1020 == user.getZipCode() &&
                "Austria".equals(user.getCountry())
        ));
    }

    @Test
    public void findApplicationUserByEmail_withNonexistentEmail_throwsNotFoundException() {
        // Arrange
        when(userRepository.findUserByEmail("nonexistent@example.com")).thenReturn(null);

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.findApplicationUserByEmail("nonexistent@example.com");
        });

        assertTrue(exception.getMessage().contains("Could not find the user with the email address"));
    }

    @Test
    public void banUser_withValidId_bansUserSuccessfully() throws NotFoundException, BannFailedException {
        // Arrange
        Long userId = 1L;
        ApplicationUser adminUser = new ApplicationUser.Builder()
            .withId(2L)
            .withEmail("admin@example.com")
            .withAdmin(true)
            .build();

        testUser.setId(userId);
        testUser.setAdmin(false);

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByAdminTrueAndBannedFalseAndIdNot(userId)).thenReturn(true);
        when(userRepository.save(any(ApplicationUser.class))).thenReturn(testUser);

        // Mock security context to return admin user email
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("admin@example.com");
        SecurityContextHolder.setContext(securityContext);

        // Act
        userService.banUser(userId);

        // Assert
        verify(userRepository).save(argThat(user ->
            user.isBanned() && user.getId().equals(userId)
        ));
    }

    @Test
    public void banUser_whenBanningSelf_throwsBannFailedException() {
        // Arrange
        Long userId = 1L;
        testUser.setId(userId);
        testUser.setAdmin(true);

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Mock security context to return same user email
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        SecurityContextHolder.setContext(securityContext);

        // Act & Assert
        BannFailedException exception = assertThrows(BannFailedException.class, () -> {
            userService.banUser(userId);
        });

        assertEquals("Admin cannot ban himself", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    public void banUser_whenNoAdminsLeft_throwsBannFailedException() {
        // Arrange
        Long userId = 1L;
        testUser.setId(userId);
        testUser.setAdmin(true);

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByAdminTrueAndBannedFalseAndIdNot(userId)).thenReturn(false);

        // Mock security context to return different admin email
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("admin@example.com");
        SecurityContextHolder.setContext(securityContext);

        // Act & Assert
        BannFailedException exception = assertThrows(BannFailedException.class, () -> {
            userService.banUser(userId);
        });

        assertEquals("Ban failed, there would be no more admins left", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    public void banUser_withNonexistentId_throwsNotFoundException() {
        // Arrange
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.banUser(userId);
        });

        assertTrue(exception.getMessage().contains("Could not find user with id: " + userId));
    }

    @Test
    public void unBanUser_withValidId_unbansUserAndResetsAttempts() throws NotFoundException {
        // Arrange
        Long userId = 1L;
        testUser.setId(userId);
        testUser.setBanned(true);
        testUser.setFailedLoginAttempts(5);

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(ApplicationUser.class))).thenReturn(testUser);

        // Act
        userService.unBanUser(userId);

        // Assert
        verify(userRepository).save(argThat(user ->
            !user.isBanned() && user.getFailedLoginAttempts() == 0
        ));
    }

    @Test
    public void unBanUser_withNonexistentId_throwsNotFoundException() {
        // Arrange
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.unBanUser(userId);
        });

        assertTrue(exception.getMessage().contains("Could not find user with id: " + userId));
    }

    @Test
    public void deleteUser_withValidIdAndOtherAdmins_deletesUserAndUpdatesTicketsAndOrders() throws Exception {
        // Arrange
        Long userId = 1L;
        ApplicationUser userToDelete = new ApplicationUser.Builder()
            .withId(userId)
            .withAdmin(false)
            .build();

        // Mock other admin exists
        when(userRepository.existsById(userId)).thenReturn(true);
        when(userRepository.existsByAdminTrueAndBannedFalseAndIdNot(userId)).thenReturn(true);

        // Mock associated tickets
        Ticket reservedTicket = new Ticket();
        reservedTicket.setPaymentStatus(PaymentStatus.RESERVED);
        Ticket paidTicket = new Ticket();
        paidTicket.setPaymentStatus(PaymentStatus.PAYED);
        when(ticketRepository.findTicketsByUserId(userId)).thenReturn(List.of(reservedTicket, paidTicket));

        // Mock associated orders
        Order order = new Order();
        when(orderRepository.findOrderByUserId(userId)).thenReturn(List.of(order));

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository).deleteById(userId);

        // Verify ticket updates
        assertNull(reservedTicket.getUser());
        assertEquals(PaymentStatus.CANCELLED, reservedTicket.getPaymentStatus());
        assertNull(paidTicket.getUser());
        assertEquals(PaymentStatus.PAYED, paidTicket.getPaymentStatus()); // Should remain unchanged
        verify(ticketRepository, times(2)).save(any(Ticket.class));

        // Verify order updates
        assertNull(order.getUser());
        verify(orderRepository).save(order);
    }

    @Test
    public void deleteUser_whenNoOtherAdminsExist_throwsNoAdminRemainingException() {
        // Arrange
        Long userId = 1L;
        ApplicationUser lastAdmin = new ApplicationUser.Builder()
            .withId(userId)
            .withAdmin(true)
            .build();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(userRepository.existsByAdminTrueAndBannedFalseAndIdNot(userId)).thenReturn(false);

        // Act & Assert
        NoAdminRemainingException exception = assertThrows(NoAdminRemainingException.class, () -> {
            userService.deleteUser(userId);
        });

        assertEquals("Cannot delete user because no admin would be remaining", exception.getMessage());
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    public void deleteUser_whenUserDoesNotExist_throwsNotFoundException() {
        // Arrange
        Long userId = 999L;
        when(userRepository.existsById(userId)).thenReturn(false);

        // Act & Assert
        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.deleteUser(userId);
        });

        assertEquals("User with id " + userId + " not found.", exception.getMessage());
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    public void deleteUser_whenDeletingAdminWithOtherAdmins_deletesSuccessfully() throws Exception {
        // Arrange
        Long userId = 1L;
        ApplicationUser adminToDelete = new ApplicationUser.Builder()
            .withId(userId)
            .withAdmin(true)
            .build();

        // Mock other admin exists
        when(userRepository.existsById(userId)).thenReturn(true);
        when(userRepository.existsByAdminTrueAndBannedFalseAndIdNot(userId)).thenReturn(true);

        // No tickets or orders to simplify test
        when(ticketRepository.findTicketsByUserId(userId)).thenReturn(Collections.emptyList());
        when(orderRepository.findOrderByUserId(userId)).thenReturn(Collections.emptyList());

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository).deleteById(userId);
    }

    @Test
    public void deleteUser_whenUserHasNoTicketsOrOrders_deletesSuccessfully() throws Exception {
        // Arrange
        Long userId = 1L;
        ApplicationUser userToDelete = new ApplicationUser.Builder()
            .withId(userId)
            .withAdmin(false)
            .build();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(userRepository.existsByAdminTrueAndBannedFalseAndIdNot(userId)).thenReturn(true);
        when(ticketRepository.findTicketsByUserId(userId)).thenReturn(Collections.emptyList());
        when(orderRepository.findOrderByUserId(userId)).thenReturn(Collections.emptyList());

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository).deleteById(userId);
        verify(ticketRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    public void getLoyaltyPoints_withValidEmail_returnsLoyaltyPoints() {
        testUser.setLoyaltyPoints(42);
        when(userRepository.findUserByEmail(email)).thenReturn(testUser);

        int points = userService.getLoyaltyPoints(email);

        assertEquals(42, points);
        verify(userRepository).findUserByEmail(email);
    }

    @Test
    public void getLoyaltyPoints_withInvalidEmail_throwsUsernameNotFoundException() {
        when(userRepository.findUserByEmail(email)).thenReturn(null);

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () ->
            userService.getLoyaltyPoints(email)
        );

        assertTrue(exception.getMessage().contains("Could not find user with email"));
        verify(userRepository).findUserByEmail(email);
    }

    @Test
    public void registrationOfAdmin_withValidData_createsAdminAndReturnsToken() throws ValidationException, MessagingException {
        // Arrange
        UserRegistrationDto registrationDto = new UserRegistrationDto(
            "Max", "Mustermann", "new@example.com", "password", "password",
            "Street", "10", "City", 1010, "Country"
        );

        ApplicationUser newUser = new ApplicationUser.Builder()
            .withFirstName("Max")
            .withLastName("Mustermann")
            .withEmail("new@example.com")
            .withPassword("password")
            .withAdmin(true)
            .withBanned(false)
            .withLoyaltyPoints(0)
            .withFailedLoginAttempts(0)
            .withReadNews(Collections.emptyList())
            .build();

        ApplicationUser savedUser = new ApplicationUser.Builder()
            .withFirstName("Max")
            .withLastName("Mustermann")
            .withEmail("new@example.com")
            .withPassword("encodedPassword")
            .withAdmin(true)
            .withBanned(false)
            .withLoyaltyPoints(0)
            .withFailedLoginAttempts(0)
            .withReadNews(Collections.emptyList())
            .build();

        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.anUserLoginDto()
            .withEmail("new@example.com")
            .withPassword("password")
            .build();

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        // Mock repository and mapper behavior
        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
        when(userMapper.userRegistrationDtoToApplicationUser(any(UserRegistrationDto.class))).thenReturn(newUser);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(ApplicationUser.class))).thenReturn(savedUser);
        when(userMapper.userRegistrationDtoToUserLoginDto(registrationDto)).thenReturn(loginDto);
        when(userRepository.findUserByEmail("new@example.com")).thenReturn(savedUser);
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);
        when(jwtTokenizer.getAuthToken("new@example.com", List.of("ROLE_ADMIN","ROLE_USER"))).thenReturn("mockToken");

        // Act
        String token = userService.registrationOfAdmin(registrationDto);

        // Assert
        assertNotNull(token);
        assertEquals("mockToken", token);

        verify(userRepository).existsByEmailIgnoreCase("new@example.com");
        verify(passwordEncoder).encode("password");
        verify(userRepository, times(2)).save(any(ApplicationUser.class));  // <-- Allow 2 saves here
        verify(jwtTokenizer).getAuthToken("new@example.com", List.of("ROLE_ADMIN","ROLE_USER"));
    }

    @Test
    public void registrationOfAdmin_withInvalidData_throwsValidationException() throws ValidationException {
        // Arrange
        UserRegistrationDto invalidDto = new UserRegistrationDto(
            "", "", "invalid-email", "", "",
            "", "", "", 0, ""
        );

        doThrow(new ValidationException("Validation failed", List.of("Failed")))
            .when(registrationValidator).validateForRegistration(invalidDto);

        // Act & Assert
        assertThrows(ValidationException.class, () -> userService.registrationOfAdmin(invalidDto));

        verify(registrationValidator).validateForRegistration(invalidDto);
        verifyNoMoreInteractions(userRepository, passwordEncoder, jwtTokenizer, userMapper);
    }

    @Test
    public void registrationOfAdmin_withExistingEmail_throwsAuthenticationServiceException() throws ValidationException {
        // Arrange
        UserRegistrationDto registrationDto = new UserRegistrationDto(
            "Max", "Mustermann", "existing@example.com", "password", "password",
            "Street", "10", "City", 1010, "Country"
        );

        when(userRepository.existsByEmailIgnoreCase("existing@example.com")).thenReturn(true);

        // Act & Assert
        AuthenticationServiceException exception = assertThrows(AuthenticationServiceException.class,
            () -> userService.registrationOfAdmin(registrationDto));

        assertEquals("Email is already used, choose another one", exception.getMessage());

        verify(registrationValidator).validateForRegistration(registrationDto);
        verify(userRepository).existsByEmailIgnoreCase("existing@example.com");
        verifyNoMoreInteractions(userRepository, passwordEncoder, jwtTokenizer, userMapper);
    }
}