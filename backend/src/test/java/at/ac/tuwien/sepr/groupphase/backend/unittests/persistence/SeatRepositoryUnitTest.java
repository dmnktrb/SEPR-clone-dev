package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@ActiveProfiles("test")
public class SeatRepositoryUnitTest {

    @Autowired
    PerformanceRepository performanceRepository;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    SeatRepository seatRepository;

    @Autowired
    VenueRepository venueRepository;

    @Autowired
    FloorplanRepository floorplanRepository;

    private final static String TEST_EVENT_NAME = "test event";

    @BeforeEach
    @Transactional
    public void setup() {
        venueRepository.deleteAll();
        performanceRepository.deleteAll();
        eventRepository.deleteAll();
        seatRepository.deleteAll();
        floorplanRepository.deleteAll();

        Venue venue = Venue.VenueBuilder.aVenue()
            .withName("Test name")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venueRepository.save(venue);

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("test floorplan")
            .build();

        floorplan = floorplanRepository.save(floorplan);

        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                Seat seat = Seat.SeatBuilder.aSeat()
                    .withColNr(i)
                    .withRowNr(j)
                    .withSeatCategory(SeatCategory.ECONOMICAL)
                    .withFloorplan(floorplan)
                    .build();

                seatRepository.save(seat);
            }
        }

        Event event = Event.EventBuilder.anEvent()
            .withName(TEST_EVENT_NAME)
            .withDescription("An evening of smooth jazz.")
            .withCategory(Category.CONCERT)
            .withStartDate(LocalDate.now().plusDays(10))
            .withEndDate(LocalDate.now().plusDays(10))
            .withPerformances(List.of())
            .build();

        event = eventRepository.save(event);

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
    void givenValidPerformanceAndCoordinates_whenFindByPerformanceIdAndCoordinates_thenReturnCorrectSeat() {

        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        int rowNr = 1;

        int colNr = 1;

        Seat foundSeat = seatRepository.findByPerformanceIdAndCoordinates(p.getId(), rowNr, colNr);

        assertAll(
            () -> assertNotNull(foundSeat),
            () -> assertEquals(rowNr, foundSeat.getRowNr()),
            () -> assertEquals(colNr, foundSeat.getColNr())
        );
    }

    @Test
    @Transactional
    void givenInvalidCoordinates_whenFindByPerformanceIdAndCoordinates_thenReturnNull() {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        Seat foundSeat = seatRepository.findByPerformanceIdAndCoordinates(p.getId(), 99, 99);

        assertAll(
            () -> assertNull(foundSeat)
        );
    }

    @Test
    @Transactional
    void givenInvalidPerformanceId_whenFindByPerformanceIdAndCoordinates_thenReturnNull() {
        Seat foundSeat = seatRepository.findByPerformanceIdAndCoordinates(-1L, 1, 1);

        assertAll(
            () -> assertNull(foundSeat)
        );
    }
}

