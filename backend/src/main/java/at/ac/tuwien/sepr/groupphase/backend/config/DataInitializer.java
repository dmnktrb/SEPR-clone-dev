package at.ac.tuwien.sepr.groupphase.backend.config;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private final ApplicationUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(ApplicationUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        if (userRepository.findUserByEmail("admin@email.com") == null) {
            ApplicationUser admin = new ApplicationUser.Builder()
                .withFirstName("Admin")
                .withLastName("User")
                .withEmail("admin@email.com")
                .withPassword(passwordEncoder.encode("password"))
                .withAdmin(true)
                .withBanned(false)
                .build();

            userRepository.save(admin);
        }

        if (userRepository.findUserByEmail("user@email.com") == null) {
            ApplicationUser user = new ApplicationUser.Builder()
                .withFirstName("Regular")
                .withLastName("User")
                .withEmail("user@email.com")
                .withPassword(passwordEncoder.encode("password"))
                .withAdmin(false)
                .withBanned(false)
                .build();

            userRepository.save(user);
        }
    }
}