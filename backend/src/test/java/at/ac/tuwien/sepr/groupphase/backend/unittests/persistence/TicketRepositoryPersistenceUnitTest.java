package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
    @Autowired private ApplicationUserRepository applicationUserRepository;

    private static final String TEST_EMAIL = "test@test.com";
    private ApplicationUser user;
    private Venue venue;
    private Event event;
    private Floorplan floorplan;
    private Performance performance;
    private Seat seat;

    @BeforeEach
    void setUp() {
        // delete in child-first order
        ticketRepository.deleteAll();
        orderRepository.deleteAll();
        seatRepository.deleteAll();
        performanceRepository.deleteAll();
        floorplanRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        userRepository.deleteAll();
        applicationUserRepository.deleteAll();

        // create one user
        user = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Test")
            .withLastName("User")
            .withEmail(TEST_EMAIL)
            .withPassword("pw")
            .build();
        user = userRepository.save(user);

        // venue
        venue = new Venue();
        venue.setName("Stub Venue");
        venue.setCity("City");
        venue.setCountry("Country");
        venue.setStreet("Street");
        venue.setZipCode("12345");
        venue = venueRepository.save(venue);

        // event
        event = new Event();
        event.setName("Stub Event");
        event.setDescription("desc");
        event.setCategory(Category.CONCERT);
        event.setStartDate(LocalDate.now().minusDays(1));
        event.setEndDate(LocalDate.now().plusDays(1));
        event = eventRepository.save(event);

        // floorplan
        floorplan = new Floorplan();
        floorplan.setName("Stub Plan");
        floorplan = floorplanRepository.save(floorplan);

        // performance
        performance = new Performance();
        performance.setEvent(event);
        performance.setVenue(venue);
        performance.setFloorplan(floorplan);
        performance.setStartDate(LocalDateTime.now().plusDays(1));
        performance.setEndDate(LocalDateTime.now().plusDays(1).plusHours(2));
        performance.setEconomicalPrice(10L);
        performance.setStandardPrice(10L);
        performance.setStandingPrice(10L);
        performance.setVipPrice(10L);
        performance = performanceRepository.save(performance);

        // seat
        seat = new Seat();
        seat.setFloorplan(floorplan);
        seat.setRowNr(1);
        seat.setColNr(1);
        seat.setSeatCategory(SeatCategory.STANDARD);
        seat = seatRepository.save(seat);

        Order order = new Order();
        order.setUser(user);
        order.setPrice(10L);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderType(OrderType.TICKET);
        order.setFirstName(user.getFirstName());
        order.setLastName(user.getLastName());
        order.setCountry(user.getCountry());
        order.setStreet(user.getStreet());
        order.setCity(user.getCity());
        order.setHouseNr(user.getHouseNr());
        order.setZipCode(user.getZipCode());
        order = orderRepository.save(order);

        Ticket t = new Ticket();
        t.setOrder(order);
        t.setUser(user);
        t.setPerformance(performance);
        t.setSeat(seat);
        t.setPrice(10L);
        t.setPaymentStatus(PaymentStatus.PAYED);
        t.setUuid(UUID.randomUUID());
        ticketRepository.save(t);
    }

    @Test
    void givenTicketsWithSameOrder_whenCountTicketsByOrderId_thenReturnCorrectCount() {
        Order order = new Order();
        order.setUser(user);
        order.setPrice(100L);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderType(OrderType.TICKET);
        order.setFirstName(user.getFirstName());
        order.setLastName(user.getLastName());
        order.setCountry(user.getCountry());
        order.setStreet(user.getStreet());
        order.setCity(user.getCity());
        order.setHouseNr(user.getHouseNr());
        order.setZipCode(user.getZipCode());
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
        assertEquals(2L, count);
    }

    @Test
    void givenTicketsWithDifferentStatuses_whenGetPaymentStatusesByOrderId_thenReturnAllStatusesInInsertionOrder() {
        Order order = new Order();
        order.setUser(user);
        order.setPrice(200L);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderType(OrderType.TICKET);
        order.setFirstName(user.getFirstName());
        order.setLastName(user.getLastName());
        order.setCountry(user.getCountry());
        order.setStreet(user.getStreet());
        order.setCity(user.getCity());
        order.setHouseNr(user.getHouseNr());
        order.setZipCode(user.getZipCode());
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
        assertNotNull(statuses);
        assertEquals(2, statuses.size());
        assertEquals(PaymentStatus.PAYED, statuses.get(0));
        assertEquals(PaymentStatus.CANCELLED, statuses.get(1));
    }

    @Test
    @Transactional
    void findBySeatPositionAndPerformance_withExistingTicket_returnsTicket() {
        // we know there's at least one ticket in the repo from setup
        Ticket any = ticketRepository.findAll().get(0);
        Performance p = any.getPerformance();

        List<Ticket> tickets = ticketRepository.findBySeatPositionAndPerformance(
            seat.getRowNr(), seat.getColNr(), p.getId());

        assertEquals(1, tickets.size());
        assertTrue(tickets.stream()
            .allMatch(t -> t.getSeat().getRowNr() == seat.getRowNr()
                && t.getSeat().getColNr() == seat.getColNr()));
    }

    @Test
    @Transactional
    void findBySeatPositionAndPerformance_withInvalidPosition_returnsEmpty() {
        List<Ticket> tickets = ticketRepository.findBySeatPositionAndPerformance(
            99, 99, performance.getId());
        assertTrue(tickets.isEmpty());
    }

    @Test
    @Transactional
    void countTicketsByUserAndPerformanceAndStatus_withReservedStatus_returnsTwo() {
        // create two additional RESERVED tickets
        Ticket r1 = new Ticket(); r1.setOrder(createOrder()); r1.setUser(user);
        r1.setPerformance(performance); r1.setSeat(seat);
        r1.setPaymentStatus(PaymentStatus.RESERVED); r1.setPrice(10L);
        r1.setUuid(UUID.randomUUID()); ticketRepository.save(r1);

        Ticket r2 = new Ticket(); r2.setOrder(createOrder()); r2.setUser(user);
        r2.setPerformance(performance); r2.setSeat(seat);
        r2.setPaymentStatus(PaymentStatus.RESERVED); r2.setPrice(10L);
        r2.setUuid(UUID.randomUUID()); ticketRepository.save(r2);

        long count = ticketRepository.countTicketsByUserAndPerformanceAndStatus(
            performance.getId(), user.getId(), PaymentStatus.RESERVED);

        assertEquals(2, count);
    }

    private Order createOrder() {
        Order o = new Order();
        o.setUser(user);
        o.setPrice(0L);
        o.setOrderDate(LocalDateTime.now());
        o.setOrderType(OrderType.TICKET);
        o.setFirstName(user.getFirstName());
        o.setLastName(user.getLastName());
        o.setCountry(user.getCountry());
        o.setStreet(user.getStreet());
        o.setCity(user.getCity());
        o.setHouseNr(user.getHouseNr());
        o.setZipCode(user.getZipCode());
        return orderRepository.save(o);
    }

    @Test
    void countTicketsByUserAndPerformanceAndStatus_withNoMatch_returnsZero() {
        long count = ticketRepository.countTicketsByUserAndPerformanceAndStatus(
            performance.getId(), user.getId(), PaymentStatus.CANCELLED);
        assertEquals(0, count);
    }
}
