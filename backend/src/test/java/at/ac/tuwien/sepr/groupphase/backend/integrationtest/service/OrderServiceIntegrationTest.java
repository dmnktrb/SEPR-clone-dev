package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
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

import static org.junit.jupiter.api.Assertions.assertFalse;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class OrderServiceIntegrationTest {

    @Autowired private OrderService orderService;
    @Autowired private ApplicationUserRepository userRepo;
    @Autowired private OrderRepository orderRepo;
    @Autowired private TicketRepository ticketRepo;
    @Autowired private EventRepository eventRepo;
    @Autowired private VenueRepository venueRepo;
    @Autowired private FloorplanRepository floorplanRepo;
    @Autowired private PerformanceRepository perfRepo;
    @Autowired private SeatRepository seatRepo;

    private ApplicationUser user;
    private Event event;
    private Venue venue;
    private Floorplan floorplan;
    private Performance performance;

    @BeforeEach
    void setUp() {
        user = userRepo.save(ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Test").withLastName("User")
            .withEmail("user@example.com").withPassword("pw").build());
        event = eventRepo.save(Event.EventBuilder.anEvent()
            .withName("TestEvent").withCategory(Category.CONCERT)
            .withDescription("desc").withImage(null)
            .withStartDate(LocalDate.now()).withEndDate(LocalDate.now()).build());
        venue = venueRepo.save(Venue.VenueBuilder.aVenue()
            .withName("V").withStreet("S").withCity("C").withZipCode("Z").withCountry("X").build());
        floorplan = floorplanRepo.save(Floorplan.FloorplanBuilder.aFloorplan().withName("FP").build());
        performance = perfRepo.save(Performance.PerformanceBuilder.aPerformance()
            .withEvent(event).withVenue(venue).withFloorplan(floorplan)
            .withStartDate(LocalDateTime.now().plusDays(5)).withEndDate(LocalDateTime.now().plusDays(10)).withSaleFigures(0L)
            .withEconomicalPrice(10L).withStandardPrice(20L).withStandingPrice(5L).withVipPrice(50L).build());
    }

    @Test
    void changeWholeOrderToCancelled_reservedTickets_deletesOrderAndTickets() throws ValidationException {
        Order order = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user).withPrice(100f)
            .withOrderDate(LocalDateTime.now().plusDays(5)).withOrderType(OrderType.TICKET)
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .build());
        Seat seat = seatRepo.save(Seat.SeatBuilder.aSeat().withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.STANDARD).withRowNr(1).withColNr(1).build());
        Ticket ticket = ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(20L).withPaymentStatus(PaymentStatus.RESERVED).build());

        orderService.changeWholeOrderToCancelled(order.getId());

        assertFalse(ticketRepo.existsById(ticket.getId()));
    }

    /*
    @Test
    void changeWholeOrderToCancelled_paidTickets_createsCancellationReceipt() throws ValidationException {
        Order order = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user).withPrice(150f)
            .withOrderDate(LocalDateTime.now().plusDays(5)).withOrderType(OrderType.TICKET) .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .build());
        Seat seat = seatRepo.save(Seat.SeatBuilder.aSeat().withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.STANDARD).withRowNr(1).withColNr(1).build());
        Ticket ticket = ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(50L).withPaymentStatus(PaymentStatus.PAYED).build());

        orderService.changeWholeOrderToCancelled(order.getId());

        Ticket moved = ticketRepo.findById(ticket.getId()).orElseThrow();
        Order cancelOrder = moved.getOrder();
        assertNotNull(cancelOrder);
        assertEquals(OrderType.CANCELLATION, cancelOrder.getOrderType());
        assertEquals(50L, moved.getPrice());
    }
    */
}
