package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.type.*;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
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

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ActiveProfiles("test")

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ActiveProfiles("test")
public class TicketRepositoryPersistenceUnitTest {

    @Autowired private ApplicationUserRepository userRepository;
    @Autowired private VenueRepository venueRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private FloorplanRepository floorplanRepository;
    @Autowired private PerformanceRepository performanceRepository;
    @Autowired private SeatRepository seatRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private TicketRepository ticketRepository;

    private ApplicationUser user;
    private Venue venue;
    private Event event;
    private Floorplan floorplan;
    private Performance performance;
    private Seat seat;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
        orderRepository.deleteAll();
        seatRepository.deleteAll();
        performanceRepository.deleteAll();
        floorplanRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        userRepository.deleteAll();

        user = new ApplicationUser.Builder()
            .withFirstName("Test")
            .withLastName("User")
            .withEmail("u@example.com")
            .withPassword("pw")
            .build();
        user = userRepository.save(user);

        venue = new Venue();
        venue.setName("Stub Venue");
        venue.setCity("City");
        venue.setCountry("Country");
        venue.setStreet("Street");
        venue.setZipCode("12345");
        venue = venueRepository.save(venue);

        event = new Event();
        event.setName("Stub Event");
        event.setDescription("desc");
        event.setCategory(Category.CONCERT);
        event.setStartDate(LocalDate.now().now().minusDays(1));
        event.setEndDate(LocalDate.now().plusDays(1));
        event = eventRepository.save(event);

        floorplan = new Floorplan();
        floorplan.setName("Stub Plan");
        floorplan = floorplanRepository.save(floorplan);

        performance = new Performance();
        performance.setEvent(event);
        performance.setVenue(venue);
        performance.setFloorplan(floorplan);
        performance.setStartDate(LocalDateTime.now().plusDays(1));
        performance.setEndDate(LocalDateTime.now().plusDays(1).plusHours(2));
        performance.setStandardPrice(10L);
        performance.setStandingPrice(10L);
        performance.setEconomicalPrice(10L);
        performance.setVipPrice(10L);
        performance = performanceRepository.save(performance);

