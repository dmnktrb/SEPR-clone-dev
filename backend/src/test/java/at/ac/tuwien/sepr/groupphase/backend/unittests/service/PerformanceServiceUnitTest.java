package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class PerformanceServiceUnitTest {
    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private PerformanceService performanceService;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private FloorplanRepository floorplanRepository;

    private final static String VENUE_NAME = "Venue";

    private final static String EVENT_NAME = "Event";

    private final static String FLOORPLAN_NAME = "Floorplan";

    @BeforeEach
    public void setup() {
        floorplanRepository.deleteAll();
        performanceRepository.deleteAll();
        venueRepository.deleteAll();
        eventRepository.deleteAll();

        Venue venue = Venue.VenueBuilder.aVenue()
            .withName(VENUE_NAME)
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venueRepository.save(venue);

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName(FLOORPLAN_NAME)
            .build();

        floorplan = floorplanRepository.save(floorplan);

        Event event = Event.EventBuilder.anEvent()
            .withName(EVENT_NAME)
            .withDescription("An evening of smooth jazz.")
            .withCategory(Category.CONCERT)
            .withStartDate(LocalDate.now().plusDays(10))
            .withEndDate(LocalDate.now().plusDays(10))
            .withPerformances(List.of())
            .build();

        eventRepository.save(event);

        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.MIN)
            .withEndDate(LocalDateTime.MAX)
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withSaleFigures(1L)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withArtists(null)
            .withStandingPrice(800L)
            .build();

        performanceRepository.save(performance);
    }

    @Test
    @Transactional
    public void getAllPerformancesOfVenue_WithCorrectPerformanceAndVenue_GivesBackPerformance() {
        Venue v = venueRepository.getVenueByName(VENUE_NAME);

        List<SimplePerformanceDto> result = performanceService.getAllPerformancesOfVenue(v.getId());

        assertAll(
            () -> assertFalse(result.isEmpty()),
            () -> assertEquals(1, result.size())
        );
    }

    @Test
    @Transactional
    public void getAllPerformancesOfVenue_WithIncorrectVenue_GivesBackNothing() {

        List<SimplePerformanceDto> result = performanceService.getAllPerformancesOfVenue(-100L);

        assertAll(
            () -> assertTrue(result.isEmpty())
        );
    }

    @Test
    @Transactional
    public void getAllPerformancesOfVenue_WithVenueWithoutPerformances_GivesBackNothing() {
        Venue v1 = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example")
                .withZipCode("1111")
                .withStreet("Example Street")
                .withCountry("Example Country")
                .withCity("Example City")
                .build()
        );


        List<SimplePerformanceDto> result = performanceService.getAllPerformancesOfVenue(v1.getId());

        assertAll(
            () -> assertTrue(result.isEmpty())
        );
    }

    @Test
    @Transactional
    public void getAllPerformancesOfAnEvent_withInvalidEventId_throwsNotFoundException() {
        assertThrows(NotFoundException.class, () -> {
                performanceService.getAllPerformancesOfEvent(-100L);
            }
        );
    }

    @Test
    @Transactional
    public void getAllPerformancesOfAnEvent_withValidEventAndPerformances_givesBackPerformancesOfTheEvent() {
        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now().plusDays(10))
            .withEndDate(LocalDateTime.now().plusDays(20))
            .withEvent(eventRepository.getEventByName(EVENT_NAME))
            .withVenue(venueRepository.getVenueByName(VENUE_NAME))
            .withFloorplan(floorplanRepository.getFloorplanByName(FLOORPLAN_NAME))
            .withSaleFigures(1L)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withStandingPrice(800L)
            .build();

        List<SimplePerformanceDto> result = performanceService.getAllPerformancesOfEvent(eventRepository.getEventByName(EVENT_NAME).getId());

        List<Long> idListResult = result.stream()
            .map(SimplePerformanceDto::getId)
            .toList();

        List<Long> idListRepo = performanceRepository.findByEvent(eventRepository.getEventByName(EVENT_NAME)).stream()
            .map(Performance::getId)
            .toList();

        assertIterableEquals(idListResult, idListRepo);
    }


}