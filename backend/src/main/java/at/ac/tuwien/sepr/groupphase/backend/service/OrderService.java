package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderService {


    /**
     * Changes an entire order and all associated tickets to "cancelled".
     *
     * @param orderId the id of the order being cancelled.
     */
    void changeWholeOrderToCancelled(Long orderId) throws ValidationException;

    /**
     * Deletes an order.
     *
     * @param orderId the id of the order being deleted.
     */
    void deleteOrder(Long orderId) throws ValidationException;

    /**
     * Creates a new Order for the partial cancellation of another order.
     *
     * @param oldOrderId the id of the old order.
     * @param changeInPrice the change in price between the old and new order.
     * @return the new Order containing the cancellation.
     */
    Order createNewOrderForCancellation(Long oldOrderId, Long changeInPrice, PaymentStatus paymentStatus) throws ValidationException;

    Order getOrderById(Long orderId) throws ValidationException;

    void saveOrder(Order order) throws ValidationException;

    void validateOrder(Long orderId) throws ValidationException;

    void deleteAll();
}
