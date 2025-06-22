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
import at.ac.tuwien.sepr.groupphase.backend.repository.CancellationReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ReceiptRepositoryIntegrationTest {


    private Ticket testTicket1;
    private Ticket testTicket2;
    private Ticket testTicket3;
    private Ticket testTicket4;
    private Ticket testTicket5;

    @Autowired
    private TicketRepository ticketRepository;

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

    @Autowired
    private ReceiptRepository receiptRepository;

    @Autowired
    private CancellationReceiptRepository cancellationReceiptRepository;

    @BeforeEach
    void beforeEach() {

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withPassword("123")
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

        Floorplan floorplan = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan()
                .withName("Stage M")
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

        Venue venue = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Somewhere")
                .withStreet("Gartengasse")
                .withCity("Vienna")
                .withZipCode("0")
                .withCountry("Austria")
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

        this.testTicket1 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.RESERVED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder1)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket2 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.CANCELLED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder2)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket3 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.CANCELLED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder3)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket4 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.PAYED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder5)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket5 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.PAYED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder5)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

    }


    @Test
    @Transactional
    void testFindTicketDtosByOrderId() {
        Long orderId = testTicket1.getOrder().getId();

        List<TicketDto> result = receiptRepository.findTicketDtosByOrderId(orderId);

        assertThat(result).hasSize(1);
        TicketDto dto = result.get(0);
        assertThat(dto.price()).isEqualTo(testTicket1.getPrice());
        assertThat(dto.seatCategory().toString()).isEqualTo(testTicket1.getSeat().getSeatCategory().toString());
        assertThat(dto.seatRowNumber()).isEqualTo(testTicket1.getSeat().getRowNr());
        assertThat(dto.seatColNumber()).isEqualTo(testTicket1.getSeat().getColNr());
    }


    /*@Test
    @Transactional
    void testFindInvoiceByOrderId() throws Exception {
        Long orderId = testTicket2.getOrder().getId();

        InvoiceProjection invoice = receiptRepository.findInvoiceByOrderId(orderId);

        Assertions.assertAll(
            () -> assertThat(invoice.getOrderId()).isEqualTo(orderId),
            () -> assertThat(invoice.getCustomerName()).contains(testTicket5.getUser().getFirstName()+" "+ testTicket5.getUser().getLastName()),
            () -> assertThat(invoice.getEventName()).isEqualTo(testTicket5.getPerformance().getEvent().getName()),
            () -> assertThat(invoice.getTotalPrice()).isEqualTo(testTicket5.getOrder().getPrice())
        );

    }*/


    @Test
    void testFindUserByOrderId() {
        Long orderId = testTicket2.getOrder().getId();

        ApplicationUser user = receiptRepository.findUserByOrderId(orderId);

        assertThat(user).isNotNull();
        assertThat(user.getEmail()).isEqualTo(testTicket2.getUser().getEmail());
    }
}
