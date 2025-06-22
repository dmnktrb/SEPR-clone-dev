package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class EventServiceUnitTest {

    @Autowired
    private EventService eventService;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private PerformanceRepository performanceRepository;
    @Autowired
    private VenueRepository venueRepository;
    @Autowired
    private ArtistRepository artistRepository;
    @Autowired
    private FloorplanRepository floorplanRepository;
    @Autowired
    private NewsPageRepository newsPageRepository;
    @Autowired
    private JdbcTemplate jdbc;

    private static final String EVENT_NAME = "Example Event";
    private static final String ARTIST_NAME = "artistName";
    private static final String VENUE_NAME = "Example";
    private static final String FLOORPLAN_NAME = "Stage Test";

    private Event testEvent;
    private Venue testVenue;
    private Artist testArtist;
    private Performance testPerformance;
    private Floorplan testFloorplan;

    @BeforeEach
    public void setup() {
        clearRepositories();
        setupTestData();
    }

    private void clearRepositories() {
        // first drop any join‐table rows to avoid FK violations
        jdbc.execute("DELETE FROM USER_READ_NEWS");
        jdbc.execute("DELETE FROM NEWSPAGE_EVENT");

        performanceRepository.deleteAll();
        artistRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();
        newsPageRepository.deleteAll();
    }

    private void setupTestData() {
        testVenue = createAndSaveVenue(VENUE_NAME, "Austria", "Vienna", "Example Street 1", "1010");
        testFloorplan = createAndSaveFloorplan(FLOORPLAN_NAME);
        testArtist = createAndSaveArtist("Example Name", "Example Name", ARTIST_NAME);
        testEvent = createAndSaveEvent(CONCERT, "Example Description",
            LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(2), EVENT_NAME);
        testPerformance = createAndSavePerformance(testEvent, testVenue, List.of(testArtist), testFloorplan);
    }

    @Test
    @Transactional
    public void filter_withoutParams_returnsAllEvents() {
        SearchForEventsDto search = new SearchForEventsDto(null, null, null, null);
        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertEquals(eventRepository.count(), result.size()),
            () -> assertEquals(testEvent.getId(), result.get(0).getId())
        );
    }

    @Test
    @Transactional
    public void filter_withInvalidParams_returnsEmptyList() {
        SearchForEventsDto search = new SearchForEventsDto(null, 1_000_000_000, null, null);
        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertTrue(result.isEmpty()),
            () -> assertEquals(0, result.size())
        );
    }

    @Test
    @Transactional
    public void filter_withValidParams_returnsCorrectEvents() {
        Venue venue1 = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist1 = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan1 = createAndSaveFloorplan("Stage Test1");
        Event event1 = createAndSaveEvent(CONCERT, "Example Description",
            LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(2), "Shouldntmatch");
        createAndSavePerformance(event1, venue1, List.of(artist1), floorplan1);

        SearchForEventsDto search = new SearchForEventsDto("Example Event", null, null, null);
        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertEquals(testEvent.getId(), result.get(0).getId()),
            () -> assertNotEquals(eventRepository.count(), result.size())
        );
    }

    @Test
    @Transactional
    public void createEvent_success() throws ValidationException {
        Venue venue = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan = createAndSaveFloorplan("Stage Test1");

        CreateNewPerformanceDto perfDto = new CreateNewPerformanceDto(
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(2),
            venue.getId(),
            List.of(artist.getId()),
            floorplan.getName(),
            400L,
            300L,
            600L,
            100L
        );
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Create",
            CONCERT,
            "Lorem",
            List.of(perfDto),
            null,
            null
        );

        eventService.create(eventDto);

        Event createdEvent = eventRepository.findByName("Create");
        List<Performance> eventPerformances = performanceRepository.findByEvent(createdEvent);
        Performance createdPerformance = eventPerformances.get(0);

        assertAll(
            () -> assertNotNull(createdEvent, "Event should be created"),
            () -> assertEquals("Create", createdEvent.getName()),
            () -> assertEquals(CONCERT, createdEvent.getCategory()),
            () -> assertEquals("Lorem", createdEvent.getDescription()),
            () -> assertEquals(1, eventPerformances.size()),
            () -> assertEquals(venue.getId(), createdPerformance.getVenue().getId()),
            () -> assertEquals(floorplan.getId(), createdPerformance.getFloorplan().getId()),
            () -> assertEquals(400L, createdPerformance.getEconomicalPrice()),
            () -> assertEquals(600L, createdPerformance.getVipPrice()),
            () -> assertEquals(300L, createdPerformance.getStandardPrice()),
            () -> assertEquals(100L, createdPerformance.getStandingPrice()),
            () -> assertEquals(1, createdPerformance.getArtists().size()),
            () -> assertEquals(artist.getId(), createdPerformance.getArtists().get(0).getId())
        );
    }

    @Test
    @Transactional
    public void createEvent_withDuplicateNames_throwsInvalidArgumentException() {
        Venue venue = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan = createAndSaveFloorplan("Stage Test1");

        CreateNewPerformanceDto perfDto = new CreateNewPerformanceDto(
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(2),
            venue.getId(),
            List.of(artist.getId()),
            floorplan.getName(),
            400L,
            300L,
            600L,
            100L
        );
        CreateNewEventDto eventDto = new CreateNewEventDto(
            EVENT_NAME,
            CONCERT,
            "Lorem",
            List.of(perfDto),
            null,
            null
        );

        assertThrows(IllegalArgumentException.class, () -> eventService.create(eventDto));
    }

    // --- helpers ---

    private Venue createAndSaveVenue(String name, String country, String city, String street, String zipCode) {
        Venue venue = Venue.VenueBuilder.aVenue()
            .withName(name)
            .withCountry(country)
            .withCity(city)
            .withStreet(street)
            .withZipCode(zipCode)
            .build();
        return venueRepository.saveAndFlush(venue);
    }

    private Floorplan createAndSaveFloorplan(String name) {
        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName(name)
            .build();
        return floorplanRepository.saveAndFlush(floorplan);
    }

    private Artist createAndSaveArtist(String firstName, String lastName, String artistName) {
        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName(firstName)
            .withLastName(lastName)
            .withArtistName(artistName)
            .build();
        return artistRepository.saveAndFlush(artist);
    }

    private Event createAndSaveEvent(Category category, String description,
                                     LocalDate startDate, LocalDate endDate, String name) {
        Event event = Event.EventBuilder.anEvent()
            .withCategory(category)
            .withDescription(description)
            .withStartDate(startDate)
            .withEndDate(endDate)
            .withName(name)
            .build();
        return eventRepository.saveAndFlush(event);
    }

    private Performance createAndSavePerformance(Event event, Venue venue,
                                                 List<Artist> artists, Floorplan floorplan) {
        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusHours(2))
            .withEvent(event)
            .withVenue(venue)
            .withArtists(artists)
            .withSaleFigures(1L)
            .withFloorplan(floorplan)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build();
        return performanceRepository.saveAndFlush(performance);
    }

}