        seat = new Seat();
        seat.setFloorplan(floorplan);
        seat.setRowNr(1);
        seat.setColNr(1);
        seat.setSeatCategory(SeatCategory.STANDARD);
        seat = seatRepository.save(seat);
    }

    @Test
    void givenTicketsWithSameOrder_whenCountTicketsByOrderId_thenReturnCorrectCount() {
        Order order = new Order();
        order.setUser(user);
        order.setPrice(100L);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderType(OrderType.TICKET);
        order = orderRepository.save(order);

        Ticket t1 = new Ticket();
        t1.setOrder(order);
        t1.setUser(user);
        t1.setPerformance(performance);
        t1.setSeat(seat);
        t1.setPrice(50L);
        t1.setPaymentStatus(PaymentStatus.PAYED);
        t1.setUuid(UUID.randomUUID());
        ticketRepository.save(t1);

        Ticket t2 = new Ticket();
        t2.setOrder(order);
        t2.setUser(user);
        t2.setPerformance(performance);
        t2.setSeat(seat);
        t2.setPrice(75L);
        t2.setPaymentStatus(PaymentStatus.RESERVED);
        t2.setUuid(UUID.randomUUID());
        ticketRepository.save(t2);

        long count = ticketRepository.countTicketsByOrderId(order.getId());

        assertAll(
            () -> assertEquals(2L, count)
        );
    }

    @Test
    void givenTicketsWithDifferentStatuses_whenGetPaymentStatusesByOrderId_thenReturnAllStatusesInInsertionOrder() {
        Order order = new Order();
        order.setUser(user);
        order.setPrice(200L);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderType(OrderType.TICKET);
        order = orderRepository.save(order);

        Ticket t1 = new Ticket();
        t1.setOrder(order);
        t1.setUser(user);
        t1.setPerformance(performance);
        t1.setSeat(seat);
        t1.setPrice(100L);
        t1.setPaymentStatus(PaymentStatus.PAYED);
        t1.setUuid(UUID.randomUUID());
        ticketRepository.save(t1);

        Ticket t2 = new Ticket();
        t2.setOrder(order);
        t2.setUser(user);
        t2.setPerformance(performance);
        t2.setSeat(seat);
        t2.setPrice(50L);
        t2.setPaymentStatus(PaymentStatus.CANCELLED);
        t2.setUuid(UUID.randomUUID());
        ticketRepository.save(t2);

        List<PaymentStatus> statuses = ticketRepository.getPaymentStatusesByOrderId(order.getId());

        assertAll(
            () -> assertNotNull(statuses),
            () -> assertEquals(2, statuses.size()),
            () -> assertEquals(PaymentStatus.PAYED, statuses.get(0)),
            () -> assertEquals(PaymentStatus.CANCELLED, statuses.get(1))
        );
    }

    @Autowired
    TicketRepository ticketRepository;

    @Autowired
    ApplicationUserRepository applicationUserRepository;

    @Autowired
    PerformanceRepository performanceRepository;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    SeatRepository seatRepository;

    @Autowired
    FloorplanRepository floorplanRepository;

    @Autowired
    VenueRepository venueRepository;

    private final static String TEST_EMAIL = "test@test.com";

    private final static String TEST_EVENT_NAME = "test event";


    @BeforeEach
    @Transactional
    public void setup() {
        ticketRepository.deleteAll();
        applicationUserRepository.deleteAll();
        performanceRepository.deleteAll();
        eventRepository.deleteAll();
        seatRepository.deleteAll();
        floorplanRepository.deleteAll();

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Test")
                .withLastName("Test")
                .withEmail(TEST_EMAIL)
                .withPassword("123456789")
                .withBanned(false)
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withReadNews(List.of())
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street")
                .withHouseNr("1/a")
                .withZipCode(1010)
                .withFailedLoginAttempts(0)
                .build()
        );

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

        floorplan = floorplanRepository.saveAndFlush(floorplan);

        Seat seat1 = Seat.SeatBuilder.aSeat()
            .withColNr(0)
            .withRowNr(0)
            .withSeatCategory(SeatCategory.ECONOMICAL)
            .withFloorplan(floorplan)
            .build();

        Seat seat2 = Seat.SeatBuilder.aSeat()
            .withColNr(0)
            .withRowNr(1)
            .withSeatCategory(SeatCategory.ECONOMICAL)
            .withFloorplan(floorplan)
            .build();

        Seat seat3 = Seat.SeatBuilder.aSeat()
            .withColNr(1)
            .withRowNr(0)
            .withSeatCategory(SeatCategory.ECONOMICAL)
            .withFloorplan(floorplan)
            .build();

        seat1 = seatRepository.save(seat1);
        seat2 = seatRepository.save(seat2);
        seat3 = seatRepository.save(seat3);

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

        performance = performanceRepository.save(performance);

        Ticket ticket1 = Ticket.TicketBuilder.aTicket()
            .withSeatCategory(SeatCategory.STANDARD)
            .withSeat(seat1)
            .withPrice(performance.getStandardPrice())
            .withUser(applicationUser)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withPerformance(performance)
            .build();

        Ticket ticket2 = Ticket.TicketBuilder.aTicket()
            .withSeatCategory(SeatCategory.STANDARD)
            .withSeat(seat2)
            .withPrice(performance.getStandardPrice())
            .withUser(applicationUser)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withPerformance(performance)
            .build();

        ticket1 = ticketRepository.save(ticket1);
        ticket2 = ticketRepository.save(ticket2);
    }

    @Test
    @Transactional
    void findBySeatPositionAndPerformance_withExistingTicket_returnsTicket() {
        Performance p = ticketRepository.findAll().getFirst().getPerformance();

        List<Ticket> tickets = ticketRepository.findBySeatPositionAndPerformance(0, 0, p.getId());

        assertEquals(1, tickets.size());
        assertTrue(tickets.stream().allMatch(t -> t.getSeat().getRowNr() == 0 && t.getSeat().getColNr() == 0));
    }

    @Test
    @Transactional
    void findBySeatPositionAndPerformance_withInvalidPosition_returnsEmpty() {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        List<Ticket> tickets = ticketRepository.findBySeatPositionAndPerformance(99, 99, p.getId());

        assertTrue(tickets.isEmpty());
    }

    @Test
    @Transactional
    void countTicketsByUserAndPerformanceAndStatus_withReservedStatus_returnsTwo() {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        ApplicationUser applicationUser = applicationUserRepository.findUserByEmail(TEST_EMAIL);

        long count = ticketRepository.countTicketsByUserAndPerformanceAndStatus(
            p.getId(), applicationUser.getId(), PaymentStatus.RESERVED);

        assertEquals(2, count);
    }

    @Test
    void countTicketsByUserAndPerformanceAndStatus_withNoMatch_returnsZero() {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        ApplicationUser applicationUser = applicationUserRepository.findUserByEmail(TEST_EMAIL);

        long count = ticketRepository.countTicketsByUserAndPerformanceAndStatus(
            p.getId(), applicationUser.getId(), PaymentStatus.CANCELLED);

        assertEquals(0, count);
    }

}
