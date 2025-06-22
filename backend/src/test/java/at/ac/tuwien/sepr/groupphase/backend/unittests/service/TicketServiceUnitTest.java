package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.SeatMapper;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.TicketMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.QrCodeLink;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.QrCodeRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TicketServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class TicketServiceUnitTest {

    @Mock private TicketRepository ticketRepository;
    @Mock private PerformanceRepository performanceRepository;
    @Mock private SeatRepository seatRepository;
    @Mock private ApplicationUserRepository userRepository;
    @Mock private TicketValidator ticketValidator;
    @Mock private OrderService orderService;
    @Mock private TicketMapper ticketMapper;
    @Mock private SeatMapper seatMapper;
    @Mock private PaymentCardRepository paymentCardRepository;
    @Mock private  OrderRepository orderRepository;
    @Mock private EmailService emailService;
    @Mock private QrCodeRepository qrCodeRepository;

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
    void removeReserved_deletesAndUpdatesOrder() throws ValidationException, MessagingException {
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
    void removePayed_createsCancellationOrder() throws ValidationException, MessagingException {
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
    void createPaidTicket_valid_createsTicket() throws ValidationException, MessagingException {
        CreateTicketDto dto = new CreateTicketDto(42L, true, 1, 1, false);
        PaymentCardForPaymentDto cardDto = new PaymentCardForPaymentDto(
            "Holder", 4111_1111_1111_1111L, 123L, LocalDate.now().plusYears(2)
        );
        PurchaseTicketDto purchaseDto = new PurchaseTicketDto(
            List.of(dto), cardDto, false, "test street", "test city", "Austria", "test firstname", "test lastname", "12", 12345
        );

        when(ticketValidator.validateTicketPurchaseDtoForPurchase(purchaseDto))
            .thenReturn(true);

        when(performanceRepository.findById(42L)).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L, 1, 1))
            .thenReturn(testSeat);

        // Mock the ticket save operation
        Ticket savedTicket = new Ticket();
        savedTicket.setUuid(UUID.randomUUID());
        when(ticketRepository.saveAndFlush(any(Ticket.class))).thenReturn(savedTicket);

        UUID uuid = UUID.randomUUID();
        when(ticketMapper.uuidsToPurchaseTicketResponseDto(anyList()))
            .thenReturn(new PurchaseTicketResponseDto(List.of(uuid)));

        PurchaseTicketResponseDto resp = service.createPaidTicket(purchaseDto);

        assertEquals(1, resp.uuids().size());
        verify(ticketRepository).saveAndFlush(argThat(t ->
            t.getPerformance().equals(testPerf) &&
                t.getSeat().equals(testSeat) &&
                t.getUser().equals(testUser) &&
                t.getPaymentStatus() == PaymentStatus.PAYED
        ));
    }

    @Test
    void createPaidTicket_invalidUser_throws() {
        when(performanceRepository.findById(anyLong())).thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(anyLong(), anyInt(), anyInt()))
            .thenReturn(testSeat);
        when(userRepository.findUserByEmail(anyString())).thenReturn(null);

        PurchaseTicketDto p = new PurchaseTicketDto(
            List.of(new CreateTicketDto(42L,true,1,1,false)),
            new PaymentCardForPaymentDto("X",1L,1L,LocalDate.now().plusDays(1)),
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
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
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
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
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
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
            false,
            "test street",
            "test city",
            "Austria",
            "test firstname",
            "test lastname",
            "12",
            12345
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
    void createReservedTicket_valid_createsTicket() throws ValidationException, MessagingException {
        CreateTicketDto dto = new CreateTicketDto(42L, true, 2, 2, true);
        ReserveTicketDto r = new ReserveTicketDto(List.of(dto));

        when(ticketValidator.validateReserveTicketDtoForReservation(r))
            .thenReturn(true);

        when(performanceRepository.findById(42L))
            .thenReturn(Optional.of(testPerf));
        when(seatRepository.findByPerformanceIdAndCoordinates(42L, 2, 2))
            .thenReturn(testSeat);

        // Mock the ticket save operation
        Ticket savedTicket = new Ticket();
        savedTicket.setUuid(UUID.randomUUID());
        when(ticketRepository.saveAndFlush(any(Ticket.class))).thenReturn(savedTicket);

        UUID uuid = UUID.randomUUID();
        when(ticketMapper.uuidsToPurchaseTicketResponseDto(anyList()))
            .thenReturn(new PurchaseTicketResponseDto(List.of(uuid)));

        // Add this mock for the EmailService
        doNothing().when(emailService).sendReservationMailAsHtml(
            anyString(),
            anyString(),
            anyString(),
            anyList()
        );

        PurchaseTicketResponseDto resp = service.createReservedTicket(r);

        assertEquals(1, resp.uuids().size());
        verify(ticketRepository).saveAndFlush(argThat(t ->
            t.getPaymentStatus() == PaymentStatus.RESERVED &&
                t.getSeat().getSeatCategory() == testSeat.getSeatCategory()
        ));

        // Optionally verify that the email service was called
        verify(emailService).sendReservationMailAsHtml(
            anyString(),
            anyString(),
            anyString(),
            anyList()
        );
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

    @Test
    void getSeatingInfoForPerformance_returnsReservedAndPaidTickets() {
        // Given
        Long performanceId = 42L;

        // Create test tickets
        Ticket reservedTicket = new Ticket();
        reservedTicket.setPaymentStatus(PaymentStatus.RESERVED);
        reservedTicket.setPerformance(testPerf);
        reservedTicket.setSeat(testSeat);

        Ticket paidTicket = new Ticket();
        paidTicket.setPaymentStatus(PaymentStatus.PAYED);
        paidTicket.setPerformance(testPerf);
        paidTicket.setSeat(testSeat);

        Ticket cancelledTicket = new Ticket();
        cancelledTicket.setPaymentStatus(PaymentStatus.CANCELLED);
        cancelledTicket.setPerformance(testPerf);
        cancelledTicket.setSeat(testSeat);

        // Mock repository to return all tickets, but service should filter them
        when(ticketRepository.findByPerformanceIdAndPaymentStatusIn(
            performanceId,
            List.of(PaymentStatus.RESERVED, PaymentStatus.PAYED)
        ))
            .thenReturn(List.of(reservedTicket, paidTicket));

        // Mock mapper
        SeatInfoDto mockDto = new SeatInfoDto(1, 1, PaymentStatus.RESERVED); // adjust based on your actual SeatInfoDto
        when(seatMapper.ticketToSeatInfoDto(any(Ticket.class)))
            .thenReturn(mockDto);

        // When
        Stream<SeatInfoDto> result = service.getSeatingInfoForPerformance(performanceId);

        // Then
        List<SeatInfoDto> resultList = result.toList();
        assertEquals(2, resultList.size());

        // Verify repository was called with correct parameters
        verify(ticketRepository).findByPerformanceIdAndPaymentStatusIn(
            performanceId,
            List.of(PaymentStatus.RESERVED, PaymentStatus.PAYED)
        );

        // Verify mapper was called for each ticket
        verify(seatMapper, times(2)).ticketToSeatInfoDto(any(Ticket.class));
    }

    @Test
    void getSeatingInfoForPerformance_noTickets_returnsEmptyStream() {
        // Given
        Long performanceId = 42L;

        when(ticketRepository.findByPerformanceIdAndPaymentStatusIn(
            performanceId,
            List.of(PaymentStatus.RESERVED, PaymentStatus.PAYED)
        ))
            .thenReturn(List.of());

        // When
        Stream<SeatInfoDto> result = service.getSeatingInfoForPerformance(performanceId);

        // Then
        assertEquals(0, result.count());
        verify(seatMapper, never()).ticketToSeatInfoDto(any());
    }

    // --- purchaseReservedTickets tests ---

    @Test
    @Transactional
    public void purchaseReservedTickets_validOrder_updatesPaymentStatusAndReturnsUuids() throws ValidationException, MessagingException {
        Long orderId = 42L;
        UUID expectedUuid = UUID.randomUUID();
        Ticket ticket = new Ticket();
        ticket.setPaymentStatus(PaymentStatus.RESERVED);
        ticket.setUuid(expectedUuid);
        List<Ticket> tickets = List.of(ticket);
        List<UUID> expectedUuids = List.of(expectedUuid);

        when(ticketRepository.getAllTicketsMatchingOrderId(orderId)).thenReturn(tickets);
        when(ticketRepository.saveAll(tickets)).thenReturn(tickets);
        when(ticketRepository.getUuidsByTicketId(orderId)).thenReturn(expectedUuids);

        PurchaseTicketResponseDto response = service.purchaseReservedTickets(orderId);

        assertEquals(expectedUuids, response.uuids(), "The returned UUIDs should match those from the repository");
        assertEquals(PaymentStatus.PAYED, ticket.getPaymentStatus(), "Ticket paymentStatus must be set to PAYED");
        verify(ticketRepository).getAllTicketsMatchingOrderId(orderId);
        verify(ticketRepository).saveAll(tickets);
        verify(ticketRepository).getUuidsByTicketId(orderId);
        verifyNoMoreInteractions(ticketRepository);
    }

    @Test
    @Transactional
    public void purchaseReservedTickets_noMatchingTickets_returnsEmptyList() throws ValidationException, MessagingException {
        Long orderId = 99L;
        when(ticketRepository.getAllTicketsMatchingOrderId(orderId)).thenReturn(Collections.emptyList());
        when(ticketRepository.saveAll(Collections.emptyList())).thenReturn(Collections.emptyList());
        when(ticketRepository.getUuidsByTicketId(orderId)).thenReturn(Collections.emptyList());

        PurchaseTicketResponseDto response = service.purchaseReservedTickets(orderId);

        assertNotNull(response.uuids(), "UUID list should never be null");
        assertTrue(response.uuids().isEmpty(), "UUID list should be empty when there are no matching tickets");
        verify(ticketRepository).getAllTicketsMatchingOrderId(orderId);
        verify(ticketRepository).saveAll(Collections.emptyList());
        verify(ticketRepository).getUuidsByTicketId(orderId);
        verifyNoMoreInteractions(ticketRepository);
    }

    @Test
    void getAllTicketsBasedOnOrderId_withValidOrder_returnsTickets() {
        // Given
        Long orderId = 1L;
        Ticket ticket = new Ticket();
        ticket.setId(100L);
        ticket.setSeat(testSeat);
        List<Ticket> tickets = List.of(ticket);

        when(ticketRepository.getAllTicketsMatchingOrderId(orderId)).thenReturn(tickets);

        TicketDto ticketDto = new TicketDto(100L, SeatCategory.STANDARD,1,1,100L); // ggf. mit Dummywerten ergänzen

        // When
        List<TicketDto> result = service.getAllTicketsBasedOnOrderId(orderId);

        // Then
        assertAll(
            () -> assertFalse(result.isEmpty()),
            () -> assertTrue(result.stream().map(TicketDto::id).toList().contains(100L))
        );

        verify(ticketRepository).getAllTicketsMatchingOrderId(orderId);
    }

    @Test
    void getTicketByUuid_withValidUuid_returnsDetails() {
        // Given
        UUID uuid = UUID.randomUUID();
        Ticket ticket = new Ticket();
        ticket.setId(123L);
        Seat seat = new Seat();
        seat.setColNr(5);
        ticket.setSeat(seat);
        ticket.setUuid(uuid);
        ticket.setPerformance(testPerf);

        DetailedTicketDto dto = new DetailedTicketDto(123L, 1L, SeatCategory.STANDARD,5, 5, 5L, "Test", LocalDateTime.now().plusHours(5)); // ggf. anpassen

        when(ticketRepository.findTicketByUuid(uuid)).thenReturn(ticket);
        // When

        DetailedTicketDto result = service.getTicketByUuid(uuid.toString());

        // Then
        assertEquals(123L, result.id());
        assertEquals(5, result.seatColNumber());
    }

    @Test
    @Transactional
    void getOrderIdByTicketId_withValidTicket_returnsOrderId() {
        // Given
        Long ticketId = 123L;
        Long orderId = 456L;
        Order order = new Order();
        order.setId(orderId);
        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setOrder(order);

        when(ticketRepository.getOrderByTicketId(ticketId)).thenReturn(order);

        // When
        Long result = service.getOrderIdByTicketId(ticketId);

        // Then
        assertEquals(orderId, result);
    }

    @Test
    void generateQrCodesForTickets_withValidTickets_generatesOrReturnsQrCodes() {
        // Given
        Long orderId = 1L;
        Long ticketId = 100L;
        UUID ticketUuid = UUID.randomUUID();
        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setUuid(ticketUuid);
        ticket.setOrder(new Order());

        when(ticketRepository.getTicketById(ticketId)).thenReturn(ticket);

        QrCodeLink qrCodeLink = new QrCodeLink();
        qrCodeLink.setUuid(UUID.randomUUID());
        qrCodeLink.setTicket(ticket);
        qrCodeLink.setUrl("someHash/" + qrCodeLink.getUuid() + "/" + ticket.getUuid());

        when(qrCodeRepository.getQrCodeLinkByTicketId(ticketId)).thenReturn(qrCodeLink);

        // When
        List<String> result = service.generateQrCodesForTickets(orderId, List.of(ticketId));

        // Then
        assertEquals(1, result.size());
        assertTrue(result.getFirst().contains(ticket.getUuid().toString()));
    }

    @Test
    void validateTicket_withValidQrCode_returnsValid() {
        // Given
        UUID ticketUuid = UUID.randomUUID();
        UUID qrCodeUuid = UUID.randomUUID();
        String hash = "secureHash";

        Ticket ticket = new Ticket();
        ticket.setUuid(ticketUuid);
        ticket.setPaymentStatus(PaymentStatus.PAYED);

        QrCodeLink qrCode = new QrCodeLink();
        qrCode.setUuid(qrCodeUuid);
        qrCode.setTicket(ticket);
        qrCode.setUrl(hash + "/" + qrCodeUuid + "/" + ticketUuid);

        when(qrCodeRepository.findByQrCodeUuid(qrCodeUuid)).thenReturn(qrCode);
        when(ticketRepository.findTicketByUuid(ticketUuid)).thenReturn(ticket);

        // When
        String result = service.validateTicket(hash, ticketUuid.toString(), qrCodeUuid.toString());

        // Then
        assertEquals("Valid Ticket", result);
    }

    @Test
    void validateTicket_withInvalidStatus_returnsInvalid() {
        // Given
        UUID ticketUuid = UUID.randomUUID();
        UUID qrCodeUuid = UUID.randomUUID();
        String hash = "secureHash";

        Ticket ticket = new Ticket();
        ticket.setUuid(ticketUuid);
        ticket.setPaymentStatus(PaymentStatus.RESERVED);

        QrCodeLink qrCode = new QrCodeLink();
        qrCode.setUuid(qrCodeUuid);
        qrCode.setTicket(ticket);
        qrCode.setUrl(hash + "/" + qrCodeUuid + "/" + ticketUuid);

        when(qrCodeRepository.findByQrCodeUuid(qrCodeUuid)).thenReturn(qrCode);
        when(ticketRepository.findTicketByUuid(ticketUuid)).thenReturn(ticket);

        // When
        String result = service.validateTicket(hash, ticketUuid.toString(), qrCodeUuid.toString());

        // Then
        assertEquals("Invalid Ticket", result);
    }

}