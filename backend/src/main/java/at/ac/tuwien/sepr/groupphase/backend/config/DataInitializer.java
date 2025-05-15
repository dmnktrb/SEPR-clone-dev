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

        if (eventRepository.count() == 0) {
            Event event1 = Event.EventBuilder.anEvent()
                .withName("Vienna Philharmonic Concert")
                .withCategory(Category.CONCERT)
                .withDescription("An evening of classical music at the Musikverein.")
                .withStartDate(LocalDate.now().plusDays(50))
                .withEndDate(LocalDate.now().plusDays(70))
                .withVenue("Musikverein Wien")
                .withStageName("Goldener Saal")
                .build();

            Event event2 = Event.EventBuilder.anEvent()
                .withName("Techno Night")
                .withCategory(Category.OPERA)
                .withDescription("A night of electronic beats and dance.")
                .withStartDate(LocalDate.now().plusDays(50))
                .withEndDate(LocalDate.now().plusDays(70))
                .withVenue("Grelle Forelle")
                .withStageName("Main Floor")
                .build();

            Event event3 = Event.EventBuilder.anEvent()
                .withName("Test Night")
                .withCategory(Category.CONCERT)
                .withDescription("This is only a test.")
                .withStartDate(LocalDate.now().plusDays(60))
                .withEndDate(LocalDate.now().plusDays(70))
                .withVenue("Musikverein Wien")
                .withStageName("Goldener Saal")
                .build();

            Event event4 = Event.EventBuilder.anEvent()
                .withName("Smooth Jazz")
                .withCategory(Category.OPERA)
                .withDescription("Smooth Operator - We have received a penalty for that.")
                .withStartDate(LocalDate.now().plusDays(50))
                .withEndDate(LocalDate.now().plusDays(70))
                .withVenue("Grelle Forelle")
                .withStageName("Main Floor")
                .build();



            eventRepository.save(event1);
            eventRepository.save(event2);
            eventRepository.save(event3);
            eventRepository.save(event4);
        }

        if (artistRepository.count() == 0) {
            Artist artist1 = Artist.ArtistBuilder.anArtist()
                .withFirstName("Ludwig")
                .withLastName("Beethoven")
                .withArtistName("Ludwig van Beethoven")
                .withEvents(
                    eventRepository.findAll()
                )
                .build();

            Artist artist2 = Artist.ArtistBuilder.anArtist()
                .withArtistName("DJ Synthwave")
                .withEvents(List.of(
                    eventRepository.findByName("Techno Night")
                ))
                .build();

            Artist artist3 = Artist.ArtistBuilder.anArtist()
                .withFirstName("Nina")
                .withLastName("Testa")
                .withArtistName("Nina Testa")
                .withEvents(List.of(
                    eventRepository.findByName("Test Night"),
                    eventRepository.findByName("Smooth Jazz")
                ))
                .build();

            Artist artist4 = Artist.ArtistBuilder.anArtist()
                .withArtistName("The Smooth Operators")
                .withEvents(List.of(
                    eventRepository.findByName("Smooth Jazz")
                ))
                .build();

            artistRepository.saveAll(List.of(artist1, artist2, artist3, artist4));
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