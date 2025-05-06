package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.CustomUserDetails;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.ApplicationUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailService implements ApplicationUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;

    @Autowired
    public CustomUserDetailService(ApplicationUserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenizer jwtTokenizer) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        LOGGER.info("Load all user by email {}", email);
        try {
            at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser applicationUser = findApplicationUserByEmail(email);

            return new CustomUserDetails(applicationUser);
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser findApplicationUserByEmail(String email) {
        LOGGER.info("Find application user by email {}", email);
        at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser applicationUser = userRepository.findUserByEmail(email);
        if (applicationUser != null) {
            return applicationUser;
        }
        throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
    }

    @Override
    public String login(UserLoginDto userLoginDto) throws BadCredentialsException {
        LOGGER.trace("login({})", userLoginDto);
        UserDetails userDetails = loadUserByUsername(userLoginDto.getEmail());
        LOGGER.info("User details: {}", userDetails);
        LOGGER.info("Is non expired :{}, is non Locked: {}, is non Credentials exp: {}", userDetails.isAccountNonExpired(), userDetails.isAccountNonLocked(), userDetails.isCredentialsNonExpired());
        if (userDetails != null
            && userDetails.isAccountNonExpired()
            && userDetails.isAccountNonLocked()
            && userDetails.isCredentialsNonExpired()
            && passwordEncoder.matches(userLoginDto.getPassword(), userDetails.getPassword())
        ) {
            List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
            return jwtTokenizer.getAuthToken(userDetails.getUsername(), roles);
        }
        LOGGER.info("Throw here");
        throw new BadCredentialsException("Username or password is incorrect or account is locked");
    }

    @Override
    public String registration(UserRegistrationDto userRegistrationDto) {
        LOGGER.trace("registration({})", userRegistrationDto);

        boolean existsUserWithMail = userRepository.existsByEmailIgnoreCase(userRegistrationDto.email());
        if (!existsUserWithMail) {
            String rawPw = userRegistrationDto.password();
            ApplicationUser newUser = new ApplicationUser.Builder()
                .withFirstName(userRegistrationDto.firstName())
                .withLastName(userRegistrationDto.lastName())
                .withEmail(userRegistrationDto.email())
                .withPassword(passwordEncoder.encode(userRegistrationDto.password()))
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withBanned(false)
                .withStreet(userRegistrationDto.street())
                .withHouseNr(userRegistrationDto.houseNr())
                .withZipCode(userRegistrationDto.zipCode())
                .withCountry(userRegistrationDto.country())
                .withReadNews(new ArrayList<>())
                .withCart(null)
                .build();

            newUser = userRepository.save(newUser);
            //return login(applicationUserMapper.applicationUserToLoginDto(newUser));
            return login(UserLoginDto.UserLoginDtoBuilder.anUserLoginDto().withEmail(newUser.getEmail()).withPassword(rawPw).build());
        }
        throw new AuthenticationServiceException("Email is already used, choose another one");
    }
}
