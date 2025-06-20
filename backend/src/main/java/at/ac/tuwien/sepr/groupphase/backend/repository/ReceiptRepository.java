package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {

    List<Receipt> findReceiptByUserId(Long id);

    @Query("""
            SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto(
                t.id,
                s.seatCategory,
                s.colNr,
                s.rowNr,
                t.price
            )
            FROM Ticket t
            JOIN t.seat s
            WHERE t.order.id = :orderId
            """)
    List<TicketDto> findTicketDtosByOrderId(@Param("orderId") Long orderId);


    @Query("""
            SELECT
                r.id AS invoiceId,
                o.id AS orderId,
                u.id AS customerId,
                CONCAT(o.firstName, ' ', o.lastName) AS customerName,
                u.email AS customerEmail,
                o.country AS customerCountry,
                o.street AS customerStreet,
                o.houseNr AS customerHouseNumber,
                o.city AS customerCity,
                e.name AS eventName,
                v.name AS venueEvent,
                MIN(p.startDate) AS performanceDate,
                r.invoiceDate AS invoiceDate,
                o.orderDate AS orderDate,
                o.price AS totalPrice,
                MAX(t.paymentStatus) AS paymentStatusEnum
            FROM Ticket t
            JOIN t.order o
            JOIN o.user u
            JOIN t.performance p
            JOIN p.event e
            JOIN p.venue v
            JOIN Receipt r ON r.order.id = o.id
            WHERE o.id = :orderId
            GROUP BY
                r.id, u.id, u.firstName, u.lastName, u.email, u.country, u.street, u.houseNr, u.city,
                e.name, v.name, o.orderDate, o.price
            order by r.invoiceDate DESC
            Limit 1
        """)
    InvoiceProjection findInvoiceByOrderId(@Param("orderId") Long orderId);


    @Query("""
        SELECT
            r.id AS invoiceId,
            o.id AS orderId,
            u.id AS customerId,
            CONCAT(u.firstName, ' ', u.lastName) AS customerName,
            u.email AS customerEmail,
            o.country AS customerCountry,
            o.street AS customerStreet,
            o.houseNr AS customerHouseNumber,
            o.city AS customerCity,
            NULL AS eventName,
            NULL AS venueEvent,
            NULL AS performanceDate,
            r.invoiceDate AS invoiceDate,
            o.orderDate AS orderDate,
            o.price AS totalPrice,
            null
        FROM Order o
        JOIN o.user u
        LEFT JOIN Receipt r ON r.order.id = o.id
        WHERE o.id = :orderId
        GROUP BY
            r.id, r.invoiceDate, o.id, u.id, u.firstName, u.lastName, u.email,
            o.country, o.street, o.houseNr, o.city, o.orderDate, o.price
        ORDER BY r.invoiceDate DESC
            limit 1
        """)
    InvoiceProjection findInvoiceMerchByOrderId(@Param("orderId") Long orderId);


    @Query("SELECT o FROM Order o WHERE o.id = :orderId")
    Order getOrderByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT o.user FROM Order o WHERE o.id = :orderId")
    ApplicationUser findUserByOrderId(@Param("orderId") Long orderId);

    @Modifying(clearAutomatically = true)
    @Query("""
        DELETE FROM Receipt r
        WHERE r.invoiceDate < :cutoffDate
        AND NOT EXISTS (
            SELECT 1 FROM CancellationReceipt cr WHERE cr.receipt.id = r.id
        )
        """)
    void deleteReceiptsOlderThanWithoutCancellation(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("""
        SELECT r.id FROM Receipt r
        WHERE EXISTS (SELECT 1 FROM CancellationReceipt cr WHERE cr.receipt = r)
        AND (SELECT MAX(cr.invoiceCancellationDate) FROM CancellationReceipt cr WHERE cr.receipt = r) < :cutoffDate
        """)
    List<Long> findReceiptIdsWithLatestCancellationOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Modifying
    @Query("DELETE FROM Receipt r WHERE r.id IN :receiptIds")
    int deleteReceiptsByIds(@Param("receiptIds") List<Long> receiptIds);

    @Query("SELECT r FROM Receipt r WHERE r.order.id = :orderId ORDER BY r.invoiceDate ASC")
    List<Receipt> findByOrderId(@Param("orderId") Long orderId);

    @Query(value = """
            SELECT mp.*
            FROM merch_product_orders mpo
            JOIN merch_product mp ON mpo.merch_product_id = mp.id
            WHERE mpo.order_id = :orderId
        """, nativeQuery = true)
    List<MerchProduct> findMerchProductsByOrderId(@Param("orderId") Long orderId);




}
