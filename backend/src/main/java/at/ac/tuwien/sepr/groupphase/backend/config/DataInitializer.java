package at.ac.tuwien.sepr.groupphase.backend.config;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Profile("generateData")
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
        System.out.println(">>> Running DataInitializer");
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
        if (venueRepository.count() == 0) {
            Venue venue1 = Venue.VenueBuilder.aVenue()
                .withName("Stadthalle Wien")
                .withStreet("Vogelweidplatz 14")
                .withCity("Vienna")
                .withCountry("Austria")
                .withZipCode("1150")
                .build();

            Venue venue2 = Venue.VenueBuilder.aVenue()
                .withName("Messezentrum Salzburg")
                .withStreet("Am Messezentrum 1")
                .withCity("Salzburg")
                .withCountry("Austria")
                .withZipCode("5020")
                .build();

            Venue venue3 = Venue.VenueBuilder.aVenue()
                .withName("Olympiastadion Berlin")
                .withStreet("Olympischer Platz 3")
                .withCity("Berlin")
                .withCountry("Germany")
                .withZipCode("14053")
                .build();

            Venue venue4 = Venue.VenueBuilder.aVenue()
                .withName("Accor Arena")
                .withStreet("8 Boulevard de Bercy")
                .withCity("Paris")
                .withCountry("France")
                .withZipCode("75012")
                .build();

            Venue venue5 = Venue.VenueBuilder.aVenue()
                .withName("Madison Square Garden")
                .withStreet("4 Pennsylvania Plaza")
                .withCity("New York")
                .withCountry("USA")
                .withZipCode("10001")
                .build();

            venueRepository.saveAll(List.of(venue1, venue2, venue3, venue4, venue5));
        }
        if (performanceRepository.count() == 0) {
            List<Event> events = eventRepository.findAll();
            List<Venue> venues = venueRepository.findAll();

            Performance p1 = Performance.PerformanceBuilder.aPerformance()
                .withDate(java.sql.Date.valueOf(LocalDate.now().plusDays(11)))
                .withEvent(events.get(0))
                .withVenue(venues.get(0))
                .build();

            Performance p2 = Performance.PerformanceBuilder.aPerformance()
                .withDate(java.sql.Date.valueOf(LocalDate.now().plusDays(12)))
                .withEvent(events.get(1))
                .withVenue(venues.get(0))
                .build();

            Performance p3 = Performance.PerformanceBuilder.aPerformance()
                .withDate(java.sql.Date.valueOf(LocalDate.now().plusDays(13)))
                .withEvent(events.get(0))
                .withVenue(venues.get(1))
                .build();

            Performance p4 = Performance.PerformanceBuilder.aPerformance()
                .withDate(java.sql.Date.valueOf(LocalDate.now().plusDays(14)))
                .withEvent(events.get(1))
                .withVenue(venues.get(2))
                .build();

            Performance p5 = Performance.PerformanceBuilder.aPerformance()
                .withDate(java.sql.Date.valueOf(LocalDate.now().plusDays(15)))
                .withEvent(events.get(0))
                .withVenue(venues.get(3))
                .build();

            performanceRepository.saveAll(List.of(p1, p2, p3, p4, p5));
        }
    }
}