package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.CancellationReceipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CancellationReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.CancellationReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.OrderValidator;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.OrderValidator;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final TicketService ticketService;
    private final PerformanceService performanceService;
    private final TicketRepository ticketRepository;
    private final OrderValidator orderValidator;
    private final ReceiptRepository receiptRepository;
    private final CancellationReceiptRepository cancellationReceiptRepository;
    private final ApplicationUserRepository applicationUserRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, TicketService ticketService, PerformanceService performanceService) {
    public OrderServiceImpl(
        OrderRepository orderRepository,
        TicketRepository ticketRepository,
        ApplicationUserRepository applicationUserRepository,
        OrderValidator orderValidator,
        CancellationReceiptRepository cancellationReceiptRepository,
        ReceiptRepository receiptRepository) {
        this.orderRepository = orderRepository;
        this.ticketService = ticketService;
        this.performanceService = performanceService;
        this.ticketRepository = ticketRepository;
        this.orderValidator = orderValidator;
        this.receiptRepository = receiptRepository;
        this.cancellationReceiptRepository = cancellationReceiptRepository;
        this.applicationUserRepository = applicationUserRepository;
    }

    @Override
    @Transactional
    public void changeWholeOrderToCancelled(Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
        PaymentStatus paymentStatus = ticketRepository.getPaymentStatusesByOrderId(orderId).getFirst();
        ticketRepository.changeToCancelledBasedOnOrderId(orderId);
        List<Order> ordersToChangeToCancled = orderRepository.findAllBasedOnId(orderId);
        for (Order order : ordersToChangeToCancled) {
            order.setOrderType(OrderType.CANCELLATION);
        }
        if (paymentStatus == PaymentStatus.PAYED) {
            orderRepository.saveAll(ordersToChangeToCancled);
            Receipt receipt;
            if (receiptRepository.findByOrderId(orderId) == null) {
                receipt = new Receipt();
                receipt.setReceiptDate(LocalDateTime.now());
                receipt.setOrder(orderRepository.findById(orderId).get());
                receipt.setUser(orderRepository.findById(orderId).get().getUser());
                receipt.setOrderType(OrderType.TICKET);
                receiptRepository.save(receipt);
            } else {
                receipt = receiptRepository.findByOrderId(orderId);
            }
            CancellationReceipt cancellationReceipt = new CancellationReceipt();
            cancellationReceipt.setReceipt(receipt);
            cancellationReceipt.setInvoiceCancellationDate(LocalDateTime.now());
            cancellationReceiptRepository.save(cancellationReceipt);
        } else {
            ticketRepository.deleteAllTicketsByOrderId(orderId);
            orderRepository.delete(ordersToChangeToCancled.getFirst());
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
        orderRepository.deleteOrder(orderId);
    }

    @Override
    @Transactional
    public void changeWholeOrderToCancelled(Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
        PaymentStatus paymentStatus = ticketRepository.getPaymentStatusesByOrderId(orderId).getFirst();
        ticketRepository.changeToCancelledBasedOnOrderId(orderId);
        List<Order> ordersToChangeToCancled = orderRepository.findAllBasedOnId(orderId);
        for (Order order : ordersToChangeToCancled) {
            order.setOrderType(OrderType.CANCELLATION);
        }
        if (paymentStatus == PaymentStatus.PAYED) {
            orderRepository.saveAll(ordersToChangeToCancled);
            Receipt receipt;
            if (receiptRepository.findByOrderId(orderId) == null) {
                receipt = new Receipt();
                receipt.setReceiptDate(LocalDateTime.now());
                receipt.setOrder(orderRepository.findById(orderId).get());
                receipt.setUser(orderRepository.findById(orderId).get().getUser());
                receipt.setOrderType(OrderType.TICKET);
                receiptRepository.save(receipt);
            } else {
                receipt = receiptRepository.findByOrderId(orderId);
            }
            CancellationReceipt cancellationReceipt = new CancellationReceipt();
            cancellationReceipt.setReceipt(receipt);
            cancellationReceipt.setInvoiceCancellationDate(LocalDateTime.now());
            cancellationReceiptRepository.save(cancellationReceipt);
        } else {
            ticketRepository.deleteAllTicketsByOrderId(orderId);
            orderRepository.delete(ordersToChangeToCancled.getFirst());
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
        orderRepository.deleteOrder(orderId);
    }

    @Override
    public Order createNewOrderForCancellation(Long oldOrderId, Long changeInPrice, PaymentStatus paymentStatus) throws ValidationException {
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(oldOrderId));
        Optional<Order> oldOrderOpt = this.orderRepository.findById(oldOrderId);

        Order oldOrder = oldOrderOpt.get();
        long newOldPrice = (long) (oldOrder.getPrice() - changeInPrice);
        oldOrder.setPrice(newOldPrice);

        Order cancelledOrder = new Order();
        cancelledOrder.setOrderType(OrderType.CANCELLATION);
        cancelledOrder.setOrderDate(oldOrder.getOrderDate());
        cancelledOrder.setPrice(changeInPrice);
        ApplicationUser managedUser = applicationUserRepository.findById(oldOrder.getUser().getId())
            .orElseThrow(() -> new NullPointerException("User not found"));
        cancelledOrder.setUser(managedUser);

        orderRepository.save(oldOrder);
        orderRepository.save(cancelledOrder);

        if (paymentStatus == PaymentStatus.PAYED) {
            Receipt receipt = new Receipt();
            receipt.setReceiptDate(LocalDateTime.now());
            receipt.setOrder(cancelledOrder);
            receipt.setUser(cancelledOrder.getUser());
            receipt.setOrderType(OrderType.TICKET);
            receiptRepository.save(receipt);
        }

        return cancelledOrder;
    }

    @Override
    public Order getOrderById(Long orderId) {
        return this.orderRepository.getOrderById(orderId);
    }

    @Override
    public void saveOrder(Order order) {
        this.orderRepository.save(order);
    }

    @Override
    public void validateOrder(Long orderId) throws ValidationException {
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
    }
}
    @Override
    public Order createNewOrderForCancellation(Long oldOrderId, Long changeInPrice, PaymentStatus paymentStatus) throws ValidationException {
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(oldOrderId));
        Optional<Order> oldOrderOpt = this.orderRepository.findById(oldOrderId);

        Order oldOrder = oldOrderOpt.get();
        long newOldPrice = (long) (oldOrder.getPrice() - changeInPrice);
        oldOrder.setPrice(newOldPrice);

        Order cancelledOrder = new Order();
        cancelledOrder.setOrderType(OrderType.CANCELLATION);
        cancelledOrder.setOrderDate(oldOrder.getOrderDate());
        cancelledOrder.setPrice(changeInPrice);
        ApplicationUser managedUser = applicationUserRepository.findById(oldOrder.getUser().getId())
            .orElseThrow(() -> new NullPointerException("User not found"));
        cancelledOrder.setUser(managedUser);

        orderRepository.save(oldOrder);
        orderRepository.save(cancelledOrder);

        if (paymentStatus == PaymentStatus.PAYED) {
            Receipt receipt = new Receipt();
            receipt.setReceiptDate(LocalDateTime.now());
            receipt.setOrder(cancelledOrder);
            receipt.setUser(cancelledOrder.getUser());
            receipt.setOrderType(OrderType.TICKET);
            receiptRepository.save(receipt);
        }

        return cancelledOrder;
    }

    @Override
    public Order getOrderById(Long orderId) {
        return this.orderRepository.getOrderById(orderId);
    }

    @Override
    public void saveOrder(Order order) {
        this.orderRepository.save(order);
    }

    @Override
    public void validateOrder(Long orderId) throws ValidationException {
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
    }

    @Override
    public void deleteAll() {
        this.orderRepository.deleteAll();
    }
}


