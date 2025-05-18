package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;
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
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.*;
import static org.junit.jupiter.api.Assertions.*;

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

    private final static String EVENT_NAME = "Example Event";


    @BeforeEach
    public void setup() {
        performanceRepository.deleteAll();
        artistRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();


        Venue venue = Venue.VenueBuilder.aVenue()
            .withName("Example")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venue = venueRepository.save(venue);

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test")
            .build();

        floorplan = floorplanRepository.save(floorplan);


        Artist artist = artistRepository.save(Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name")
            .withLastName("Example Name")
            .withArtistName("artistName")
            .build()
        );

        Event event = Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME)
            .build();

        event = eventRepository.save(event);

        Performance performance = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusHours(2))
            .withEvent(event)
            .withVenue(venue)
            .withArtists(List.of(artist))
            .withSaleFigures(1L)
            .withFloorplan(floorplan)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build()
        );

    }

    @Test
    @Transactional
    public void Filter_WithoutParams_GivesBackALLEvents() {
        SearchForEventsDto search = new SearchForEventsDto(null, null, null, null);

        List<EventResponseDto> result = eventService.filterForEvents(search);

        Event e = eventRepository.getEventByName(EVENT_NAME);

        assertAll(
            () -> assertEquals(result.size(),eventRepository.count()),
            () -> assertEquals(result.getFirst().getId(),e.getId())
        );
    }

    @Test
    @Transactional
    public void Filter_WithNotValidParams_GivesBackEmptyList() {
        SearchForEventsDto search = new SearchForEventsDto(null, 1000000000, null, null);

        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertEquals(0, result.size()),
            () -> assertTrue(result.isEmpty())
        );
    }

    @Test
    @Transactional
    public void Filter_WithValidParams_GivesBackCorrectEvents() {
        Event e = eventRepository.getEventByName(EVENT_NAME);


        SearchForEventsDto search = new SearchForEventsDto(null, 120, null, null);

        Venue venue1 = Venue.VenueBuilder.aVenue()
            .withName("Example1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build();

        venue1 = venueRepository.save(venue1);

        Artist artist1 = artistRepository.save(Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name1")
            .withLastName("Example Name1")
            .withArtistName("artistName1")
            .build()
        );

        Floorplan floorplan1 = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test1")
            .build();

        floorplan1 = floorplanRepository.save(floorplan1);

        Event event1 = Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME + "5")
            .build();

        event1 = eventRepository.save(event1);

        Performance performance1 = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusMonths(1))
            .withEvent(event1)
            .withVenue(venue1)
            .withArtists(List.of(artist1))
            .withFloorplan(floorplan1)
            .withSaleFigures(1L)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build()
        );

        List<EventResponseDto> result = eventService.filterForEvents(search);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertEquals(result.getFirst().getId(),e.getId()),
            () -> assertNotEquals(result.size(), eventRepository.count())
        );
    }
}