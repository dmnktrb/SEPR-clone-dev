package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserManagmentDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.ResetPassword;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.BannFailedException;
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
import at.ac.tuwien.sepr.groupphase.backend.service.ApplicationUserService;
import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.RegistrationValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import jakarta.mail.MessagingException;
import org.apache.juli.logging.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CustomUserDetailService implements ApplicationUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final OrderRepository orderRepository;
    private final ReceiptRepository receiptRepository;
    private final PaymentCardRepository paymentCardRepository;
    private final ApplicationUserMapper userMapper;
    private final RegistrationValidator registrationValidator;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final NewsPageRepository newsPageRepository;
    private final EmailService emailService;
    private final ResetPasswordRepository resetPasswordRepository;

    @Autowired
    public CustomUserDetailService(
        ApplicationUserRepository userRepository,
        TicketRepository ticketRepository,
        OrderRepository orderRepository,
        ReceiptRepository receiptRepository,
        PaymentCardRepository paymentCardRepository,
        ApplicationUserMapper applicationUserMapper,
        RegistrationValidator registrationValidator,
        PasswordEncoder passwordEncoder,
        JwtTokenizer jwtTokenizer,
        NewsPageRepository newsPageRepository,
        EmailService emailService,
        ResetPasswordRepository resetPasswordRepository

    ) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.orderRepository = orderRepository;
        this.receiptRepository = receiptRepository;
        this.paymentCardRepository = paymentCardRepository;
        this.userMapper = applicationUserMapper;
        this.registrationValidator = registrationValidator;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
        this.newsPageRepository = newsPageRepository;
        this.emailService = emailService;
        this.resetPasswordRepository = resetPasswordRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        LOGGER.info("Load all user by email {}", email);
        try {
            ApplicationUser applicationUser = findApplicationUserByEmail(email);

            return new CustomUserDetails(applicationUser);
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public ApplicationUser findApplicationUserByEmail(String email) {
        LOGGER.info("Find application user by email {}", email);
        ApplicationUser applicationUser = userRepository.findUserByEmail(email);
        if (applicationUser != null) {

            return applicationUser;
        }
        throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
    }

    @Override
    public String login(UserLoginDto userLoginDto) throws BadCredentialsException {
        UserDetails userDetails;
        try {
            userDetails = loadUserByUsername(userLoginDto.getEmail());
        } catch (UsernameNotFoundException ex) {
            throw new BadCredentialsException(GENERIC_LOGIN_ERROR);
        }

        if (userDetails == null) {
            throw new BadCredentialsException(GENERIC_LOGIN_ERROR);
        }

        if (!passwordEncoder.matches(userLoginDto.getPassword(), userDetails.getPassword())) {
            boolean gotBanned = handleFailedLoginAttempt(((CustomUserDetails) userDetails).getApplicationUser());
            throw new BadCredentialsException(GENERIC_LOGIN_ERROR);
        }

        // At this point, email + password are correct — now check account status
        if (!userDetails.isAccountNonLocked()) {
            throw new BadCredentialsException(GENERIC_LOGIN_ERROR);
        }

        if (!userDetails.isAccountNonExpired() || !userDetails.isCredentialsNonExpired()) {
            throw new BadCredentialsException("Your account credentials are no longer valid.");
        }

        resetFailedAttempts(((CustomUserDetails) userDetails).getApplicationUser());

        List<String> roles = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

        return jwtTokenizer.getAuthToken(userDetails.getUsername(), roles);
    }

    @Override
    public String registration(UserRegistrationDto userRegistrationDto) throws ValidationException {
        LOGGER.trace("registration({})", userRegistrationDto);

        registrationValidator.validateForRegistration(userRegistrationDto);

        boolean existsUserWithMail = userRepository.existsByEmailIgnoreCase(userRegistrationDto.email());
        if (!existsUserWithMail) {
            ApplicationUser newUser = userMapper.userRegistrationDtoToApplicationUser(userRegistrationDto);
            newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
            userRepository.save(newUser);
            return login(userMapper.userRegistrationDtoToUserLoginDto(userRegistrationDto));
        }
        throw new AuthenticationServiceException("Email is already used, choose another one");
    }

    @Override
    public String registrationOfAdmin(UserRegistrationDto userRegistrationDto) throws ValidationException, MessagingException {
        LOGGER.trace("registration({})", userRegistrationDto);

        registrationValidator.validateForRegistration(userRegistrationDto);

        boolean existsUserWithMail = userRepository.existsByEmailIgnoreCase(userRegistrationDto.email());

        if (!existsUserWithMail) {
            ApplicationUser newUser = userMapper.userRegistrationDtoToApplicationUser(userRegistrationDto);
            newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
            newUser.setAdmin(true);
            LOGGER.info(newUser.isAdmin() ? "Admin" : "Customer");
            userRepository.save(newUser);

            ResetPassword resetPassword = new ResetPassword();
            resetPassword.setUser(this.userRepository.getApplicationUserByEmail(userRegistrationDto.email()));
            resetPassword.setUuid(UUID.randomUUID());
            resetPassword.setValidUntil(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)));
            this.emailService.sendForgotEmailAsHtml(resetPassword, "New User");
            return login(userMapper.userRegistrationDtoToUserLoginDto(userRegistrationDto));
        }
        throw new AuthenticationServiceException("Email is already used, choose another one");
    }


    public void updateUserData(String email, UserUpdateDto userUpdateDto) throws ValidationException {
        LOGGER.trace("updating profile({})", userUpdateDto);
        ApplicationUser user = userRepository.findUserByEmail(email);

        registrationValidator.validateForUpdatingProfile(userUpdateDto);

        if (user == null) {
            throw new NotFoundException("User with email " + email + " not found");
        }
        if (userUpdateDto.firstName() != null) {
            user.setFirstName(userUpdateDto.firstName());
        }
        if (userUpdateDto.lastName() != null) {
            user.setLastName(userUpdateDto.lastName());
        }

        user.setCity(userUpdateDto.city());
        user.setStreet(userUpdateDto.street());
        user.setHouseNr(userUpdateDto.houseNr());
        user.setZipCode(userUpdateDto.zipCode());
        user.setCountry(userUpdateDto.country());

        userRepository.save(user);
    }


    @Override
    public void markNewsPageAsRead(long newsPageId, String email) {
        NewsPage read = newsPageRepository.findNewsPageById(newsPageId);
        if (read != null) {
            ApplicationUser user = userRepository.findUserByEmail(email);
            if (user != null) {
                List<NewsPage> readNews = user.getReadNews();
                readNews.add(read);
                user.setReadNews(readNews);
                userRepository.save(user);
            } else {
                throw new UsernameNotFoundException(String.format("Could not find the user with the email address %s", email));
            }
        } else {
            throw new NotFoundException(String.format("Could not find newsPage with id %s", newsPageId));
        }
    }

    @Override
    public void banUser(Long id) throws NotFoundException, BannFailedException {
        LOGGER.trace("BanUser({})", id);
        ApplicationUser user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find user with id: " + id));

        if (SecurityContextHolder.getContext().getAuthentication().getName().equals(user.getEmail())) {
            throw new BannFailedException("Admin cannot ban himself");
        }

        if (userRepository.existsByAdminTrueAndBannedFalseAndIdNot(id)) {
            user.setBanned(true);
            try {
                emailService.sendEmailWhenUsergetsBlockedByAdmin(user.getEmail(), "Account blocked by Admin", user.getFirstName() + " " + user.getLastName());
                LOGGER.debug("Sent email to user {} to notify him that his account got blocked by admin", user.getEmail());
            } catch (MessagingException e) {
                LOGGER.error("Could not send email to notify user that his account got blocked");
            }
            userRepository.save(user);
        } else {
            throw new BannFailedException("Ban failed, there would be no more admins left");
        }
    }

    @Override
    public void unBanUser(Long id) throws NotFoundException {
        LOGGER.trace("UnbanUser({})", id);
        ApplicationUser user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find user with id: " + id));

        resetFailedAttempts(user);
        try {
            emailService.sendEmailWhenUsergetsUnBlockedByAdmin(user.getEmail(), "Account unblocked by Admin", user.getFirstName() + " " + user.getLastName());
            LOGGER.debug("Sent email to user {} to notify him that his account got blocked by admin", user.getEmail());
        } catch (MessagingException e) {
            LOGGER.error("Could not send email to notify user that his account got blocked");
        }
    }

    @Override
    public int getLoyaltyPoints(String email) {
        ApplicationUser user = userRepository.findUserByEmail(email);

        if (user != null) {
            return user.getLoyaltyPoints();
        } else {
            throw new UsernameNotFoundException("Could not find user with email: " + email);
        }
    }

    @Transactional
    @Override
    public void deleteUser(Long id) throws NotFoundException, NoAdminRemainingException {
        if (userRepository.existsById(id)) {
            if (userRepository.existsByAdminTrueAndBannedFalseAndIdNot(id)) {
                for (Ticket ticket : ticketRepository.findTicketsByUserId(id)) {
                    ticket.setUser(null);
                    if (ticket.getPaymentStatus() == PaymentStatus.RESERVED) {
                        ticket.setPaymentStatus(PaymentStatus.CANCELLED);
                    }
                    ticketRepository.save(ticket);
                }

                for (Order order : orderRepository.findOrderByUserId(id)) {
                    order.setUser(null);
                    orderRepository.save(order);
                }

                for (Receipt receipt : receiptRepository.findReceiptByUserId(id)) {
                    receipt.setUser(null);
                    receiptRepository.save(receipt);
                }

                resetPasswordRepository.deleteByUserId(id);
                paymentCardRepository.deleteByApplicationUserId(id);

                userRepository.deleteById(id);
            } else {
                throw new NoAdminRemainingException("Cannot delete user because no admin would be remaining");
            }
        } else {
            throw new NotFoundException("User with id " + id + " not found.");
        }
    }

    @Override
    public void saveResetpassword(ResetPassword resetPassword) {
        LOGGER.info("Saving resetpassword {}", resetPassword);
        this.resetPasswordRepository.save(resetPassword);
    }

    @Override
    public void sendForgotEmail(String email, String location) throws MessagingException {
        LOGGER.info("sendForgotEmail({}, {})", email, location);
        if (this.resetPasswordRepository.containsResetPasswordForEmail(email) == null) {
            ResetPassword resetPassword = new ResetPassword();
            resetPassword.setUser(this.userRepository.getApplicationUserByEmail(email));
            resetPassword.setUuid(UUID.randomUUID());
            resetPassword.setValidUntil(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)));
            this.resetPasswordRepository.save(resetPassword);
            this.emailService.sendForgotEmailAsHtml(resetPassword, location);
        } else {
            throw new MessagingException("Email was already sent, please check your inbox!");
        }
    }

    @Override
    public boolean resetPassword(String password, String uuid) {
        LOGGER.info("ResetPassword with uuid, {})", uuid);
        ResetPassword resetPassword = this.resetPasswordRepository.getResetPasswordByUuid(UUID.fromString(uuid));
        if (resetPassword != null) {
            if (resetPassword.getValidUntil().before(Date.from(Instant.now()))) {
                LOGGER.warn("Reset token expired");
                this.resetPasswordRepository.delete(resetPassword);
                return false;
            } else {
                this.userRepository.changePasswordToNewPassword(passwordEncoder.encode(password), resetPassword.getUser().getId());
                LOGGER.info("Reset password successful");
                this.resetPasswordRepository.delete(resetPassword);
                LOGGER.info("Deleted Password Reset Instance");
                return true;
            }

        } else {
            throw new NotFoundException(String.format("Could not find reset password with uuid %s", uuid));
        }
    }

    @Override
    public List<UserManagmentDataDto> getAllWithoutCurrent(String email) {
        LOGGER.info("Getting all Users without current user based on email {}", email);
        return userRepository
            .getAllUsersWithoutCurrentBasedOnCurrentEmail(email).stream()
            .map(userMapper::applicationUserToUserManagmentDataDto)
            .toList();
    }

    @Override
    public List<UserManagmentDataDto> getSearchedWithoutCurrent(String email, SearchForUserDto dto) throws ValidationException {
        LOGGER.info("getUsersByFilters: {}", dto);
        registrationValidator.validateForFilter(dto);
        return userRepository
            .findUsersByFilter(
                dto.email(),
                dto.admin(),
                dto.banned(),
                email
            ).stream()
            .map(userMapper::applicationUserToUserManagmentDataDto)
            .toList();
    }


    private void resetFailedAttempts(ApplicationUser user) {
        user.setFailedLoginAttempts(0);
        user.setBanned(false);
        userRepository.save(user);
    }

    private boolean handleFailedLoginAttempt(ApplicationUser user) {
        boolean gotBanned = false;
        if (user.isAdmin() && !userRepository.existsByAdminTrueAndBannedFalseAndIdNot(user.getId())) {
            return false;
        }

        int newFailAttempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(newFailAttempts);
        if (newFailAttempts >= MAX_FAILED_ATTEMPTS) {
            if (newFailAttempts == MAX_FAILED_ATTEMPTS) {
                try {
                    emailService.sendEmailWhenUsergetsBlocked(user.getEmail(), "Account blocked", user.getFirstName() + " " + user.getLastName());
                    LOGGER.debug("Sent email to user {} to notify him that his account got blocked", user.getEmail());
                } catch (MessagingException e) {
                    LOGGER.error("Could not send email to notify user that his account got blocked");
                }
            }
            user.setBanned(true);
            gotBanned = true;

        }
        userRepository.save(user);
        return gotBanned;
    }
}