package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.TicketMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TicketServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class TicketServiceUnitTest {

    @Mock private TicketRepository ticketRepository;
    @Mock private TicketValidator ticketValidator;
    @Mock private OrderService orderService;

    @InjectMocks private TicketServiceImpl service;

    @Test
    void removeTicketsFromOrderBasedOnIds_reserved_deletesAndUpdatesOrder() throws ValidationException {
        long orderId = 10L;
        LinkedList<PaymentStatus> statuses = new LinkedList<>();
        statuses.add(PaymentStatus.RESERVED);
        when(ticketRepository.getPaymentStatusesByOrderId(orderId)).thenReturn(statuses);

        Ticket t = new Ticket();
        t.setPrice(20L);
        when(ticketRepository.getTicketById(1L)).thenReturn(t);
        doNothing().when(ticketValidator).validateTicketForCancellation(t);
        when(ticketRepository.countTicketsByOrderId(orderId)).thenReturn(0L);

        Order existing = new Order();
        existing.setPrice(100L);
        when(orderService.getOrderById(orderId)).thenReturn(existing);

        service.removeTicketsFromOrderBasedOnIds(List.of(1L), orderId);

        assertAll(
            () -> verify(ticketRepository).changeCancelledBasedOnOrderAndTicketId(orderId, 1L),
            () -> verify(ticketRepository).delete(t),
            () -> verify(orderService).saveOrder(existing),
            () -> verify(orderService).deleteOrder(orderId)
        );
    }

    @Test
    void removeTicketsFromOrderBasedOnIds_payed_createsCancellationOrder() throws ValidationException {
        long orderId = 20L;
        LinkedList<PaymentStatus> statuses = new LinkedList<>();
        statuses.add(PaymentStatus.PAYED);
        when(ticketRepository.getPaymentStatusesByOrderId(orderId)).thenReturn(statuses);

        Ticket t = new Ticket();
        t.setPrice(30L);
        when(ticketRepository.getTicketById(2L)).thenReturn(t);
        doNothing().when(ticketValidator).validateTicketForCancellation(t);
        when(ticketRepository.countTicketsByOrderId(orderId)).thenReturn(2L);

        Order cancelledOrder = new Order();
        when(orderService.createNewOrderForCancellation(orderId, 30L, PaymentStatus.PAYED))
            .thenReturn(cancelledOrder);

        service.removeTicketsFromOrderBasedOnIds(List.of(2L), orderId);

        assertAll(
            () -> verify(orderService).createNewOrderForCancellation(orderId, 30L, PaymentStatus.PAYED),
            () -> verify(ticketRepository).changeOrderIdToCancellationOrderId(cancelledOrder, 2L),
            () -> verify(orderService, never()).deleteOrder(orderId)
        );
    }

    /*
    @Autowired
    TicketService ticketService;

    @Autowired
    TicketRepository ticketRepository;

    @Autowired
    TicketMapper ticketMapper;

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

        performanceRepository.save(performance);

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(TEST_EMAIL, applicationUser.getPassword())
        );
    }

    @Test
    @Transactional
    public void createPaidTicket_withValidPurchaseTicketDto_createsCorrectTickets() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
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
            false
        );

        PurchaseTicketResponseDto result = ticketService.createPaidTicket(toPurchase);

        assertAll(
            () -> assertFalse(result.uuids().isEmpty()),
            () -> assertTrue(ticketRepository.count() > 0)
        );
    }

    @Test
    @Transactional
    public void createPaidTicket_withNotValidUser_throwsUsernameNotFoundException() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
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
            false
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
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();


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
            false
        );


        assertThrows(
            ValidationException.class, () -> ticketService.createPaidTicket(toPurchase)
        );
    }

    @Test
    @Transactional
    public void createPaidTicket_withNotValidSeat_throwsNotFoundException() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();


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
            false
        );


        assertThrows(
            NotFoundException.class, () -> ticketService.createPaidTicket(toPurchase)
        );
    }

    @Test
    @Transactional
    public void createReservedTicket_withValidReserveTicketDto_createsReservedTicket() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            true
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(List.of(createTicketDto));

        PurchaseTicketResponseDto result = ticketService.createReservedTicket(toReserve);

        assertAll(
            () -> assertFalse(result.uuids().isEmpty()),
            () -> assertTrue(ticketRepository.count() > 0)
        );
    }

    @Test
    @Transactional
    public void createReservedTicket_withNotValidReserveTicketDto_throwsValidationException() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            false
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(List.of(createTicketDto));

        assertThrows(ValidationException.class, () -> ticketService.createReservedTicket(toReserve));
    }

    @Test
    @Transactional
    public void createReservedTicket_withNotValidSeat_throwsNotFoundException() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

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
    public void createPaidTicket_forAlreadyReservedSeat_throwsValidationException() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        CreateTicketDto createTicketDto1 = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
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
            false
        );

        ticketService.createPaidTicket(toPurchase1);

        CreateTicketDto createTicketDto2 = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            false
        );


        PurchaseTicketDto toPurchase2 = new PurchaseTicketDto(
            List.of(createTicketDto2),
            paymentCardForPaymentDto,
            false
        );

        assertThrows(ValidationException.class, () -> ticketService.createPaidTicket(toPurchase2));
    }

    @Test
    @Transactional
    public void createReservedTicket_forAlreadyReservedSeat_throwsValidationException() throws ValidationException {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName(TEST_EVENT_NAME)).getFirst();

        CreateTicketDto createTicketDto1 = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            true
        );


        ReserveTicketDto toReserve1 = new ReserveTicketDto(
            List.of(createTicketDto1)
        );

        ticketService.createReservedTicket(toReserve1);

        CreateTicketDto createTicketDto2 = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            true
        );


        ReserveTicketDto toReserve2 = new ReserveTicketDto(
            List.of(createTicketDto1)
        );

        assertThrows(ValidationException.class, () -> ticketService.createReservedTicket(toReserve2));
    }



    */
}
