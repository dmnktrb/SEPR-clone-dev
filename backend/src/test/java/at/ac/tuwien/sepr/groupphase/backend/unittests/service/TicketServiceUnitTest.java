package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.TicketMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TicketServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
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

    @Mock private TicketRepository          ticketRepository;
    @Mock private PerformanceRepository     performanceRepository;
    @Mock private SeatRepository            seatRepository;
    @Mock private ApplicationUserRepository userRepository;
    @Mock private TicketValidator           ticketValidator;
    @Mock private OrderService              orderService;
    @Mock private TicketMapper              ticketMapper;
    @Mock private PaymentCardRepository     paymentCardRepository;

    @InjectMocks private TicketServiceImpl service;

    private ApplicationUser testUser;
    private Performance testPerf;
    private Seat testSeat;

    @BeforeEach
    void init() {
        // authenticate
        testUser = ApplicationUser.Builder.anApplicationUser()
            .withEmail("test@test.com")
            .withPassword("pw")
            .build();
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(testUser.getEmail(), null)
        );
        // lenient stub for user lookup
        lenient().when(userRepository.findUserByEmail(testUser.getEmail()))
            .thenReturn(testUser);

        // prepare a dummy performance and seat
        testPerf = Performance.PerformanceBuilder.aPerformance()
            .withId(42L)
            .withStartDate(LocalDateTime.now().plusDays(1))
            .withEndDate(LocalDateTime.now().plusDays(1).plusHours(2))
            .withEconomicalPrice(50L)
            .withStandardPrice(80L)
            .withVipPrice(120L)
            .withStandingPrice(40L)
            .build();
        testSeat = Seat.SeatBuilder.aSeat()
            .withId(99L)
            .withSeatCategory(SeatCategory.STANDARD)
            .build();
    }

    // --- removeTicketsFromOrderBasedOnIds ---

    @Test
    void removeReserved_deletesAndUpdatesOrder() throws ValidationException {
        long orderId = 10L;
        when(ticketRepository.getPaymentStatusesByOrderId(orderId))
            .thenReturn(List.of(PaymentStatus.RESERVED));
        Ticket t = new Ticket(); t.setPrice(20L);
        when(ticketRepository.getTicketById(1L)).thenReturn(t);
        doNothing().when(ticketValidator).validateTicketForCancellation(t);
        when(ticketRepository.countTicketsByOrderId(orderId)).thenReturn(0L);
        Order existing = new Order(); existing.setPrice(100L);
        when(orderService.getOrderById(orderId)).thenReturn(existing);

        service.removeTicketsFromOrderBasedOnIds(List.of(1L), orderId);

        verify(ticketRepository).changeCancelledBasedOnOrderAndTicketId(orderId, 1L);
        verify(ticketRepository).delete(t);
        verify(orderService).saveOrder(existing);
        verify(orderService).deleteOrder(orderId);
    }

    @Test
    void removePayed_createsCancellationOrder() throws ValidationException {
        long orderId = 20L;
        when(ticketRepository.getPaymentStatusesByOrderId(orderId))
            .thenReturn(List.of(PaymentStatus.PAYED));
        Ticket t = new Ticket(); t.setPrice(30L);
        when(ticketRepository.getTicketById(2L)).thenReturn(t);
        doNothing().when(ticketValidator).validateTicketForCancellation(t);
        when(ticketRepository.countTicketsByOrderId(orderId)).thenReturn(2L);
        Order cancelOrder = new Order();
        when(orderService.createNewOrderForCancellation(orderId, 30L, PaymentStatus.PAYED))
            .thenReturn(cancelOrder);

        service.removeTicketsFromOrderBasedOnIds(List.of(2L), orderId);

        verify(orderService).createNewOrderForCancellation(orderId, 30L, PaymentStatus.PAYED);
        verify(ticketRepository).changeOrderIdToCancellationOrderId(cancelOrder, 2L);
        verify(orderService, never()).deleteOrder(orderId);
    }

    // --- createPaidTicket ---

    @Test
    void createPaidTicket_valid_createsTicket() throws ValidationException {
        CreateTicketDto dto = new CreateTicketDto(42L, true, 1, 1, false);
        PaymentCardForPaymentDto cardDto = new PaymentCardForPaymentDto(
            "Holder", 4111_1111_1111_1111L, 123L, LocalDate.now().plusYears(2)
        );
        PurchaseTicketDto purchaseDto = new PurchaseTicketDto(
            List.of(dto), cardDto, false
        );

        when(ticketValidator.validateTicketPurchaseDtoForPurchase(purchaseDto))
            .thenReturn(true);

        when(performanceRepository.findById(42L)).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L, 1, 1))
            .thenReturn(testSeat);

        UUID uuid = UUID.randomUUID();
        when(ticketMapper.uuidsToPurchaseTicketResponseDto(anyList()))
            .thenReturn(new PurchaseTicketResponseDto(List.of(uuid)));

        PurchaseTicketResponseDto resp = service.createPaidTicket(purchaseDto);

        assertEquals(1, resp.uuids().size());
        verify(ticketRepository).save(argThat(t ->
            t.getPerformance().equals(testPerf) &&
                t.getSeat().equals(testSeat) &&
                t.getUser().equals(testUser) &&
                t.getPaymentStatus() == PaymentStatus.PAYED
        ));
    }

    @Test
    void createPaidTicket_invalidUser_throws() {
        // make performance & seat valid so user-check is reached
        when(performanceRepository.findById(anyLong())).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(anyLong(), anyInt(), anyInt()))
            .thenReturn(testSeat);
        when(userRepository.findUserByEmail(anyString())).thenReturn(null);

        PurchaseTicketDto p = new PurchaseTicketDto(
            List.of(new CreateTicketDto(42L,true,1,1,false)),
            new PaymentCardForPaymentDto("X",1L,1L,LocalDate.now().plusDays(1)),
            false
        );

        assertThrows(UsernameNotFoundException.class,
            () -> service.createPaidTicket(p)
        );
    }

    @Test
    void createPaidTicket_invalidDto_throws() throws ValidationException {
        PurchaseTicketDto p = new PurchaseTicketDto(
            List.of(new CreateTicketDto(42L,true,1,1,false)),
            new PaymentCardForPaymentDto("X",1L,1L,LocalDate.now().minusYears(1)),
            false
        );

        doThrow(new ValidationException("bad", List.of("invalid")))
            .when(ticketValidator).validateTicketPurchaseDtoForPurchase(p);

        assertThrows(ValidationException.class,
            () -> service.createPaidTicket(p)
        );
    }

    @Test
    void createPaidTicket_badSeat_throws() {
        CreateTicketDto dto = new CreateTicketDto(42L, true, 9, 9, false);
        PurchaseTicketDto p = new PurchaseTicketDto(
            List.of(dto),
            new PaymentCardForPaymentDto("X",1L,1L,LocalDate.now().plusDays(1)),
            false
        );

        when(performanceRepository.findById(42L)).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L,9,9))
            .thenReturn(null);

        assertThrows(NotFoundException.class,
            () -> service.createPaidTicket(p)
        );
    }

    @Test
    void createPaidTicket_alreadyReserved_throws() throws ValidationException {
        CreateTicketDto dto = new CreateTicketDto(42L,true,1,1,false);
        PurchaseTicketDto p = new PurchaseTicketDto(
            List.of(dto),
            new PaymentCardForPaymentDto("X",1L,1L,LocalDate.now().plusDays(1)),
            false
        );

        when(performanceRepository.findById(42L)).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L,1,1))
            .thenReturn(testSeat);
        doThrow(new ValidationException("taken", List.of("invalid")))
            .when(ticketValidator).validateTicketPurchaseDtoForPurchase(any());

        assertThrows(ValidationException.class,
            () -> service.createPaidTicket(p)
        );
    }

    // --- createReservedTicket ---

    @Test
    void createReservedTicket_valid_createsTicket() throws ValidationException {
        CreateTicketDto dto = new CreateTicketDto(42L, true, 2, 2, true);
        ReserveTicketDto r = new ReserveTicketDto(List.of(dto));

        when(ticketValidator.validateReserveTicketDtoForReservation(r))
            .thenReturn(true);

        when(performanceRepository.findById(42L))
            .thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L, 2, 2))
            .thenReturn(testSeat);

        UUID uuid = UUID.randomUUID();
        when(ticketMapper.uuidsToPurchaseTicketResponseDto(anyList()))
            .thenReturn(new PurchaseTicketResponseDto(List.of(uuid)));

        PurchaseTicketResponseDto resp = service.createReservedTicket(r);

        assertEquals(1, resp.uuids().size());
        verify(ticketRepository).save(argThat(t ->
            t.getPaymentStatus() == PaymentStatus.RESERVED &&
                t.getSeat().getSeatCategory() == testSeat.getSeatCategory()
        ));
    }


    @Test
    void createReservedTicket_invalidDto_throws() throws ValidationException {
        ReserveTicketDto r = new ReserveTicketDto(
            List.of(new CreateTicketDto(42L,true,2,2,false))
        );
        doThrow(new ValidationException("must reserve", List.of("invalid")))
            .when(ticketValidator).validateReserveTicketDtoForReservation(r);

        assertThrows(ValidationException.class,
            () -> service.createReservedTicket(r)
        );
    }

    @Test
    void createReservedTicket_badSeat_throws() {
        CreateTicketDto dto = new CreateTicketDto(42L,true,5,5,true);
        ReserveTicketDto r = new ReserveTicketDto(List.of(dto));

        when(performanceRepository.findById(42L)).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L,5,5))
            .thenReturn(null);

        assertThrows(NotFoundException.class,
            () -> service.createReservedTicket(r)
        );
    }

    @Test
    void createReservedTicket_alreadyReserved_throws() throws ValidationException {
        CreateTicketDto dto = new CreateTicketDto(42L,true,3,3,true);
        ReserveTicketDto r = new ReserveTicketDto(List.of(dto));

        when(performanceRepository.findById(42L)).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L,3,3))
            .thenReturn(testSeat);
        doThrow(new ValidationException("taken", List.of("invalid")))
            .when(ticketValidator).validateReserveTicketDtoForReservation(r);

        assertThrows(ValidationException.class,
            () -> service.createReservedTicket(r)
        );
    }
}
