package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class PerformanceRepositoryPersistenceUnitTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired private PerformanceRepository performanceRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private VenueRepository venueRepository;
    @Autowired private FloorplanRepository floorplanRepository;
    @Autowired private SeatRepository seatRepository;
    @Autowired private TicketRepository ticketRepository;

    private Event event;
    private Venue venue;
    private Floorplan floorplan;
    private Performance performance1;
    private Performance performance2;

    @BeforeAll
    static void setUpTimezone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    public void setup() {
        event = Event.EventBuilder.anEvent()
            .withName("Event")
            .withDescription("An evening of smooth jazz.")
            .withCategory(Category.CONCERT)
            .withStartDate(LocalDate.now().plusDays(10))
            .withEndDate(LocalDate.now().plusDays(10))
            .withPerformances(List.of())
            .build();

        eventRepository.saveAndFlush(event);


        venue = Venue.VenueBuilder.aVenue()
            .withName("Venue")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venueRepository.saveAndFlush(venue);

        floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage")
            .build();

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
        floorplanRepository.saveAndFlush(floorplan);

        performance1 = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now().plusDays(5))
            .withEndDate(LocalDateTime.now().plusDays(6))
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withStandingPrice(100L)
            .build();

        performance2 = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now().plusDays(20))
            .withEndDate(LocalDateTime.now().plusDays(21))
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withStandardPrice(1500L)
            .withEconomicalPrice(1300L)
            .withVipPrice(2500L)
            .withStandingPrice(1000L)
            .build();

        performanceRepository.save(performance1);
        performanceRepository.save(performance2);
        performanceRepository.flush();
    }

    @Test
    @Transactional
    public void filterPerformances_filtersBy_Date_Price_Title_hall_returnsCorrectResult() {
        List<Performance> result = performanceRepository.findPerformancesByFilters(
            LocalDate.now().plusDays(1).atStartOfDay(),
            LocalDate.now().plusDays(10).atStartOfDay(),
            Long.MAX_VALUE,
            event.getName(),
            floorplan.getId()
        );

        assertAll(
            () -> assertFalse(result.isEmpty(), "Result should not be empty"),
            () -> assertTrue(result.contains(performance1), "Should contain performance1"),
            () -> assertFalse(result.contains(performance2), "Should NOT contain performance2") //fullfills everything else but not in date range
        );
    }

    @Test
    @Transactional
    public void filterPerformances_withoutFilters_returnsAll() {
        List<Performance> result = performanceRepository.findPerformancesByFilters(null, null, null, null, null);

        assertAll(
            () -> assertEquals(result.size(), 2),
            () -> assertTrue(result.contains(performance1), "Should contain performance1"),
            () -> assertTrue(result.contains(performance2), "Should contain performance2")
        );
    }

    @Test
    @Transactional
    public void minSeatPrice_addStandingSeatAndTicket_checkIfChanges() {


        // Check min price is economical
        Long minPriceBefore = performanceRepository.findMinAvailableSeatPrice(performance1.getId());
        assertEquals(900L, minPriceBefore, "Initial min price should be economical price (900)");

        // Add standing seat
        Seat standingSeat = Seat.SeatBuilder.aSeat()
            .withColNr(99)
            .withRowNr(99)
            .withSeatCategory(SeatCategory.STANDING)
            .withFloorplan(floorplan)
            .build();
        seatRepository.saveAndFlush(standingSeat);

        Long minPriceAfter = performanceRepository.findMinAvailableSeatPrice(performance1.getId());
        assertEquals(100L, minPriceAfter, "Min price should now be standing price (100)");

        // Add ticket for standing seat (mark as sold)
        Ticket ticket = Ticket.TicketBuilder.aTicket()
            .withSeat(standingSeat)
            .withPerformance(performance1)
            .withPrice(performance1.getStandingPrice())
            .withPaymentStatus(PaymentStatus.PAYED)
            .build();
        ticketRepository.saveAndFlush(ticket);

        Long minPriceFinal = performanceRepository.findMinAvailableSeatPrice(performance1.getId());
        assertEquals(900L, minPriceFinal, "Min price should revert back to economical price (900)");
    }
}
