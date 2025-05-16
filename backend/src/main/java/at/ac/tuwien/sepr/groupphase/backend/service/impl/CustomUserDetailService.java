package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.CustomUserDetails;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.ApplicationUserService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.RegistrationValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Objects;

@Service
public class CustomUserDetailService implements ApplicationUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserRepository userRepository;
    private final ApplicationUserMapper userMapper;
    private final RegistrationValidator registrationValidator;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final NewsPageRepository newsPageRepository;

    @Autowired
    public CustomUserDetailService(
        ApplicationUserRepository userRepository,
        ApplicationUserMapper applicationUserMapper,
        RegistrationValidator registrationValidator,
        PasswordEncoder passwordEncoder,
        JwtTokenizer jwtTokenizer,
        NewsPageRepository newsPageRepository) {
        this.userRepository = userRepository;
        this.userMapper = applicationUserMapper;
        this.registrationValidator = registrationValidator;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
        this.newsPageRepository = newsPageRepository;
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
            boolean gotBanned = increaseFailedAttempts(((CustomUserDetails) userDetails).getApplicationUser());
            String banMess = gotBanned ? ". Your account got banned, please contact Support" : "";
            throw new BadCredentialsException(GENERIC_LOGIN_ERROR + banMess);
        }

        // At this point, email + password are correct — now check account status
        if (!userDetails.isAccountNonLocked()) {
            throw new BadCredentialsException("Your account is locked. Please contact support.");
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

    public void updateUserData(String email, UserUpdateDto userUpdateDto) {
        LOGGER.trace("updating profile({})", userUpdateDto);
        ApplicationUser user = userRepository.findUserByEmail(email);

        if (user == null) {
            throw new NotFoundException("User with email " + email + " not found");
        }

        boolean existsUserWithMail = !email.equals(userUpdateDto.email()) && userRepository.existsByEmailIgnoreCase(userUpdateDto.email());

        if (!existsUserWithMail) {
            if (userUpdateDto.firstName() != null) {
                user.setFirstName(userUpdateDto.firstName());
            }
            if (userUpdateDto.lastName() != null) {
                user.setLastName(userUpdateDto.lastName());
            }
            if (userUpdateDto.email() != null) {
                user.setEmail(userUpdateDto.email());
            }
            if (userUpdateDto.street() != null) {
                user.setStreet(userUpdateDto.street());
            }
            if (userUpdateDto.houseNr() != null) {
                user.setHouseNr(userUpdateDto.houseNr());
            }
            if (userUpdateDto.zipCode() != null) {
                user.setZipCode(userUpdateDto.zipCode());
            }
            if (userUpdateDto.country() != null) {
                user.setCountry(userUpdateDto.country());
            }

            userRepository.save(user);
        }
        throw new AuthenticationServiceException("Email is already used, choose another one");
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

    private void resetFailedAttempts(ApplicationUser user) {
        user.setFailedLoginAttempts(0);
        user.setBanned(false);
        userRepository.save(user);
    }

    private boolean increaseFailedAttempts(ApplicationUser user) {
        boolean gotBanned = false;
        int newFailAttempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(newFailAttempts);
        if (newFailAttempts >= MAX_FAILED_ATTEMPTS) {
            user.setBanned(true);
            gotBanned = true;

        }
        userRepository.save(user);
        return gotBanned;
    }
}
