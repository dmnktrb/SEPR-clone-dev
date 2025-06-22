package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static at.ac.tuwien.sepr.groupphase.backend.type.Category.THEATER;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ActiveProfiles("test")
public class EventRepositoryPersistenceUnitTest {
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private VenueRepository venueRepository;
    @Autowired
    private ArtistRepository artistRepository;
    @Autowired
    private PerformanceRepository performanceRepository;
    @Autowired
    private FloorplanRepository floorplanRepository;

    private static final String EVENT_NAME = "Example Events";
    private Event event1;
    private Event event2;
    private Venue venue1;
    private Venue venue2;
    private Performance performance1;
    private Performance performance2;

    @BeforeEach
    @Transactional
    public void setupTestData() {
        // Create venues
        venue1 = createVenue("Example", "Austria", "Vienna", "Example Street 1", "1010");
        venue2 = createVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");

        // Create floorplans
        Floorplan floorplan1 = createFloorplan("Stage Test");
        Floorplan floorplan2 = createFloorplan("Stage Test1");

        // Create events
        event1 = createEvent(CONCERT, EVENT_NAME + "8", LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(2)); // concert
        event2 = createEvent(THEATER, EVENT_NAME + "3", LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(2)); // theater

        // Create performances
        performance1 = createPerformance(
            event1, venue1, floorplan1,
            LocalDateTime.now(), LocalDateTime.now().plusHours(2)
        );

        performance2 = createPerformance(
            event2, venue2, floorplan2,
            LocalDateTime.now(), LocalDateTime.now().plusMonths(1)
        );
    }

    @Test
    @Transactional
    public void givenEvents_whenFilteringForEvents_thenReturnListOfFittingEvents() {
        List<Event> result = eventRepository.findByAttributes(null, null, null, null, CONCERT);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertEquals(result.getFirst().getId(), event1.getId()),
            () -> assertNotEquals(result.size(), eventRepository.count())
        );
    }

    @Test
    @Transactional
    public void givenEvent_whenFilteringWithNoParams_returnsAllEvents() {
        List<Event> result = eventRepository.findByAttributes(null, null, null, null, null);

        List<Long> idList = result.stream()
            .map(Event::getId)
            .toList();

        assertAll(
            () -> assertEquals(2, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertTrue(idList.contains(event1.getId())),
            () -> assertTrue(idList.contains(event2.getId())),
            () -> assertEquals(result.size(), eventRepository.count())
        );
    }

    @Test
    @Transactional
    public void givenValidEvent_whenSave_thenEventIsPersisted() {
        // Create test event with valid data
        String uniqueName = "Test Event " + System.currentTimeMillis();
        Event event = Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Test Event Description")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusDays(7))
            .withName(uniqueName)
            .build();

        // Save event
        Event savedEvent = eventRepository.saveAndFlush(event);

        // Retrieve event to verify it was saved
        Event retrievedEvent = eventRepository.findById(savedEvent.getId()).orElse(null);

        assertAll(
            () -> assertNotNull(retrievedEvent),
            () -> assertNotNull(retrievedEvent.getId()),
            () -> assertEquals(uniqueName, retrievedEvent.getName()),
            () -> assertEquals(CONCERT, retrievedEvent.getCategory()),
            () -> assertEquals("Test Event Description", retrievedEvent.getDescription()),
            () -> assertEquals(LocalDate.now(), retrievedEvent.getStartDate()),
            () -> assertEquals(LocalDate.now().plusDays(7), retrievedEvent.getEndDate())
        );
    }

    @Test
    @Transactional
    public void givenInvalidEvent_whenSave_thenExceptionIsThrown() {
        // Create event with invalid data (missing required fields)
        Event invalidEvent = new Event(); // No builder to ensure required fields are missing

        // Attempt to save invalid event and expect a constraint violation
        assertThrows(
            org.springframework.dao.DataIntegrityViolationException.class,
            () -> eventRepository.saveAndFlush(invalidEvent)
        );
    }

    // Helper methods for creating test entities
    private Venue createVenue(String name, String country, String city, String street, String zipCode) {
        Venue venue = Venue.VenueBuilder.aVenue()
            .withName(name)
            .withCountry(country)
            .withCity(city)
            .withStreet(street)
            .withZipCode(zipCode)
            .build();
        return venueRepository.saveAndFlush(venue);
    }

    private Artist createArtist(String firstName, String lastName, String artistName) {
        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName(firstName)
            .withLastName(lastName)
            .withArtistName(artistName)
            .build();
        return artistRepository.saveAndFlush(artist);
    }

    private Event createEvent(Category category, String name, LocalDate startDate, LocalDate endDate) {
        Event event = Event.EventBuilder.anEvent()
            .withCategory(category)
            .withDescription("Example Description")
            .withStartDate(startDate)
            .withEndDate(endDate)
            .withName(name)
            .build();
        return eventRepository.saveAndFlush(event);
    }

    private Floorplan createFloorplan(String name) {
        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName(name)
            .build();
        return floorplanRepository.saveAndFlush(floorplan);
    }

    private Performance createPerformance(Event event, Venue venue, Floorplan floorplan,
                                          LocalDateTime startDate, LocalDateTime endDate) {
        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(startDate)
            .withEndDate(endDate)
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withSaleFigures(1L)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build();
        return performanceRepository.saveAndFlush(performance);
    }
}