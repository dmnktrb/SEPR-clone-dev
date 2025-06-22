package at.ac.tuwien.sepr.groupphase.backend.integrationtest.persistence;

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
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
public class OrderRepositoryPersistenceIntegrationTest {

    @Autowired private OrderRepository orderRepo;
    @Autowired private ApplicationUserRepository userRepo;
    @Autowired private EventRepository eventRepo;
    @Autowired private VenueRepository venueRepo;
    @Autowired private FloorplanRepository floorplanRepo;
    @Autowired private PerformanceRepository perfRepo;
    @Autowired private SeatRepository seatRepo;
    @Autowired private TicketRepository ticketRepo;

    private ApplicationUser user;
    private Event event;
    private Venue venue;
    private Floorplan fp;
    private Performance perf;

    @BeforeEach
    void setUp() {
        user = userRepo.save(ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Test").withLastName("User")
            .withEmail("u@example.com").withPassword("pw").build()
        );
        event = eventRepo.save(Event.EventBuilder.anEvent()
            .withName("E1").withCategory(Category.CONCERT)
            .withDescription("desc").withImage(null)
            .withStartDate(LocalDate.now()).withEndDate(LocalDate.now())
            .build()
        );
        venue = venueRepo.save(Venue.VenueBuilder.aVenue()
            .withName("V").withStreet("S").withCity("C")
            .withZipCode("Z").withCountry("X").build()
        );
        fp = floorplanRepo.save(Floorplan.FloorplanBuilder.aFloorplan()
            .withName("FP").build()
        );
        perf = perfRepo.save(Performance.PerformanceBuilder.aPerformance()
            .withEvent(event).withVenue(venue).withFloorplan(fp)
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusHours(2))
            .withSaleFigures(0L)
            .withEconomicalPrice(10L)
            .withStandardPrice(20L)
            .withStandingPrice(5L)
            .withVipPrice(50L)
            .build()
        );
    }

    @Test
    void testFindAllBasedOnId() {
        List<Order> empty = orderRepo.findAllBasedOnId(100L);
        assertTrue(empty.isEmpty(), "Should return empty when no order with that ID");

        Order o = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user)
            .withPrice(123f)
            .withOrderDate(LocalDateTime.now())
            .withOrderType(OrderType.TICKET)
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withHouseNr(user.getHouseNr())
            .withCountry(user.getCountry())
            .build()
        );

        List<Order> found = orderRepo.findAllBasedOnId(o.getId());
        assertEquals(1, found.size());
        assertEquals(o.getId(), found.get(0).getId());
    }

    @Test
    void testGetOrderById() {
        Order o = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user)
            .withPrice(77f)
            .withOrderDate(LocalDateTime.now())
            .withOrderType(OrderType.MERCH)
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .build()
        );

        Order fetched = orderRepo.getOrderById(o.getId());
        assertNotNull(fetched);
        assertEquals(o.getId(), fetched.getId());
        assertEquals(OrderType.MERCH, fetched.getOrderType());
    }

    @Test
    void testDeleteOrder() {
        Order o = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user)
            .withPrice(30f)
            .withOrderDate(LocalDateTime.now())
            .withOrderType(OrderType.TICKET)
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withHouseNr(user.getHouseNr())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .build()
        );
        Seat seat = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(fp)
            .withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(1).withColNr(1)
            .build()
        );
        ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(o).withPerformance(perf)
            .withSeat(seat).withPrice(30L).withPaymentStatus(PaymentStatus.RESERVED)
            .build()
        );

        ticketRepo.deleteAllTicketsByOrderId(o.getId());

        orderRepo.deleteOrder(o.getId());
        assertFalse(orderRepo.existsById(o.getId()),
            "Order should no longer exist after deleteOrder()");
    }

}
