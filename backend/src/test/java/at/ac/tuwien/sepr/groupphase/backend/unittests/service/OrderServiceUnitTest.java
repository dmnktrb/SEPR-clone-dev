package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.CancellationReceipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CancellationReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.OrderServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.OrderValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class    OrderServiceUnitTest {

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
        existingOrder.setFirstName(user.getFirstName());
        existingOrder.setLastName(user.getLastName());
        existingOrder.setCountry(user.getCountry());
        existingOrder.setStreet(user.getStreet());
        existingOrder.setCity(user.getCity());
        existingOrder.setHouseNr(user.getHouseNr());
        existingOrder.setZipCode(user.getZipCode());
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
        when(receiptRepository.findByOrderId(100L)).thenReturn(Collections.emptyList());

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
        // arrange
        Order old = new Order();
        old.setId(300L);
        old.setUser(user);
        old.setPrice(400L);
        old.setOrderDate(LocalDateTime.now().minusDays(1));
        old.setFirstName(user.getFirstName());
        old.setLastName(user.getLastName());
        old.setCountry(user.getCountry());
        old.setStreet(user.getStreet());
        old.setCity(user.getCity());
        old.setHouseNr(user.getHouseNr());
        old.setZipCode(user.getZipCode());
        old.setOrderType(OrderType.TICKET);

        when(orderRepository.getOrderById(300L)).thenReturn(old);
        when(orderRepository.findById(any())).thenReturn(Optional.of(old));
        doNothing().when(orderValidator).validateForCancellation(old);
        when(applicationUserRepository.findById(user.getId()))
            .thenReturn(Optional.of(user));

        // echo back whatever gets saved
        when(orderRepository.save(any(Order.class)))
            .thenAnswer(inv -> inv.getArgument(0));
        when(receiptRepository.save(any(Receipt.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // act
        Order result = service.createNewOrderForCancellation(300L, 100L, PaymentStatus.PAYED);

        // assert
        assertAll(
            () -> verify(orderValidator).validateForCancellation(old),
            () -> assertEquals(400L, old.getPrice(),    "original order price remains 400"),
            () -> assertEquals(300L, result.getPrice(), "new cancellation order price = 400 - 100"),
            () -> assertEquals(OrderType.CANCELLATION, result.getOrderType(), "new order is CANCELLATION"),
            () -> verify(receiptRepository).save(any(Receipt.class))  // ensure we created a receipt
        );
    }



    @Test
    void createNewOrderForCancellation_whenReserved_doesNotCreateReceipt() throws ValidationException {
        // given
        Order old = new Order();
        old.setId(400L);
        old.setUser(user);
        old.setPrice(200L);
        old.setOrderDate(LocalDateTime.now().minusDays(1));
        old.setFirstName(user.getFirstName());
        old.setLastName(user.getLastName());
        old.setCountry(user.getCountry());
        old.setStreet(user.getStreet());
        old.setCity(user.getCity());
        old.setHouseNr(user.getHouseNr());
        old.setZipCode(user.getZipCode());
        old.setOrderType(OrderType.TICKET);

        when(orderRepository.getOrderById(400L)).thenReturn(old);
        doNothing().when(orderValidator).validateForCancellation(old);
        // make *all* findById(...) return the same 'old' so we never hit Optional.empty()
        when(orderRepository.findById(anyLong())).thenReturn(Optional.of(old));
        when(applicationUserRepository.findById(user.getId()))
            .thenReturn(Optional.of(user));
        // echo back saves
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        Order result = service.createNewOrderForCancellation(400L, 50L, PaymentStatus.RESERVED);

        // then
        // no receipt should be created
        verify(receiptRepository, never()).save(any());
        // the repository method to adjust the original order in the DB should be called
        verify(orderRepository).changePriceOfOrder(400L, 200L - 50L);
        // the returned "cancellation order" has price = oldPrice - changeInPrice
        assertEquals(150L, result.getPrice(),
            "new cancellation-order price should be oldPrice - changeInPrice");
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
