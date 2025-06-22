package at.ac.tuwien.sepr.groupphase.backend.integrationtest.persistence;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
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
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class TicketRepositoryPersistenceIntegrationTest {

    @Autowired
    private TicketRepository ticketRepo;
    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private ApplicationUserRepository userRepo;
    @Autowired
    private EventRepository eventRepo;
    @Autowired
    private VenueRepository venueRepo;
    @Autowired
    private FloorplanRepository floorplanRepo;
    @Autowired
    private PerformanceRepository perfRepo;
    @Autowired
    private SeatRepository seatRepo;

    private ApplicationUser user;
    private Event event;
    private Venue venue;
    private Floorplan floorplan;
    private Performance performance;

    @BeforeEach
    void init() {
        user = userRepo.save(ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Test").withLastName("User")
            .withEmail("u@example.com").withPassword("pw").build());
        event = eventRepo.save(Event.EventBuilder.anEvent()
            .withName("E").withCategory(Category.CONCERT)
            .withDescription("d").withImage(null)
            .withStartDate(LocalDate.now()).withEndDate(LocalDate.now()).build());
        venue = venueRepo.save(Venue.VenueBuilder.aVenue()
            .withName("V").withStreet("S").withCity("C").withZipCode("Z").withCountry("X").build());
        floorplan = floorplanRepo.save(Floorplan.FloorplanBuilder.aFloorplan().withName("FP").build());
        performance = perfRepo.save(Performance.PerformanceBuilder.aPerformance()
            .withEvent(event).withVenue(venue).withFloorplan(floorplan)
            .withStartDate(LocalDateTime.now()).withEndDate(LocalDateTime.now()).withSaleFigures(0L)
            .withEconomicalPrice(10L).withStandardPrice(20L).withStandingPrice(5L).withVipPrice(50L).build());
    }

    @Test
    void testChangeToCancelledBasedOnOrderId() {
        Order order = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user).withPrice(100f)
            .withOrderDate(LocalDateTime.now())
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .withHouseNr(user.getHouseNr())
            .withOrderType(OrderType.TICKET).build());
        Seat seat = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan).withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(1).withColNr(1).build());
        Ticket t1 = ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(30L).withPaymentStatus(PaymentStatus.PAYED).build());

        Ticket t2 = ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(40L).withPaymentStatus(PaymentStatus.RESERVED).build());

        ticketRepo.changeToCancelledBasedOnOrderId(order.getId());
        List<PaymentStatus> statuses = ticketRepo.getPaymentStatusesByOrderId(order.getId());
        assertEquals(2, statuses.size());
        assertTrue(statuses.stream().allMatch(s -> s == PaymentStatus.CANCELLED));
    }

    @Test
    void testChangeOrderIdToCancellationOrderId() {
        Order order = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user).withPrice(80f)
            .withOrderDate(LocalDateTime.now())
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .withOrderType(OrderType.TICKET).build());
        order.setOrderDate(LocalDateTime.now().plusDays(1));
        Order cancel = new Order();
        cancel.setUser(user);
        cancel.setOrderDate(LocalDateTime.now());
        cancel.setOrderType(OrderType.CANCELLATION);
        cancel.setFirstName(user.getFirstName());
        cancel.setLastName(user.getLastName());
        cancel.setStreet(user.getStreet());
        cancel.setCity(user.getCity());
        cancel.setZipCode(user.getZipCode());
        cancel.setCountry(user.getCountry());
        cancel.setPrice(0f);
        cancel = orderRepo.save(cancel);

        Seat seat = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan).withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(1).withColNr(1).build());
        Ticket t = ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(60L).withPaymentStatus(PaymentStatus.PAYED).build());

        ticketRepo.changeOrderIdToCancellationOrderId(cancel, t.getId());
        Ticket reloaded = ticketRepo.getTicketById(t.getId());
        assertEquals(PaymentStatus.PAYED, reloaded.getPaymentStatus());
    }

    @Test
    void testDeleteAllTicketsByOrderId() {
        Order order = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user).withPrice(50f)
            .withOrderDate(LocalDateTime.now())
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .withOrderType(OrderType.TICKET).build());
        Seat seat = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan).withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(1).withColNr(1).build());
        ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(20L).withPaymentStatus(PaymentStatus.RESERVED).build());
        ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(30L).withPaymentStatus(PaymentStatus.RESERVED).build());

        assertEquals(2, ticketRepo.countTicketsByOrderId(order.getId()));
        ticketRepo.deleteAllTicketsByOrderId(order.getId());
        assertEquals(0, ticketRepo.countTicketsByOrderId(order.getId()));
    }

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private FloorplanRepository floorplanRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private VenueRepository venueRepository;

    private Ticket ticket1;
    private Ticket ticket2;
    private Ticket ticket3;
    private Ticket ticket4;
    private Ticket ticket5;

    private Order emptyOrder;

    @BeforeEach
    public void beforeEach() {
        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withPassword("123")
                .build()
        );

        Event event1 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert1")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Event event2 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert2")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Event event3 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert3")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Event event4 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert4")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Event event5 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert5")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Venue venue = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Somewhere")
                .withStreet("Gartengasse")
                .withCity("Vienna")
                .withZipCode("0")
                .withCountry("Austria")
                .build()
        );

        Floorplan floorplan = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan()
                .withName("Stage M")
                .build()
        );

        Performance performance1 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event1)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Performance performance2 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event2)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Performance performance3 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event3)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Performance performance4 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event4)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Performance performance5 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event5)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Order testOrder1 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withHouseNr(applicationUser.getHouseNr())
                .build()
        );

        Order testOrder2 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(2))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withHouseNr(applicationUser.getHouseNr())
                .build()
        );

        Order testOrder3 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(3))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withHouseNr(applicationUser.getHouseNr())
                .build()
        );

        Order testOrder4 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(4))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withHouseNr(applicationUser.getHouseNr())
                .build()
        );

        Order testOrder5 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(5))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withHouseNr(applicationUser.getHouseNr())
                .build()
        );

        Seat seat = this.seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withSeatCategory(SeatCategory.STANDARD)
                .withColNr(5)
                .withRowNr(3)
                .withFloorplan(floorplan)
                .build()
        );


        this.ticket1 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance1)
            .withPrice(2000L)
            .withPaymentStatus(PaymentStatus.PAYED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder1)
            .withSeat(seat)
            .build();


        this.ticket2 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance2)
            .withPrice(200L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder2)
            .withSeat(seat)
            .build();

        this.ticket3 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance3)
            .withPrice(1000L)
            .withPaymentStatus(PaymentStatus.CANCELLED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder3)
            .withSeat(seat)
            .build();


        this.ticket4 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance4)
            .withPrice(8000L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder4)
            .withSeat(seat)
            .build();

        this.ticket5 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance5)
            .withPrice(3000L)
            .withPaymentStatus(PaymentStatus.CANCELLED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder5)
            .withSeat(seat)
            .build();

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        this.emptyOrder = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(2))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withHouseNr(applicationUser.getHouseNr())
                .build()
        );

    }

   /* @Test
    void testFindOrderIdsByUserEmailAndOptionalInput() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailAndOptionalInput("user@example.com", "rockconcert1");
        assertThat(result).containsExactly(ticket1.getOrder().getId());
    }

    @Test
    void testFindOrderIdsByUserEmailCategoryAndEventTitle() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle("user@example.com", PaymentStatus.RESERVED, "Concert4");
        assertThat(result).containsExactly(ticket4.getOrder().getId());
    } */

    @Test
    void testFindTicketDtosByOrderId() {
        List<TicketDto> dtos = ticketRepository.findTicketDtosByOrderId(ticket1.getOrder().getId());
        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).id()).isEqualTo(ticket1.getId());
    }

    @Test
    void testGetPaymentStatusOfTicketWithId() {
        PaymentStatus status = ticketRepository.getPaymentStatusOfTicketWithId(ticket2.getId());
        assertThat(status).isEqualTo(PaymentStatus.RESERVED);
    }

    @Test
    void testFindPerformanceDateByTicketId() {
        LocalDateTime date = ticketRepository.findPerformanceDateByTicketId(ticket3.getId());
        assertThat(date).isEqualTo(ticket3.getPerformance().getStartDate());
    }

    @Test
    void testFindTotalPriceByOrderId() {
        BigDecimal price = ticketRepository.findTotalPriceByOrderId(ticket4.getOrder().getId());
        assertThat(price).isEqualByComparingTo(BigDecimal.valueOf(150.0));
    }

    @Test
    void testFindEventNameByTicketId() {
        String eventName = ticketRepository.findEventNameByTicketId(ticket5.getId());
        assertThat(eventName).isEqualTo("Rock Concert5");
    }

    /*
    @Test
    void testFindOrderIdsByUserEmailAndOptionalInput_NoMatch() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailAndOptionalInput("user@example.com", "nonexistent");
        assertThat(result).isEmpty();
    }

    @Test
    void testFindOrderIdsByUserEmailAndOptionalInput_IgnoreSpacesAndCase() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailAndOptionalInput("user@example.com", "RoCk   ConCerT2");
        assertThat(result).containsExactly(ticket2.getOrder().getId());
    }

    @Test
    void testFindOrderIdsByUserEmailCategoryAndEventTitle_EmptyInputShouldStillMatch() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle("user@example.com", PaymentStatus.RESERVED, "");
        assertThat(result).containsExactlyInAnyOrder(ticket2.getOrder().getId(), ticket4.getOrder().getId());
    }

    @Test
    void testFindOrderIdsByUserEmailCategoryAndEventTitle_NullInputShouldStillMatch() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle("user@example.com", PaymentStatus.RESERVED, null);
        assertThat(result).containsExactlyInAnyOrder(ticket2.getOrder().getId(), ticket4.getOrder().getId());
    }

    @Test
    void testFindOrderIdsByUserEmailCategoryAndEventTitle_NullEmailShouldReturnEmpty() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle(null, PaymentStatus.RESERVED, null);
        assertThat(result).isEmpty();
    }

    @Test
    void testFindOrderIdsByUserEmailCategoryAndEventTitle_NullCategoryShouldReturnEmpty() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle("user@example.com", null, null);
        assertThat(result).isEmpty();
    }
*/
    @Test
    void testFindTicketDtosByOrderId_MultipleTicketsInOrder() {
        Ticket extraTicket = Ticket.TicketBuilder.aTicket()
            .withUser(ticket1.getUser())
            .withPerformance(ticket1.getPerformance())
            .withPrice(999L)
            .withPaymentStatus(PaymentStatus.PAYED)
            .withUuid(UUID.randomUUID())
            .withOrder(ticket1.getOrder())
            .withSeat(ticket1.getSeat())
            .build();
        ticketRepository.save(extraTicket);

        List<TicketDto> dtos = ticketRepository.findTicketDtosByOrderId(ticket1.getOrder().getId());
        assertThat(dtos).hasSize(2);
        assertThat(dtos.stream().map(TicketDto::id)).containsExactlyInAnyOrder(ticket1.getId(), extraTicket.getId());
    }

    @Test
    void testGetPaymentStatusOfTicketWithId_InvalidId() {
        PaymentStatus status = ticketRepository.getPaymentStatusOfTicketWithId(-999L);
        assertThat(status).isNull();
    }

    @Test
    void testFindPerformanceDateByTicketId_InvalidId() {
        LocalDateTime result = ticketRepository.findPerformanceDateByTicketId(-1L);
        assertThat(result).isNull();
    }

    @Test
    void testFindTotalPriceByOrderId_InvalidId() {
        BigDecimal price = ticketRepository.findTotalPriceByOrderId(-999L);
        assertThat(price).isNull();
    }

    @Test
    void testFindEventNameByTicketId_InvalidId() {
        String name = ticketRepository.findEventNameByTicketId(-42L);
        assertThat(name).isNull();
    }

    /*
    @Test
    void testFindOrderIdsByUserEmailAndOptionalInput_NullInputShouldReturnAllUserOrders() {
        List<Long> result = ticketRepository.findOrderIdsByUserEmailAndOptionalInput("user@example.com", null);
        assertThat(result).contains(ticket1.getOrder().getId(), ticket2.getOrder().getId(), ticket4.getOrder().getId());
    }*/

    @Test
    void testFindTicketDtosByOrderId_EmptyOrderShouldReturnEmptyList() {
        orderRepository.save(emptyOrder);
        List<TicketDto> dtos = ticketRepository.findTicketDtosByOrderId(emptyOrder.getId());
        assertThat(dtos).isEmpty();
    }


}
