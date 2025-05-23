package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.OrderServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.OrderValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Pair;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceUnitTest {

    @Mock private OrderRepository orderRepository;
    @Mock private TicketRepository ticketRepository;
    @Mock private OrderValidator orderValidator;
    @Mock private ReceiptRepository receiptRepository;
    @Mock private CancellationReceiptRepository cancellationReceiptRepository;
    @Mock private ApplicationUserRepository applicationUserRepository;

    @InjectMocks private OrderServiceImpl service;

    private Order existingOrder;
    private ApplicationUser user;

    @BeforeEach
    void setUp() {
        user = new ApplicationUser();
        user.setId(1L);
        existingOrder = new Order();
        existingOrder.setId(100L);
        existingOrder.setUser(user);
        existingOrder.setPrice(500L);
        existingOrder.setOrderDate(LocalDateTime.now());
        existingOrder.setOrderType(OrderType.TICKET);
    }

    @Test
    void changeWholeOrderToCancelled_whenPaid_createsReceiptsAndCancellationReceipt() throws ValidationException {
        LinkedList<PaymentStatus> statuses = new LinkedList<>();
        statuses.add(PaymentStatus.PAYED);

        when(orderRepository.getOrderById(100L)).thenReturn(existingOrder);
        doNothing().when(orderValidator).validateForCancellation(existingOrder);
        when(ticketRepository.getPaymentStatusesByOrderId(100L)).thenReturn(statuses);
        doNothing().when(ticketRepository).changeToCancelledBasedOnOrderId(100L);
        when(orderRepository.findAllBasedOnId(100L)).thenReturn(List.of(existingOrder));
        when(receiptRepository.findByOrderId(100L)).thenReturn(null);
        when(orderRepository.findById(100L)).thenReturn(Optional.of(existingOrder));

        service.changeWholeOrderToCancelled(100L);

        assertAll(
            () -> verify(orderValidator).validateForCancellation(existingOrder),
            () -> verify(ticketRepository).changeToCancelledBasedOnOrderId(100L),
            () -> assertEquals(OrderType.CANCELLATION, existingOrder.getOrderType()),
            () -> verify(orderRepository).saveAll(List.of(existingOrder)),
            () -> verify(receiptRepository).save(any(Receipt.class)),
            () -> verify(cancellationReceiptRepository).save(any(CancellationReceipt.class))
        );
    }


    @Test
    void changeWholeOrderToCancelled_whenReserved_deletesTicketsAndDeletesOrder() throws ValidationException {
        LinkedList<PaymentStatus> statuses = new LinkedList<>();
        statuses.add(PaymentStatus.RESERVED);

        when(orderRepository.getOrderById(100L)).thenReturn(existingOrder);
        doNothing().when(orderValidator).validateForCancellation(existingOrder);
        when(ticketRepository.getPaymentStatusesByOrderId(100L)).thenReturn(statuses);
        doNothing().when(ticketRepository).changeToCancelledBasedOnOrderId(100L);
        Order another = new Order(); another.setId(200L);
        when(orderRepository.findAllBasedOnId(100L)).thenReturn(new ArrayList<>(List.of(another)));

        service.changeWholeOrderToCancelled(100L);

        assertAll(
            () -> verify(ticketRepository).deleteAllTicketsByOrderId(100L),
            () -> verify(orderRepository).delete(another)
        );
    }

    @Test
    void deleteOrder_validatesAndDeletes() throws ValidationException {
        when(orderRepository.getOrderById(100L)).thenReturn(existingOrder);
        doNothing().when(orderValidator).validateForCancellation(existingOrder);

        service.deleteOrder(100L);

        assertAll(
            () -> verify(orderValidator).validateForCancellation(existingOrder),
            () -> verify(orderRepository).deleteOrder(100L)
        );
    }

    @Test
    void createNewOrderForCancellation_whenPaid_adjustsPricesAndSavesAndCreatesReceipt() throws ValidationException {
        Order old = new Order();
        old.setId(300L);
        old.setUser(user);
        old.setPrice(400L);
        old.setOrderDate(LocalDateTime.now().minusDays(1));
        old.setOrderType(OrderType.TICKET);

        when(orderRepository.getOrderById(300L)).thenReturn(old);
        doNothing().when(orderValidator).validateForCancellation(old);
        when(orderRepository.findById(300L)).thenReturn(Optional.of(old));
        when(applicationUserRepository.findById(1L)).thenReturn(Optional.of(user));

        Order result = service.createNewOrderForCancellation(300L, 100L, PaymentStatus.PAYED);

        assertAll(
            () -> verify(orderRepository).save(old),
            () -> verify(orderRepository).save(result),
            () -> assertEquals(300L, old.getPrice()),      // 400 - 100
            () -> assertEquals(100L, result.getPrice()),
            () -> assertEquals(OrderType.CANCELLATION, result.getOrderType()),
            () -> verify(receiptRepository).save(any(Receipt.class))
        );
    }

    @Test
    void createNewOrderForCancellation_whenReserved_doesNotCreateReceipt() throws ValidationException {
        Order old = new Order();
        old.setId(400L);
        old.setUser(user);
        old.setPrice(200L);
        old.setOrderDate(LocalDateTime.now().minusDays(1));
        old.setOrderType(OrderType.TICKET);

        when(orderRepository.getOrderById(400L)).thenReturn(old);
        doNothing().when(orderValidator).validateForCancellation(old);
        when(orderRepository.findById(400L)).thenReturn(Optional.of(old));
        when(applicationUserRepository.findById(1L)).thenReturn(Optional.of(user));

        Order result = service.createNewOrderForCancellation(400L, 50L, PaymentStatus.RESERVED);

        assertAll(
            () -> verify(receiptRepository, never()).save(any()),
            () -> assertEquals(150L, old.getPrice()),
            () -> assertEquals(50L, result.getPrice())
        );
    }

    @Test
    void getOrderById_returnsEntity() {
        when(orderRepository.getOrderById(100L)).thenReturn(existingOrder);
        Order fetched = service.getOrderById(100L);
        assertAll(
            () -> assertSame(existingOrder, fetched)
        );
    }

    @Test
    void saveOrder_delegatesToRepository() {
        service.saveOrder(existingOrder);
        verify(orderRepository).save(existingOrder);
    }
}
