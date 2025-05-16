package at.ac.tuwien.sepr.groupphase.backend.config;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    private final ApplicationUserRepository userRepository;
    private final ArtistRepository artistRepository;
    private final PasswordEncoder passwordEncoder;
    private final EventRepository eventRepository;

    public DataInitializer(ApplicationUserRepository userRepository, ArtistRepository artistRepository, PasswordEncoder passwordEncoder, EventRepository eventRepository) {
        this.userRepository = userRepository;
        this.artistRepository = artistRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventRepository = eventRepository;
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