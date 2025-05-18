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
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class PerformanceRepositoryPersistenceUnitTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceRepository performanceRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final FloorplanRepository floorplanRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;

    private Event event;
    private Venue venue;
    private Floorplan floorplan;

    @Autowired
    public PerformanceRepositoryPersistenceUnitTest(
        PerformanceRepository performanceRepository,
        EventRepository eventRepository,
        VenueRepository venueRepository,
        FloorplanRepository floorplanRepository,
        SeatRepository seatRepository,
        TicketRepository ticketRepository
    ) {
        this.performanceRepository = performanceRepository;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.floorplanRepository = floorplanRepository;
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
    }

    @BeforeAll
    static void setUpTimezone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    @Transactional
    void setupBaseData() {
        event = Event.EventBuilder.anEvent()
            .withName("Test Event")
            .withDescription("A test event.")
            .withCategory(Category.CONCERT)
            .withStartDate(LocalDate.now().plusDays(5))
            .withEndDate(LocalDate.now().plusDays(6))
            .build();
        eventRepository.save(event);

        venue = Venue.VenueBuilder.aVenue()
            .withName("Test Venue")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();
        venueRepository.save(venue);

        floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Main Stage")
            .build();
        floorplanRepository.save(floorplan);
    }

    @Test
    @Transactional
    public void filterPerformances_filtersByDateRangeEventVenue() {
        Performance performance1 = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now().plusDays(5))
            .withEndDate(LocalDateTime.now().plusDays(6))
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withStandingPrice(800L)
            .build();

        Performance performance2 = Performance.PerformanceBuilder.aPerformance()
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

        List<Performance> result = performanceRepository.findPerformancesByFilters(
            LocalDate.now().plusDays(1).atStartOfDay(),
            LocalDate.now().plusDays(10).atStartOfDay(),
            100000L,
            event.getId(),
            venue.getId()
        );

        assertAll(
            () -> assertFalse(result.isEmpty(), performanceRepository.findAll().toString()),
            () -> assertTrue(result.contains(performance1), "Should contain performance1"),
            () -> assertFalse(result.contains(performance2), "Should NOT contain performance2")
        );
    }

    @Test
    @Transactional
    public void minSeatPrice_addStandingSeatAndTicket_checkIfChanges() {
        // Add 4 economical seats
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
        seatRepository.flush();

        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now().plusDays(1))
            .withEndDate(LocalDateTime.now().plusDays(2))
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withStandingPrice(100L)
            .build();

        performanceRepository.save(performance);
        performanceRepository.flush();

        // Check that economical price is displayed since there are only eco seats.
        Long minPriceBefore = performanceRepository.findMinAvailableSeatPrice(performance.getId());
        assertEquals(900L, minPriceBefore, "Min price should be economical price (900) initially");

        // Add standing seat
        Seat standingSeat = Seat.SeatBuilder.aSeat()
            .withColNr(99)
            .withRowNr(99)
            .withSeatCategory(SeatCategory.STANDING)
            .withFloorplan(floorplan)
            .build();
        seatRepository.save(standingSeat);
        seatRepository.flush();

        // Min price should now be the standing seat price, since its lower and was added
        Long minPriceAfter = performanceRepository.findMinAvailableSeatPrice(performance.getId());
        assertEquals(100L, minPriceAfter, "Min price should be updated to standing price (100)");

        // Now add a ticket for the standing seat (simulate it being sold/occupied)
        Ticket ticket = Ticket.TicketBuilder.aTicket()
            .withSeat(standingSeat)
            .withPerformance(performance)
            .withPrice(performance.getEconomicalPrice())  // You could use economical price here or standing price as per your logic
            .withPaymentStatus(PaymentStatus.PAYED)        // Assuming PAID means the seat is taken
            .build();
        ticketRepository.save(ticket);
        ticketRepository.flush();

        // Now the standing seat is taken, so min price should fallback to economical
        Long minPriceFinal = performanceRepository.findMinAvailableSeatPrice(performance.getId());
        assertEquals(900L, minPriceFinal, "Min price should revert back to economical price (900) after standing seat is sold");
    }

}
