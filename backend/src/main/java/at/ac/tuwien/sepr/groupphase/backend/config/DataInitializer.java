package at.ac.tuwien.sepr.groupphase.backend.config;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    private final ApplicationUserRepository userRepository;
    private final ArtistRepository artistRepository;
    private final PasswordEncoder passwordEncoder;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final PerformanceRepository performanceRepository;

    public DataInitializer(ApplicationUserRepository userRepository,
                           ArtistRepository artistRepository,
                           PasswordEncoder passwordEncoder,
                           EventRepository eventRepository,
                           VenueRepository venueRepository,
                           PerformanceRepository performanceRepository) {
        this.userRepository = userRepository;
        this.artistRepository = artistRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.performanceRepository = performanceRepository;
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

        if (artistRepository.count() == 0) {
            Artist a1 = new Artist();
            a1.setFirstName("<REALLY SHOULD> HAVE EVENTS");
            a1.setLastName("Doe");
            a1.setBandName("The Examples");
            a1.setArtistName("JD");

            Artist a2 = new Artist();
            a2.setFirstName("Alice");
            a2.setLastName("Smith");
            a2.setBandName("Jazzers");
            a2.setArtistName("AliS");

            Artist a3 = new Artist();
            a3.setFirstName("Bob");
            a3.setLastName("Maxy");
            a3.setArtistName("Bobby");

            artistRepository.saveAll(List.of(a1, a2, a3));

            Event event1 = Event.EventBuilder.anEvent()
                .withName("This is a Test Night")
                .withDescription("An evening of smooth jazz.")
                .withCategory(Category.CONCERT)
                .withStartDate(LocalDate.now().plusDays(10))
                .withEndDate(LocalDate.now().plusDays(10))
                .withDuration(120)
                .withVenue("Elbphilharmonie")
                .withStageName("Großer Saal")
                .withArtists(List.of(a1))
                .withPerformances(List.of())
                .build();

            Event event2 = Event.EventBuilder.anEvent()
                .withName("Rock Concert")
                .withDescription("A night of classic rock.")
                .withCategory(Category.CONCERT)
                .withStartDate(LocalDate.now().plusDays(30))
                .withEndDate(LocalDate.now().plusDays(30))
                .withDuration(150)
                .withVenue("Wiener Stadthalle")
                .withStageName("Main Stage")
                .withArtists(List.of(a1))
                .withPerformances(List.of())
                .build();


            a1.setEvents(List.of(event1, event2));

            eventRepository.saveAll(List.of(event1, event2));
            artistRepository.save(a1);
        }
    }
}