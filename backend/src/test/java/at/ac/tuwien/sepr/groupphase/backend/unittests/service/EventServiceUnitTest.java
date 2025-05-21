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
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;

import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.junit.jupiter.api.Assertions;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.annotation.Rollback;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.*;
import static org.junit.jupiter.api.Assertions.*;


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
        performanceRepository.deleteAll();
        artistRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();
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
            () -> assertEquals(testEvent.getId(), result.getFirst().getId())
        );
    }

    @Test
    @Transactional
    public void filter_withInvalidParams_returnsEmptyList() {
        SearchForEventsDto search = new SearchForEventsDto(null, 1000000000, null, null);
        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertTrue(result.isEmpty()),
            () -> assertEquals(0, result.size())
        );
    }

    @Test
    @Transactional
    public void filter_withValidParams_returnsCorrectEvents() {
        // Setup additional test data
        Venue venue1 = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist1 = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan1 = createAndSaveFloorplan("Stage Test1");
        Event event1 = createAndSaveEvent(CONCERT, "Example Description",
            LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(2), "Shouldntmathc"); //will not match name of query
        createAndSavePerformance(event1, venue1, List.of(artist1), floorplan1);

        // Test
        SearchForEventsDto search = new SearchForEventsDto("Example Event", null, null, null);
        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertTrue(result.isEmpty()),
            () -> assertEquals(0, result.size())
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertEquals(testEvent.getId(), result.getFirst().getId()),
            () -> assertNotEquals(eventRepository.count(), result.size())
        );
    }

    @Test
    @Transactional
    public void filter_withValidParams_returnsCorrectEvents() {
        // Setup additional test data
        Venue venue1 = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist1 = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan1 = createAndSaveFloorplan("Stage Test1");
        Event event1 = createAndSaveEvent(CONCERT, "Example Description",
            LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(2), "Shouldntmathc"); //will not match name of query
        createAndSavePerformance(event1, venue1, List.of(artist1), floorplan1);

        // Test
        SearchForEventsDto search = new SearchForEventsDto("Example Event", null, null, null);
        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertEquals(testEvent.getId(), result.getFirst().getId()),
            () -> assertNotEquals(eventRepository.count(), result.size())
        );
    }

    @Test
    @Transactional
    public void createEvent_success() throws ValidationException {
        Venue venue = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan = createAndSaveFloorplan("Stage Test1");

        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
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
            List.of(performanceDto),
            null,
            null
        );

        eventService.create(eventDto);

        Event createdEvent = eventRepository.findByName("Create");
        List<Performance> eventPerformances = performanceRepository.findByEvent(createdEvent);
        Performance createdPerformance = eventPerformances.get(0);

        assertAll(
            () -> assertNotNull(createdEvent, "Event should be created"),
            () -> assertEquals("Create", createdEvent.getName(), "Event name should match"),
            () -> assertEquals(CONCERT, createdEvent.getCategory(), "Event type should match"),
            () -> assertEquals("Lorem", createdEvent.getDescription(), "Event description should match"),

            () -> assertEquals(1, eventPerformances.size(), "Event should have 1 performance"),
            () -> assertEquals(venue.getId(), createdPerformance.getVenue().getId(), "Performance venue should match"),
            () -> assertEquals(floorplan.getId(), createdPerformance.getFloorplan().getId(), "Performance stage should match"),
            () -> assertEquals(400L, createdPerformance.getEconomicalPrice(), "Regular ticket price should match"),
            () -> assertEquals(600L, createdPerformance.getVipPrice(), "Premium ticket price should match"),
            () -> assertEquals(300L, createdPerformance.getStandardPrice(), "VIP ticket price should match"),
            () -> assertEquals(100L, createdPerformance.getStandingPrice(), "Early bird ticket price should match"),

            () -> assertEquals(1, createdPerformance.getArtists().size(), "Performance should have 1 artist"),
            () -> assertEquals(artist.getId(), createdPerformance.getArtists().get(0).getId(), "Artist should match")
        );
    }
    public void createEvent_success() throws ValidationException {
        // Setup test data
        Venue venue = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan = createAndSaveFloorplan("Stage Test1");

        // Create DTOs
        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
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
            List.of(performanceDto),
            null,
            null
        );

        // Execute
        eventService.create(eventDto);

        // Verify
        Event createdEvent = eventRepository.findByName("Create");
        List<Performance> eventPerformances = performanceRepository.findByEvent(createdEvent);
        Performance createdPerformance = eventPerformances.get(0);
    @Test
    @Transactional
    public void createEvent_withDuplicateNames_throwsIllegalArgumentException() throws ValidationException {
        // Setup test data (duplicate name == EVENT_NAME already in setup)
        Venue venue = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan = createAndSaveFloorplan("Stage Test1");

        assertAll(
            () -> assertNotNull(createdEvent, "Event should be created"),
            () -> assertEquals("Create", createdEvent.getName(), "Event name should match"),
            () -> assertEquals(CONCERT, createdEvent.getCategory(), "Event type should match"),
            () -> assertEquals("Lorem", createdEvent.getDescription(), "Event description should match"),
        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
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

            () -> assertEquals(1, eventPerformances.size(), "Event should have 1 performance"),
            () -> assertEquals(venue.getId(), createdPerformance.getVenue().getId(), "Performance venue should match"),
            () -> assertEquals(floorplan.getId(), createdPerformance.getFloorplan().getId(), "Performance stage should match"),
            () -> assertEquals(400L, createdPerformance.getEconomicalPrice(), "Regular ticket price should match"),
            () -> assertEquals(600L, createdPerformance.getVipPrice(), "Premium ticket price should match"),
            () -> assertEquals(300L, createdPerformance.getStandardPrice(), "VIP ticket price should match"),
            () -> assertEquals(100L, createdPerformance.getStandingPrice(), "Early bird ticket price should match"),

            () -> assertEquals(1, createdPerformance.getArtists().size(), "Performance should have 1 artist"),
            () -> assertEquals(artist.getId(), createdPerformance.getArtists().get(0).getId(), "Artist should match")
        );
    }

    @Test
    @Transactional
    public void createEvent_withDuplicateNames_throwsInvalidArgumentException() throws ValidationException {
        // Setup test data
        Venue venue = createAndSaveVenue("Example1", "Austria", "Vienna", "Example Street 2", "1020");
        Artist artist = createAndSaveArtist("Example Name1", "Example Name1", "artistName1");
        Floorplan floorplan = createAndSaveFloorplan("Stage Test1");

        // Create DTOs
        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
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
            EVENT_NAME, //which is duplicate to the event in setup
            CONCERT,
            "Lorem",
            List.of(performanceDto),
            null,
            null
        );

        // Execute


        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            eventService.create(eventDto);
        });
    }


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
        CreateNewEventDto eventDto = new CreateNewEventDto(
            EVENT_NAME, // same as the one created in @BeforeEach
            CONCERT,
            "Lorem",
            List.of(performanceDto),
            null,
            null
        );

        // just assert the duplicate‐name call throws
        assertThrows(IllegalArgumentException.class, () -> eventService.create(eventDto));
    }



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
        return floorplanRepository.saveAndFlush(floorplan);
    }

    private Floorplan createAndSaveFloorplan(String name) {
        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName(name)
    private Artist createAndSaveArtist(String firstName, String lastName, String artistName) {
        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName(firstName)
            .withLastName(lastName)
            .withArtistName(artistName)
            .build();
        return floorplanRepository.saveAndFlush(floorplan);
    }
        return artistRepository.saveAndFlush(artist);
    }

    private Artist createAndSaveArtist(String firstName, String lastName, String artistName) {
        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName(firstName)
            .withLastName(lastName)
            .withArtistName(artistName)
    private Event createAndSaveEvent(Category category, String description,
                                     LocalDate startDate, LocalDate endDate, String name) {
        Event event = Event.EventBuilder.anEvent()
            .withCategory(category)
            .withDescription(description)
            .withStartDate(startDate)
            .withEndDate(endDate)
            .withName(name)
            .build();
        return artistRepository.saveAndFlush(artist);
    }
        return eventRepository.saveAndFlush(event);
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