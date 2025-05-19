package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static at.ac.tuwien.sepr.groupphase.backend.type.Category.THEATER;
import static org.junit.jupiter.api.Assertions.*;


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

    private final static String EVENT_NAME = "Example Events";


    @Test
    @Transactional
    public void givenNothing_whenFilteringForEvents_thenReturnEmptyList() {
        List<Event> result = eventRepository.findByAttributes(null, null, null, null, null);

        assertTrue(result.isEmpty());
    }

    @Test
    @Transactional
    public void givenEvents_whenFilteringForEvents_thenReturnListOfFittingEvents() {
        Venue venue = Venue.VenueBuilder.aVenue()
            .withName("Example")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venue = venueRepository.save(venue);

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
            .withName(EVENT_NAME + "8")
            .build();

        Event e = eventRepository.save(event);

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test")
            .build();

        floorplan = floorplanRepository.save(floorplan);

        Performance performance = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusHours(2))
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withSaleFigures(1L)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build()
        );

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

        floorplan1 = floorplanRepository.save(floorplan);

        Event event1 = Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME + "3")
            .build();

        event1 = eventRepository.save(event1);

        Performance performance1 = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusMonths(1))
            .withEvent(event1)
            .withVenue(venue1)
            .withFloorplan(floorplan1)
            .withSaleFigures(1L)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build()
        );

        List<Event> result = eventRepository.findByAttributes(null, null, null, null, CONCERT);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertEquals(result.getFirst().getId(), e.getId()),
            () -> assertNotEquals(result.size(), eventRepository.count())
        );
    }

    @Test
    @Transactional
    public void givenEvent_whenFilteringWithNoParams_returnsAllEvents() {
        Venue venue = Venue.VenueBuilder.aVenue()
            .withName("Example")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venue = venueRepository.save(venue);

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
            .withName(EVENT_NAME + "4")
            .build();

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test")
            .build();

        floorplan = floorplanRepository.save(floorplan);

        Event e = eventRepository.save(event);

        Performance performance = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusHours(2))
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withSaleFigures(1L)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build()
        );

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

        Event event1 = Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME + "2")
            .build();

        Floorplan floorplan1 = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test1")
            .build();

        floorplan1 = floorplanRepository.save(floorplan1);

        Event e1 = eventRepository.save(event1);

        Performance performance1 = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusMonths(1))
            .withEvent(event1)
            .withVenue(venue1)
            .withFloorplan(floorplan1)
            .withSaleFigures(1L)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build()
        );

        List<Event> result = eventRepository.findByAttributes(null, null, null, null, null);

        List<Long> idList = result.stream()
            .map(Event::getId)
            .toList();

        assertAll(
            () -> assertEquals(2, result.size()),
            () -> assertFalse(result.isEmpty()),
            () -> assertTrue(idList.contains(e.getId())),
            () -> assertTrue(idList.contains(e1.getId())),
            () -> assertEquals(result.size(), eventRepository.count())
        );
    }
}
