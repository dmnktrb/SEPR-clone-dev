package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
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

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@Transactional

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class TicketServiceIntegrationTest {

    @Autowired
    private TicketService ticketService;
    @Autowired
    private ApplicationUserRepository userRepo;
    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private TicketRepository ticketRepo;
    @Autowired
    private EventRepository eventRepo;
    @Autowired
    private VenueRepository venueRepo;
    @Autowired
    private FloorplanRepository floorplanRepo;
    @Autowired
    private PerformanceRepository performanceRepo;
    @Autowired
    private SeatRepository seatRepo;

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
            .withName("TestEvent").withCategory(Category.THEATER)
            .withDescription("desc").withImage(null)
            .withStartDate(LocalDate.now()).withEndDate(LocalDate.now()).build());
        venue = venueRepo.save(Venue.VenueBuilder.aVenue()
            .withName("V").withStreet("S").withCity("C").withZipCode("Z").withCountry("X").build());
        floorplan = floorplanRepo.save(Floorplan.FloorplanBuilder.aFloorplan().withName("FP").build());
        performance = performanceRepo.save(Performance.PerformanceBuilder.aPerformance()
            .withEvent(event).withVenue(venue).withFloorplan(floorplan)
            .withStartDate(LocalDateTime.now().plusDays(2)).withEndDate(LocalDateTime.now().plusDays(3)).withSaleFigures(0L)
            .withEconomicalPrice(10L).withStandardPrice(20L).withStandingPrice(5L).withVipPrice(50L).build());
    }

    @Test
    void removeTickets_reservation_deletesTicketsAndAdjustsOrder() throws ValidationException {
        Order order = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user).withPrice(100f)
            .withOrderDate(LocalDateTime.now().plusDays(2)).withOrderType(OrderType.TICKET).build());
        Seat seat = seatRepo.save(Seat.SeatBuilder.aSeat().withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.STANDARD).withRowNr(1).withColNr(1).build());
        Ticket ticket = ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user).withOrder(order).withPerformance(performance)
            .withSeat(seat).withPrice(20L).withPaymentStatus(PaymentStatus.RESERVED).build());
        long initialCount = ticketRepo.countTicketsByOrderId(order.getId());
        assertEquals(1, initialCount);

        ticketService.removeTicketsFromOrderBasedOnIds(List.of(ticket.getId()), order.getId());

        assertFalse(ticketRepo.existsById(ticket.getId()));
        Order updated = orderRepo.findById(order.getId()).orElseThrow();
        assertEquals(80f, updated.getPrice());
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
                .build()
        );

        Order testOrder2 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(2))
                .withOrderType(OrderType.MERCH)
                .build()
        );

        Order testOrder3 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(3))
                .withOrderType(OrderType.MERCH)
                .build()
        );

        Order testOrder4 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(4))
                .withOrderType(OrderType.MERCH)
                .build()
        );

        Order testOrder5 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(5))
                .withOrderType(OrderType.MERCH)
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

    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledValidInput() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "ALL"
        );

        ticketRepository.save(ticket1);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1)
            .isNotNull()
            .hasSize(1);


        MyTicketDto dto = ticketList1.get(0);

        assertAll(
            () -> assertThat(ticket1.getPrice()).isEqualTo(dto.order().get(0).price()),
            () -> assertThat(dto.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket1.getOrder().getPrice())),
            () -> assertThat(dto.performanceDate()).isEqualTo(ticket1.getPerformance().getStartDate()),
            () -> assertThat(dto.paymentStatusEnum()).isEqualTo(ticket1.getPaymentStatus()),
            () -> assertThat(dto.eventName()).isEqualTo(ticket1.getPerformance().getEvent().getName()),
            () -> assertThat(dto.order().get(0).seatCategory()).isEqualTo(ticket1.getSeat().getSeatCategory())
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithNoInputTitle_GetPerformancesSortedByDate() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "ALL"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1)
            .isNotNull()
            .hasSize(5);

        MyTicketDto dto1 = ticketList1.get(0);
        MyTicketDto dto2 = ticketList1.get(1);
        MyTicketDto dto3 = ticketList1.get(2);
        MyTicketDto dto4 = ticketList1.get(3);
        MyTicketDto dto5 = ticketList1.get(4);

        assertAll(
            () -> assertThat(ticket1.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket1.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket1.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket1.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket1.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket1.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket2.getPrice()).isEqualTo(dto2.order().get(0).price()),
            () -> assertThat(dto2.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket2.getOrder().getPrice())),
            () -> assertThat(dto2.performanceDate()).isEqualTo(ticket2.getPerformance().getStartDate()),
            () -> assertThat(dto2.paymentStatusEnum()).isEqualTo(ticket2.getPaymentStatus()),
            () -> assertThat(dto2.eventName()).isEqualTo(ticket2.getPerformance().getEvent().getName()),
            () -> assertThat(dto2.order().get(0).seatCategory()).isEqualTo(ticket2.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket3.getPrice()).isEqualTo(dto3.order().get(0).price()),
            () -> assertThat(dto3.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket3.getOrder().getPrice())),
            () -> assertThat(dto3.performanceDate()).isEqualTo(ticket3.getPerformance().getStartDate()),
            () -> assertThat(dto3.paymentStatusEnum()).isEqualTo(ticket3.getPaymentStatus()),
            () -> assertThat(dto3.eventName()).isEqualTo(ticket3.getPerformance().getEvent().getName()),
            () -> assertThat(dto3.order().get(0).seatCategory()).isEqualTo(ticket3.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket4.getPrice()).isEqualTo(dto4.order().get(0).price()),
            () -> assertThat(dto4.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket4.getOrder().getPrice())),
            () -> assertThat(dto4.performanceDate()).isEqualTo(ticket4.getPerformance().getStartDate()),
            () -> assertThat(dto4.paymentStatusEnum()).isEqualTo(ticket4.getPaymentStatus()),
            () -> assertThat(dto4.eventName()).isEqualTo(ticket4.getPerformance().getEvent().getName()),
            () -> assertThat(dto4.order().get(0).seatCategory()).isEqualTo(ticket4.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket5.getPrice()).isEqualTo(dto5.order().get(0).price()),
            () -> assertThat(dto5.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket5.getOrder().getPrice())),
            () -> assertThat(dto5.performanceDate()).isEqualTo(ticket5.getPerformance().getStartDate()),
            () -> assertThat(dto5.paymentStatusEnum()).isEqualTo(ticket5.getPaymentStatus()),
            () -> assertThat(dto5.eventName()).isEqualTo(ticket5.getPerformance().getEvent().getName()),
            () -> assertThat(dto5.order().get(0).seatCategory()).isEqualTo(ticket5.getSeat().getSeatCategory())
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithNotFullInputTitle_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert",
            "ALL"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);


        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1)
            .isNotNull()
            .hasSize(5);

        MyTicketDto dto1 = ticketList1.get(0);
        MyTicketDto dto2 = ticketList1.get(1);
        MyTicketDto dto3 = ticketList1.get(2);
        MyTicketDto dto4 = ticketList1.get(3);
        MyTicketDto dto5 = ticketList1.get(4);

        assertAll(
            () -> assertThat(ticket1.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket1.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket1.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket1.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket1.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket1.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket2.getPrice()).isEqualTo(dto2.order().get(0).price()),
            () -> assertThat(dto2.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket2.getOrder().getPrice())),
            () -> assertThat(dto2.performanceDate()).isEqualTo(ticket2.getPerformance().getStartDate()),
            () -> assertThat(dto2.paymentStatusEnum()).isEqualTo(ticket2.getPaymentStatus()),
            () -> assertThat(dto2.eventName()).isEqualTo(ticket2.getPerformance().getEvent().getName()),
            () -> assertThat(dto2.order().get(0).seatCategory()).isEqualTo(ticket2.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket3.getPrice()).isEqualTo(dto3.order().get(0).price()),
            () -> assertThat(dto3.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket3.getOrder().getPrice())),
            () -> assertThat(dto3.performanceDate()).isEqualTo(ticket3.getPerformance().getStartDate()),
            () -> assertThat(dto3.paymentStatusEnum()).isEqualTo(ticket3.getPaymentStatus()),
            () -> assertThat(dto3.eventName()).isEqualTo(ticket3.getPerformance().getEvent().getName()),
            () -> assertThat(dto3.order().get(0).seatCategory()).isEqualTo(ticket3.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket4.getPrice()).isEqualTo(dto4.order().get(0).price()),
            () -> assertThat(dto4.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket4.getOrder().getPrice())),
            () -> assertThat(dto4.performanceDate()).isEqualTo(ticket4.getPerformance().getStartDate()),
            () -> assertThat(dto4.paymentStatusEnum()).isEqualTo(ticket4.getPaymentStatus()),
            () -> assertThat(dto4.eventName()).isEqualTo(ticket4.getPerformance().getEvent().getName()),
            () -> assertThat(dto4.order().get(0).seatCategory()).isEqualTo(ticket4.getSeat().getSeatCategory())
        );


        assertAll(
            () -> assertThat(ticket5.getPrice()).isEqualTo(dto5.order().get(0).price()),
            () -> assertThat(dto5.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket5.getOrder().getPrice())),
            () -> assertThat(dto5.performanceDate()).isEqualTo(ticket5.getPerformance().getStartDate()),
            () -> assertThat(dto5.paymentStatusEnum()).isEqualTo(ticket5.getPaymentStatus()),
            () -> assertThat(dto5.eventName()).isEqualTo(ticket5.getPerformance().getEvent().getName()),
            () -> assertThat(dto5.order().get(0).seatCategory()).isEqualTo(ticket5.getSeat().getSeatCategory())
        );

    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithFullInputTitle_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert1",
            "ALL"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1)
            .isNotNull()
            .hasSize(1);

        MyTicketDto dto1 = ticketList1.get(0);

        assertAll(
            () -> assertThat(ticket1.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket1.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket1.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket1.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket1.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket1.getSeat().getSeatCategory())
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithWrongInputTitle_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock C0nCert",
            "ALL"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rocky",
            "ALL"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert9",
            "ALL"
        );

        SearchMyTicketsDto searchDto4 = new SearchMyTicketsDto(
            "user@example.com",
            "9Rock Concert1",
            "ALL"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto1);
        List<MyTicketDto> ticketList2 = ticketService.getTicketsOfUserByNameAndCategory(searchDto2);
        List<MyTicketDto> ticketList3 = ticketService.getTicketsOfUserByNameAndCategory(searchDto3);
        List<MyTicketDto> ticketList4 = ticketService.getTicketsOfUserByNameAndCategory(searchDto4);


        assertAll(
            () -> assertThat(ticketList1).isNotNull().hasSize(0),
            () -> assertThat(ticketList2).isNotNull().hasSize(0),
            () -> assertThat(ticketList3).isNotNull().hasSize(0),
            () -> assertThat(ticketList4).isNotNull().hasSize(0)
        );

    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchPAYEDWidthNoInputTitle_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "PAYED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1)
            .isNotNull()
            .hasSize(1);

        MyTicketDto dto1 = ticketList1.get(0);

        assertAll(
            () -> assertThat(ticket1.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket1.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket1.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket1.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket1.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket1.getSeat().getSeatCategory())
        );

    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchPAYEDWithInputTitle_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert",
            "PAYED"
        );


        ticketRepository.save(ticket1);
        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1)
            .isNotNull()
            .hasSize(1);

        MyTicketDto dto1 = ticketList1.get(0);

        assertAll(
            () -> assertThat(ticket1.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket1.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket1.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket1.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket1.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket1.getSeat().getSeatCategory())
        );

    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchPAYEDWithWrongInputTitle_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concertt",
            "PAYED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert2",
            "PAYED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "4Rock Concert4",
            "PAYED"
        );


        SearchMyTicketsDto searchDto4 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert:",
            "PAYED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto1);
        List<MyTicketDto> ticketList2 = ticketService.getTicketsOfUserByNameAndCategory(searchDto2);
        List<MyTicketDto> ticketList3 = ticketService.getTicketsOfUserByNameAndCategory(searchDto3);
        List<MyTicketDto> ticketList4 = ticketService.getTicketsOfUserByNameAndCategory(searchDto4);

        assertAll(
            () -> assertThat(ticketList1).isNotNull().hasSize(0),
            () -> assertThat(ticketList2).isNotNull().hasSize(0),
            () -> assertThat(ticketList3).isNotNull().hasSize(0),
            () -> assertThat(ticketList4).isNotNull().hasSize(0)
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchCANCELLEDWithNoInputField_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "CANCELLED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);


        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1)
            .isNotNull()
            .hasSize(2);

        MyTicketDto dto1 = ticketList1.get(0);
        MyTicketDto dto2 = ticketList1.get(1);

        assertAll(
            () -> assertThat(ticket3.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket3.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket3.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket3.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket3.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket3.getSeat().getSeatCategory())
        );

        assertAll(
            () -> assertThat(ticket5.getPrice()).isEqualTo(dto2.order().get(0).price()),
            () -> assertThat(dto2.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket5.getOrder().getPrice())),
            () -> assertThat(dto2.performanceDate()).isEqualTo(ticket5.getPerformance().getStartDate()),
            () -> assertThat(dto2.paymentStatusEnum()).isEqualTo(ticket5.getPaymentStatus()),
            () -> assertThat(dto2.eventName()).isEqualTo(ticket5.getPerformance().getEvent().getName()),
            () -> assertThat(dto2.order().get(0).seatCategory()).isEqualTo(ticket5.getSeat().getSeatCategory())
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchCANCELLEDWithInputField_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert3",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert5",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert",
            "CANCELLED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto1);
        List<MyTicketDto> ticketList2 = ticketService.getTicketsOfUserByNameAndCategory(searchDto2);
        List<MyTicketDto> ticketList3 = ticketService.getTicketsOfUserByNameAndCategory(searchDto3);

        assertAll(
            () -> assertThat(ticketList1).isNotNull().hasSize(1),
            () -> assertThat(ticketList2).isNotNull().hasSize(1),
            () -> assertThat(ticketList3).isNotNull().hasSize(2)
        );


        MyTicketDto dto1 = ticketList1.get(0);

        MyTicketDto dto2 = ticketList2.get(0);

        MyTicketDto dto3 = ticketList3.get(0);
        MyTicketDto dto4 = ticketList3.get(1);

        assertAll(
            () -> assertThat(ticket3.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket3.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket3.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket3.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket3.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket3.getSeat().getSeatCategory())
        );

        assertAll(
            () -> assertThat(ticket5.getPrice()).isEqualTo(dto2.order().get(0).price()),
            () -> assertThat(dto2.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket5.getOrder().getPrice())),
            () -> assertThat(dto2.performanceDate()).isEqualTo(ticket5.getPerformance().getStartDate()),
            () -> assertThat(dto2.paymentStatusEnum()).isEqualTo(ticket5.getPaymentStatus()),
            () -> assertThat(dto2.eventName()).isEqualTo(ticket5.getPerformance().getEvent().getName()),
            () -> assertThat(dto2.order().get(0).seatCategory()).isEqualTo(ticket5.getSeat().getSeatCategory())
        );

        assertAll(
            () -> assertThat(ticket3.getPrice()).isEqualTo(dto3.order().get(0).price()),
            () -> assertThat(dto3.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket3.getOrder().getPrice())),
            () -> assertThat(dto3.performanceDate()).isEqualTo(ticket3.getPerformance().getStartDate()),
            () -> assertThat(dto3.paymentStatusEnum()).isEqualTo(ticket3.getPaymentStatus()),
            () -> assertThat(dto3.eventName()).isEqualTo(ticket3.getPerformance().getEvent().getName()),
            () -> assertThat(dto3.order().get(0).seatCategory()).isEqualTo(ticket3.getSeat().getSeatCategory()),

            () -> assertThat(ticket5.getPrice()).isEqualTo(dto4.order().get(0).price()),
            () -> assertThat(dto4.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket5.getOrder().getPrice())),
            () -> assertThat(dto4.performanceDate()).isEqualTo(ticket5.getPerformance().getStartDate()),
            () -> assertThat(dto4.paymentStatusEnum()).isEqualTo(ticket5.getPaymentStatus()),
            () -> assertThat(dto4.eventName()).isEqualTo(ticket5.getPerformance().getEvent().getName()),
            () -> assertThat(dto4.order().get(0).seatCategory()).isEqualTo(ticket5.getSeat().getSeatCategory())
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchCANCELLEDWithWrongInputField_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concertd",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 0",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 3",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto4 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock C0ncert",
            "CANCELLED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto1);
        List<MyTicketDto> ticketList2 = ticketService.getTicketsOfUserByNameAndCategory(searchDto2);
        List<MyTicketDto> ticketList3 = ticketService.getTicketsOfUserByNameAndCategory(searchDto3);
        List<MyTicketDto> ticketList4 = ticketService.getTicketsOfUserByNameAndCategory(searchDto4);

        assertAll(
            () -> assertThat(ticketList1).isNotNull().hasSize(0),
            () -> assertThat(ticketList2).isNotNull().hasSize(0),
            () -> assertThat(ticketList3).isNotNull().hasSize(0),
            () -> assertThat(ticketList4).isNotNull().hasSize(0)
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchRESERVEDWithNoInputField_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "RESERVED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1).isNotNull().hasSize(2);

        MyTicketDto dto1 = ticketList1.get(0);
        MyTicketDto dto2 = ticketList1.get(1);

        assertAll(
            () -> assertThat(ticket2.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket2.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket2.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket2.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket2.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket2.getSeat().getSeatCategory()),

            () -> assertThat(ticket4.getPrice()).isEqualTo(dto2.order().get(0).price()),
            () -> assertThat(dto2.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket4.getOrder().getPrice())),
            () -> assertThat(dto2.performanceDate()).isEqualTo(ticket4.getPerformance().getStartDate()),
            () -> assertThat(dto2.paymentStatusEnum()).isEqualTo(ticket4.getPaymentStatus()),
            () -> assertThat(dto2.eventName()).isEqualTo(ticket4.getPerformance().getEvent().getName()),
            () -> assertThat(dto2.order().get(0).seatCategory()).isEqualTo(ticket4.getSeat().getSeatCategory())
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchRESERVEDWithFullInputField_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert2",
            "RESERVED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert4",
            "RESERVED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto1);

        List<MyTicketDto> ticketList2 = ticketService.getTicketsOfUserByNameAndCategory(searchDto2);

        assertAll(
            () -> assertThat(ticketList1).isNotNull().hasSize(1),
            () -> assertThat(ticketList2).isNotNull().hasSize(1)
        );

        MyTicketDto dto1 = ticketList1.get(0);
        MyTicketDto dto2 = ticketList2.get(0);

        assertAll(
            () -> assertThat(ticket2.getPrice()).isEqualTo(dto1.order().get(0).price()),
            () -> assertThat(dto1.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket2.getOrder().getPrice())),
            () -> assertThat(dto1.performanceDate()).isEqualTo(ticket2.getPerformance().getStartDate()),
            () -> assertThat(dto1.paymentStatusEnum()).isEqualTo(ticket2.getPaymentStatus()),
            () -> assertThat(dto1.eventName()).isEqualTo(ticket2.getPerformance().getEvent().getName()),
            () -> assertThat(dto1.order().get(0).seatCategory()).isEqualTo(ticket2.getSeat().getSeatCategory()),

            () -> assertThat(ticket4.getPrice()).isEqualTo(dto2.order().get(0).price()),
            () -> assertThat(dto2.totalPriceOrder()).isEqualByComparingTo(new BigDecimal(ticket4.getOrder().getPrice())),
            () -> assertThat(dto2.performanceDate()).isEqualTo(ticket4.getPerformance().getStartDate()),
            () -> assertThat(dto2.paymentStatusEnum()).isEqualTo(ticket4.getPaymentStatus()),
            () -> assertThat(dto2.eventName()).isEqualTo(ticket4.getPerformance().getEvent().getName()),
            () -> assertThat(dto2.order().get(0).seatCategory()).isEqualTo(ticket4.getSeat().getSeatCategory())
        );
    }

    @Test
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchRESERVEDWithWrongInputField_GetPerformancesSortedByDate() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 4",
            "RESERVED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concer70",
            "RESERVED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 2",
            "RESERVED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto1);
        List<MyTicketDto> ticketList2 = ticketService.getTicketsOfUserByNameAndCategory(searchDto2);
        List<MyTicketDto> ticketList3 = ticketService.getTicketsOfUserByNameAndCategory(searchDto3);


        assertAll(
            () -> assertThat(ticketList1).isNotNull().hasSize(0),
            () -> assertThat(ticketList2).isNotNull().hasSize(0),
            () -> assertThat(ticketList3).isNotNull().hasSize(0)
        );
    }


    @Test
    @Transactional
    void searchTickets_DatabaseNotFilledNoTicketsFound_returnsEmptyList() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Something good in the old bad days",
            "ALL"
        );


        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1).isNotNull().hasSize(0);
    }

    @Test
    @Transactional
    void searchTickets_DatabaseNotFilledValidInput() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Testing stuff",
            "ALL"
        );

        List<MyTicketDto> ticketList1 = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(ticketList1).isNotNull().hasSize(0);
    }

    @Test
    @Transactional
    void searchTickets_DatabaseNotFilledInvalidInputTooLongInput() throws Exception {

        String a = "";
        for (int i = 0; i < 300; i++) {
            a = a + "1";
        }

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            a,
            "ALL"
        );

        assertThatThrownBy(() -> ticketService.getTicketsOfUserByNameAndCategory(searchDto))
            .isInstanceOf(ValidationException.class);


    }

    @ParameterizedTest
    @ValueSource(strings = {"ALL", "PAYED", "CANCELLED", "RESERVED"})
    void searchTickets_DatabaseNotFilledValidCategory_returnsEmptyList(String category) throws ValidationException  {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Testing stuff",
            category
        );

        List<MyTicketDto> result = ticketService.getTicketsOfUserByNameAndCategory(searchDto);

        assertThat(result)
            .isNotNull()
            .hasSize(0);
    }

    @Test
    @Transactional
    void searchTickets_DatabaseNotFilledInvalidCategory() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "null",
            "Hallo",
            "ALLL"
        );

        assertThatThrownBy(() -> ticketService.getTicketsOfUserByNameAndCategory(searchDto))
            .isInstanceOf(ValidationException.class);


    }

    @Test
    @Transactional
    void searchTickets_DatabaseNotFilledInvalidEmail() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "null",
            "Hallo",
            "ALL"
        );

        assertThatThrownBy(() -> ticketService.getTicketsOfUserByNameAndCategory(searchDto))
            .isInstanceOf(ValidationException.class);


    }


}
