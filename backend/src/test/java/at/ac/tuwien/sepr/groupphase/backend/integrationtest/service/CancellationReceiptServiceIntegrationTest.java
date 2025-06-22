package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.CancellationReceipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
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
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.CancellationReceiptServiceImpl;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CancellationReceiptServiceIntegrationTest {

    @Autowired
    private CancellationReceiptServiceImpl cancel;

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

    @Autowired
    private ReceiptRepository receiptRepository;

    @Autowired
    private CancellationReceiptRepository cancellationReceiptRepository;

    private Receipt receiptNow;
    private Receipt receiptOld;
    private Receipt receiptOld2;
    private Receipt receiptOlddddd;

    private CancellationReceipt cancellationReceiptNow;
    private CancellationReceipt cancellationReceiptOld;
    private CancellationReceipt cancellationReceiptOld2;
    private CancellationReceipt cancellationReceiptOld3;
    private CancellationReceipt cancellationReceiptOld4;

    private ApplicationUser applicationUser;



    @BeforeEach
    public void beforeEach() {
            this.applicationUser= applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withStreet("Gartengasse")
                .withHouseNr("1")
                .withCity("Vienna")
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
                .withHouseNr(applicationUser.getHouseNr())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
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


        this.ticketRepository.save( Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance1)
            .withPrice(2000L)
            .withPaymentStatus(PaymentStatus.PAYED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder1)
            .withSeat(seat)
            .build());


        this.ticketRepository.save( Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance2)
            .withPrice(200L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder2)
            .withSeat(seat)
            .build());

        this.ticketRepository.save(Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance3)
            .withPrice(1000L)
            .withPaymentStatus(PaymentStatus.CANCELLED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder3)
            .withSeat(seat)
            .build());


        this.ticketRepository.save(Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance4)
            .withPrice(8000L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder4)
            .withSeat(seat)
            .build());

        this.ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance5)
            .withPrice(3000L)
            .withPaymentStatus(PaymentStatus.CANCELLED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder5)
            .withSeat(seat)
            .build());

        //needs to stay in the database
        receiptNow = this.receiptRepository.save(
            Receipt.ReceiptBuilder.aReceipt()
                .withUser(applicationUser)
                .withOrder(testOrder1)
                .withOrderType(OrderType.TICKET)
                .withInvoiceDate(LocalDateTime.now().minusYears(1))
                .build()
        );

        cancellationReceiptNow = this.cancellationReceiptRepository.save(
            CancellationReceipt.CancellationReceiptBuilder.aCancellationReceipt()
                .withInvoiceCancellationDate(LocalDateTime.now().minusYears(1))
                .withReceipt(receiptNow)
                .build()
        );

        //needs to be deleted
        receiptOlddddd = this.receiptRepository.save(
            Receipt.ReceiptBuilder.aReceipt()
                .withUser(applicationUser)
                .withOrder(testOrder5)
                .withOrderType(OrderType.TICKET)
                .withInvoiceDate(LocalDateTime.now().minusYears(4))
                .build()
        );

        //needs to be deleted
        receiptOld = this.receiptRepository.save(
            Receipt.ReceiptBuilder.aReceipt()
                .withUser(applicationUser)
                .withOrder(testOrder2)
                .withOrderType(OrderType.TICKET)
                .withInvoiceDate(LocalDateTime.now().minusYears(4))
                .build()
        );

        cancellationReceiptOld = this.cancellationReceiptRepository.save(
            CancellationReceipt.CancellationReceiptBuilder.aCancellationReceipt()
                .withInvoiceCancellationDate(LocalDateTime.now().minusYears(2))
                .withReceipt(receiptOld)
                .build()
        );

        //needs to be deleted
        receiptOld2 = this.receiptRepository.save(
            Receipt.ReceiptBuilder.aReceipt()
                .withUser(applicationUser)
                .withOrder(testOrder3)
                .withOrderType(OrderType.TICKET)
                .withInvoiceDate(LocalDateTime.now().minusYears(6))
                .build()
        );

        cancellationReceiptOld2 = this.cancellationReceiptRepository.save(
            CancellationReceipt.CancellationReceiptBuilder.aCancellationReceipt()
                .withInvoiceCancellationDate(LocalDateTime.now().minusYears(4).minusDays(4))
                .withReceipt(receiptOld2)
                .build()
        );

        cancellationReceiptOld3 = this.cancellationReceiptRepository.save(
            CancellationReceipt.CancellationReceiptBuilder.aCancellationReceipt()
                .withInvoiceCancellationDate(LocalDateTime.now().minusYears(4).minusDays(3))
                .withReceipt(receiptOld2)
                .build()
        );

        cancellationReceiptOld4 = this.cancellationReceiptRepository.save(
            CancellationReceipt.CancellationReceiptBuilder.aCancellationReceipt()
                .withInvoiceCancellationDate(LocalDateTime.now().minusYears(2).minusDays(2))
                .withReceipt(receiptOld2)
                .build()
        );



    }

    @Test
    @Transactional
    void testCleanupOldReceiptsAndCancellations() {

        cancel.cleanupOldReceiptsAndCancellations();

        assertAll(
            () -> assertThat(receiptRepository.findById(receiptOlddddd.getId())).isEmpty(),
            () -> assertThat(cancellationReceiptRepository.findById(cancellationReceiptOld2.getId())).isEmpty(),
            () -> assertThat(cancellationReceiptRepository.findById(cancellationReceiptOld3.getId())).isEmpty(),
            () -> assertThat(cancellationReceiptRepository.findById(cancellationReceiptOld4.getId())).isPresent(),
            () -> assertThat(receiptRepository.findById(receiptNow.getId())).isPresent(),
            () -> assertThat(cancellationReceiptRepository.findById(cancellationReceiptNow.getId())).isPresent(),
            () -> assertThat(receiptRepository.findById(receiptOld.getId())).isPresent(),
            () -> assertThat(cancellationReceiptRepository.findById(cancellationReceiptOld.getId())).isPresent()
        );
    }


    @Test
    @Transactional
    void testUserDelete_ReceiptShouldRemainInDatabase() {
        applicationUserRepository.delete(applicationUser);

        assertAll(
            () ->  assertThat(this.receiptRepository.findInvoiceByOrderId(receiptNow.getOrder().getId())).isNotNull(),
            () -> assertThat(this.cancellationReceiptRepository.findInvoiceCancellationIdByReceiptId(receiptNow.getId())).isNotNull(),
            () -> assertThat(this.receiptRepository.findInvoiceByOrderId(receiptNow.getOrder().getId()).getCustomerEmail()).isEqualTo("user@example.com"),
            () -> assertThat(this.receiptRepository.findInvoiceByOrderId(receiptNow.getOrder().getId()).getCustomerStreet()).isEqualTo("Gartengasse"),
            () -> assertThat(this.receiptRepository.findInvoiceByOrderId(receiptNow.getOrder().getId()).getCustomerHouseNumber()).isEqualTo("1"),
            () -> assertThat(this.receiptRepository.findInvoiceByOrderId(receiptNow.getOrder().getId()).getCustomerCity()).isEqualTo("Vienna")
        );

    }

}
