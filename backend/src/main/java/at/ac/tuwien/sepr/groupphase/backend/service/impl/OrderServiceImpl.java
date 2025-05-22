package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.OrderValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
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
    private final TicketRepository ticketRepository;
    private final OrderValidator orderValidator;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, TicketRepository ticketRepository, OrderValidator orderValidator) {
        this.orderRepository = orderRepository;
        this.ticketRepository = ticketRepository;
        this.orderValidator = orderValidator;
    }

    @Override
    @Transactional
    public void changeWholeOrderToCancelled(Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
        ticketRepository.changeToCancelledBasedOnOrderId(orderId);
        List<Order> ordersToChangeToCancled = orderRepository.findAllBasedOnId(orderId);
        for (Order order : ordersToChangeToCancled) {
            order.setOrderType(OrderType.CANCELLATION);
        }
        orderRepository.saveAll(ordersToChangeToCancled);
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) throws ValidationException {
        LOGGER.info("DELETE /api/v1/orders/{id}");
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(orderId));
        orderRepository.deleteById(orderId);
    }

    @Override
    public Order createNewOrderForCancellation(Long oldOrderId, Long changeInPrice) throws ValidationException {
        this.orderValidator.validateForCancellation(this.orderRepository.getOrderById(oldOrderId));
        Optional<Order> oldOrder = this.orderRepository.findById(oldOrderId);
        Order cancelledOrder = new Order();
        cancelledOrder.setOrderType(OrderType.CANCELLATION);
        cancelledOrder.setOrderDate(oldOrder.get().getOrderDate());
        cancelledOrder.setPrice(oldOrder.get().getPrice() - changeInPrice);
        cancelledOrder.setUser(oldOrder.get().getUser());
        orderRepository.save(cancelledOrder);
        orderRepository.changePriceOfOrder(oldOrderId, (long) (orderRepository.getOrderById(oldOrderId).getPrice() - changeInPrice));
        return cancelledOrder;
    }
}

