package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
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
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Rollback
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class TicketServiceIntegrationTest {

    @Autowired private TicketService ticketService;
    @Autowired private ApplicationUserRepository userRepo;
    @Autowired private EventRepository eventRepo;
    @Autowired private VenueRepository venueRepo;
    @Autowired private FloorplanRepository floorplanRepo;
    @Autowired private PerformanceRepository performanceRepo;
    @Autowired private OrderRepository orderRepo;
    @Autowired private SeatRepository seatRepo;
    @Autowired private TicketRepository ticketRepo;
    @Autowired private NewsPageRepository newsPageRepository;

    private ApplicationUser user;
    private Venue venue;
    private Floorplan floorplan;
    private Performance testPerformance;
    private Ticket ticket1, ticket2, ticket3, ticket4, ticket5;

    @BeforeEach
    public void setUp() {
        // -- CLEAN SLATE --
        newsPageRepository.deleteAll();
        ticketRepo.deleteAll();
        orderRepo.deleteAll();
        performanceRepo.deleteAll();
        eventRepo.deleteAll();
        seatRepo.deleteAll();
        venueRepo.deleteAll();
        floorplanRepo.deleteAll();
        userRepo.deleteAll();

        // -- ONE TEST USER --
        user = userRepo.save(ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Test")
            .withLastName("User")
            .withEmail("user@example.com")
            .withPassword("pw")
            .build());

        // -- VENUE & FLOORPLAN --
        venue = venueRepo.save(Venue.VenueBuilder.aVenue()
            .withName("Main Hall")
            .withStreet("1st St")
            .withCity("Vienna")
            .withZipCode("1010")
            .withCountry("Austria")
            .build());
        floorplan = floorplanRepo.save(Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Standard")
            .build());

        // -- ONE THEATER PERFORMANCE FOR removeTickets_reservation() TEST --
        Event theater = eventRepo.save(Event.EventBuilder.anEvent()
            .withName("Play")
            .withCategory(Category.THEATER)
            .withDescription("A play")
            .withImage(null)
            .withStartDate(LocalDate.now().plusMonths(1))
            .withEndDate(LocalDate.now().plusMonths(1).plusDays(2))
            .build());
        testPerformance = performanceRepo.save(Performance.PerformanceBuilder.aPerformance()
            .withEvent(theater)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withStartDate(LocalDate.now().plusMonths(1).plusDays(1).atStartOfDay())
            .withEndDate(LocalDate.now().plusMonths(1).plusDays(2).atStartOfDay())
            .withSaleFigures(0L)
            .withEconomicalPrice(10L)
            .withStandardPrice(20L)
            .withStandingPrice(5L)
            .withVipPrice(50L)
            .build());

        // -- FIVE “Rock Concert” PERFORMANCES + TICKETS --
        for (int i = 1; i <= 5; i++) {
            Event e = eventRepo.save(Event.EventBuilder.anEvent()
                .withName("Rock Concert" + i)
                .withCategory(Category.CONCERT)
                .withDescription("Concert " + i)
                .withImage(null)
                .withStartDate(LocalDate.now().plusMonths(1).plusDays(1))
                .withEndDate(LocalDate.now().plusMonths(1).plusDays(2))
                .build());
            Performance p = performanceRepo.save(Performance.PerformanceBuilder.aPerformance()
                .withEvent(e)
                .withVenue(venue)
                .withFloorplan(floorplan)
                .withStartDate(LocalDate.now().plusMonths(1).plusDays(1).atStartOfDay())
                .withEndDate(LocalDate.now().plusMonths(1).plusDays(2).atStartOfDay())
                .withSaleFigures(100L)
                .withEconomicalPrice(1000L)
                .withStandardPrice(2000L)
                .withStandingPrice(500L)
                .withVipPrice(5000L)
                .build());
            Order o = orderRepo.save(Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice((float)(i * 10))
                .withOrderDate(LocalDateTime.now().plusDays(i))
                .withOrderType(OrderType.TICKET)
                .withFirstName(user.getFirstName())
                .withLastName(user.getLastName())
                .withStreet(user.getStreet())
                .withCity(user.getCity())
                .withZipCode(user.getZipCode())
                .withCountry(user.getCountry())
                .build());
            Seat s = seatRepo.save(Seat.SeatBuilder.aSeat()
                .withFloorplan(floorplan)
                .withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(i)
                .withColNr(i)
                .build());
            Ticket t = ticketRepo.save(Ticket.TicketBuilder.aTicket()
                .withUser(user)
                .withOrder(o)
                .withPerformance(p)
                .withSeat(s)
                .withPrice((long)(i * 100))
                .withPaymentStatus(i % 2 == 0
                    ? PaymentStatus.RESERVED
                    : PaymentStatus.CANCELLED)
                .withUuid(UUID.randomUUID())
                .build());
            switch (i) {
                case 1 -> ticket1 = t;
                case 2 -> ticket2 = t;
                case 3 -> ticket3 = t;
                case 4 -> ticket4 = t;
                case 5 -> ticket5 = t;
            }
        }

        Seat s = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(6)
            .withColNr(6)
            .build());

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user@example.com", "pw")
        );

    }

    @BeforeEach
    void setupRequestContext() {
        MockHttpServletRequest mockRequest = new MockHttpServletRequest();
        mockRequest.addHeader("Origin", "http://localhost:4200");
        mockRequest.addHeader("Host", "localhost:8080");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));
    }

    @AfterEach
    void cleanupRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void removeTickets_reservation_deletesTicketsAndAdjustsOrder()
        throws ValidationException, MessagingException {

        Order o = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user)
            .withPrice(100f)
            .withOrderDate(LocalDateTime.now().plusDays(2))
            .withOrderType(OrderType.TICKET)
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .build());
        Seat s = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(1)
            .withColNr(1)
            .build());
        Ticket t = ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withUser(user)
            .withOrder(o)
            .withPerformance(testPerformance)
            .withSeat(s)
            .withPrice(20L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .build());

        assertThat(ticketRepo.countTicketsByOrderId(o.getId())).isEqualTo(1);

        ticketService.removeTicketsFromOrderBasedOnIds(List.of(t.getId()), o.getId());
        assertThat(ticketRepo.existsById(t.getId())).isFalse();

        Order updated = orderRepo.findById(o.getId()).orElseThrow();
        assertThat(updated.getPrice()).isEqualTo(80f);
    }

    @Test
    void searchTickets_all_returnsAllFive() throws ValidationException {
        var dto = new SearchMyTicketsDto("user@example.com", "", "ALL");
        List<MyTicketDto> list = ticketService.getTicketsOfUserByNameAndCategory(dto);
        assertThat(list)
            .isNotNull()
            .hasSize(5);
    }

    @Test
    void searchTickets_concert2_reservedOnly() throws ValidationException {
        var dto = new SearchMyTicketsDto("user@example.com", "Rock Concert2", "RESERVED");
        List<MyTicketDto> list = ticketService.getTicketsOfUserByNameAndCategory(dto);
        assertThat(list)
            .hasSize(1)
            .allSatisfy(t -> assertThat(t.paymentStatusEnum()).isEqualTo(PaymentStatus.RESERVED));
    }

    @Test
    void searchTickets_cancelledReturnsThree() throws ValidationException {
        var dto = new SearchMyTicketsDto("user@example.com", "", "CANCELLED");
        List<MyTicketDto> list = ticketService.getTicketsOfUserByNameAndCategory(dto);
        assertThat(list)
            .isNotNull()
            .hasSize(3);
    }

    @Test
    void invalidCategory_throws() {
        var bad = new SearchMyTicketsDto("user@example.com", "", "FOO");
        assertThatThrownBy(() ->
            ticketService.getTicketsOfUserByNameAndCategory(bad)
        ).isInstanceOf(ValidationException.class);
    }

    @Test
    @Transactional
    public void createPaidTicket_withValidPurchaseTicketDto_createsCorrectTickets() throws ValidationException, MessagingException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            true,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
        );

        PurchaseTicketResponseDto result = ticketService.createPaidTicket(toPurchase);

        assertAll(
            () -> assertFalse(result.uuids().isEmpty()),
            () -> assertTrue(ticketRepo.count() > 0)
        );
    }

    @Test
    @Transactional
    public void createPaidTicket_withNotValidUser_throwsUsernameNotFoundException() throws ValidationException {

        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert2")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
        );

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("INVALID", 123)
        );

        assertThrows(
            UsernameNotFoundException.class, () -> ticketService.createPaidTicket(toPurchase)
        );
    }

    @Test
    @Transactional
    public void createPaidTicket_withNotValidPurchaseTicketDto_throwsValidationException() throws ValidationException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            11111111111111111L,
            13L,
            LocalDate.now().minusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
        );


        assertThrows(
            ValidationException.class, () -> ticketService.createPaidTicket(toPurchase)
        );
    }

    @Test
    @Transactional
    public void createPaidTicket_withNotValidSeat_throwsNotFoundException() throws ValidationException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            -1,
            -1,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
        );


        assertThrows(
            NotFoundException.class, () -> ticketService.createPaidTicket(toPurchase)
        );
    }

    @Test
    @Transactional
    public void createReservedTicket_withValidReserveTicketDto_createsReservedTicket() throws ValidationException, MessagingException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            true
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(List.of(createTicketDto));

        PurchaseTicketResponseDto result = ticketService.createReservedTicket(toReserve);

        assertAll(
            () -> assertFalse(result.uuids().isEmpty()),
            () -> assertTrue(ticketRepo.count() > 0)
        );
    }

    @Test
    @Transactional
    public void createReservedTicket_withNotValidReserveTicketDto_throwsValidationException() throws ValidationException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            false
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(List.of(createTicketDto));

        assertThrows(ValidationException.class, () -> ticketService.createReservedTicket(toReserve));
    }

    @Test
    @Transactional
    public void createReservedTicket_withNotValidSeat_throwsNotFoundException() throws ValidationException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            -1,
            -1,
            true
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(List.of(createTicketDto));

        assertThrows(NotFoundException.class, () -> ticketService.createReservedTicket(toReserve));
    }

    @Test
    @Transactional
    public void createPaidTicket_forAlreadyReservedSeat_throwsValidationException() throws ValidationException, MessagingException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto1 = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase1 = new PurchaseTicketDto(
            List.of(createTicketDto1),
            paymentCardForPaymentDto,
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
        );

        ticketService.createPaidTicket(toPurchase1);

        CreateTicketDto createTicketDto2 = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            false
        );


        PurchaseTicketDto toPurchase2 = new PurchaseTicketDto(
            List.of(createTicketDto2),
            paymentCardForPaymentDto,
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
        );

        assertThrows(ValidationException.class, () -> ticketService.createPaidTicket(toPurchase2));
    }

    @Test
    @Transactional
    public void createReservedTicket_forAlreadyReservedSeat_throwsValidationException() throws ValidationException, MessagingException {
        Performance p = performanceRepo.findByEvent(eventRepo.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto1 = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            true
        );


        ReserveTicketDto toReserve1 = new ReserveTicketDto(
            List.of(createTicketDto1)
        );

        ticketService.createReservedTicket(toReserve1);

        CreateTicketDto createTicketDto2 = new CreateTicketDto(
            p.getId(),
            true,
            6,
            6,
            true
        );


        ReserveTicketDto toReserve2 = new ReserveTicketDto(
            List.of(createTicketDto1)
        );

        assertThrows(ValidationException.class, () -> ticketService.createReservedTicket(toReserve2));
    }

    @Test
    void getSeatingInfoForPerformance_returnsOnlyReservedAndPaidTickets() {

        // Create test performance
        Event event = eventRepo.save(Event.EventBuilder.anEvent()
            .withName("Test Event")
            .withDescription("Test desc")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusDays(1))
            .withCategory(Category.CONCERT)
            .build());

        Performance testPerf = performanceRepo.save(Performance.PerformanceBuilder.aPerformance()
            .withEvent(event)
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusDays(1))
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withEconomicalPrice(1000L)
            .withStandardPrice(1000L)
            .withStandingPrice(1000L)
            .withVipPrice(1000L)
            .build());

        // Create seats with different coordinates
        Seat seat1 = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(10)
            .withColNr(20)
            .build());

        Seat seat2 = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.VIP)
            .withRowNr(30)
            .withColNr(40)
            .build());

        Seat seat3 = seatRepo.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.ECONOMICAL)
            .withRowNr(50)
            .withColNr(60)
            .build());

        // Create order with all required fields
        Order testOrder = orderRepo.save(Order.OrderBuilder.anOrder()
            .withUser(user)
            .withOrderType(OrderType.TICKET)
            .withOrderDate(LocalDateTime.now())
            .withPrice(100f)
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withStreet(user.getStreet())
            .withCity(user.getCity())
            .withZipCode(user.getZipCode())
            .withCountry(user.getCountry())
            .withHouseNr(user.getHouseNr())
            .build());

        // Create tickets with different statuses
        ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withPerformance(testPerf)
            .withSeat(seat1)
            .withUser(user)
            .withOrder(testOrder)
            .withPrice(100L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .build());

        ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withPerformance(testPerf)
            .withSeat(seat2)
            .withUser(user)
            .withOrder(testOrder)
            .withPrice(100L)                   // Add price if required
            .withPaymentStatus(PaymentStatus.PAYED)
            .build());

        ticketRepo.save(Ticket.TicketBuilder.aTicket()
            .withPerformance(testPerf)
            .withSeat(seat3)
            .withUser(user)
            .withOrder(testOrder)
            .withPrice(100L)                   // Add price if required
            .withPaymentStatus(PaymentStatus.CANCELLED)
            .build());

        List<SeatInfoDto> result = ticketService.getSeatingInfoForPerformance(testPerf.getId())
            .toList();

        assertAll(
            () -> assertThat(result)
                .hasSize(2)
                .extracting(SeatInfoDto::status)
                .containsExactlyInAnyOrder(PaymentStatus.RESERVED, PaymentStatus.PAYED),

            () -> assertThat(result)
                .extracting(SeatInfoDto::rowNr)
                .containsExactlyInAnyOrder(10, 30),

            () -> assertThat(result)
                .extracting(SeatInfoDto::colNr)
                .containsExactlyInAnyOrder(20, 40),

            () -> assertThat(result)
                .noneMatch(dto -> dto.status() == PaymentStatus.CANCELLED),

            () -> assertThat(result)
                .noneMatch(dto -> dto.rowNr() == 50 && dto.colNr() == 60)
        );
    }

    @Test
    @Transactional
    public void getAllTicketsBasedOnOrderId_withValidOrder_returnsTickets() {
        Order order = ticketRepo.getOrderByTicketId(ticket1.getId());
        List<TicketDto> tickets = ticketService.getAllTicketsBasedOnOrderId(order.getId());
        List<Long> idList = tickets.stream()
                .map(TicketDto::id)
                .toList();


        assertAll(
            () -> assertFalse(tickets.isEmpty()),
            () -> assertTrue(idList.contains(ticket1.getId()))
        );
    }

    @Test
    @Transactional
    public void generateQrCodesForTickets_withValidTickets_generatesOrReturnsQrCodes() {
        List<String> urls = ticketService.generateQrCodesForTickets(ticket1.getOrder().getId(), List.of(ticket1.getId()));

        assertAll(
            () -> assertEquals(1, urls.size()),
            () -> assertTrue(urls.getFirst().contains(ticket1.getUuid().toString()))
        );
    }

    @Test
    @Transactional
    public void validateTicket_withValidQrCode_returnsValid() {
        Ticket ticket = ticket1;
        ticket.setPaymentStatus(PaymentStatus.PAYED);
        ticketRepo.save(ticket);
        String url = ticketService.generateQrCodesForTickets(ticket.getOrder().getId(), List.of(ticket.getId())).getFirst();

        String[] parts = url.split("/");
        String hash = parts[0];
        String qrUuid = parts[1];
        String ticketUuid = parts[2];

        String result = ticketService.validateTicket(hash, ticketUuid, qrUuid);
        assertEquals("Valid Ticket", result);
    }

    @Test
    @Transactional
    public void validateTicket_withInvalidStatus_returnsInvalid() {
        Ticket ticket = ticket1;
        ticket.setPaymentStatus(PaymentStatus.RESERVED);
        ticketRepo.save(ticket);

        String url = ticketService.generateQrCodesForTickets(ticket.getOrder().getId(), List.of(ticket.getId())).get(0);
        String[] parts = url.split("/");
        String hash = parts[0];
        String qrUuid = parts[1];
        String ticketUuid = parts[2];

        String result = ticketService.validateTicket(hash, ticketUuid, qrUuid);
        assertEquals("Invalid Ticket", result);
    }

    @Test
    @Transactional
    public void getTicketByUuid_withValidUuid_returnsDetails() {
        Ticket ticket = ticket1;

        DetailedTicketDto dto = ticketService.getTicketByUuid(ticket.getUuid().toString());
        assertEquals(ticket.getId(), dto.id());
        assertEquals(ticket.getSeat().getColNr(), dto.seatColNumber());
    }

    @Test
    @Transactional
    public void getOrderIdByTicketId_withValidTicket_returnsOrderId() {
        Ticket ticket = ticket1;
        Long orderId = ticketService.getOrderIdByTicketId(ticket.getId());

        assertEquals(ticket.getOrder().getId(), orderId);
    }


}
