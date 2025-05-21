package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.CancellationReceipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CancellationReceiptRepository extends JpaRepository<CancellationReceipt, Long> {


    @Query("SELECT r FROM Receipt r WHERE r.order.id = :orderId ORDER BY r.invoiceDate DESC LIMIT 1")
    Receipt getReceiptWithOrderId(@Param("orderId") Long orderId);

    @Query(value = """
        SELECT id
        FROM receipt_cancellation
        WHERE receipt_id = :invoiceId
        ORDER BY invoice_cancellation_date DESC
        LIMIT 1
        """, nativeQuery = true)
    Long findInvoiceCancellationIdByReceiptId(@Param("invoiceId") Long invoiceId);

    @Query(value = """
        SELECT invoice_cancellation_date
        FROM receipt_cancellation
        WHERE receipt_id = :receiptId
        ORDER BY invoice_cancellation_date DESC
        LIMIT 1
        """, nativeQuery = true)
    LocalDateTime findLatestCancellationDateByReceiptId(@Param("receiptId") Long receiptId);

    @Modifying
    @Query("""
        DELETE FROM CancellationReceipt cr
        WHERE cr.invoiceCancellationDate < :cutoffDate
        AND cr.invoiceCancellationDate < (
            SELECT MAX(cr2.invoiceCancellationDate) FROM CancellationReceipt cr2 WHERE cr2.receipt = cr.receipt
        )
        """)
    void deleteOldCancellationReceiptsExceptLatest(@Param("cutoffDate") LocalDateTime cutoffDate);


    @Modifying
    @Query("DELETE FROM CancellationReceipt cr WHERE cr.receipt.id IN :receiptIds")
    void deleteCancellationReceiptsByReceiptIds(@Param("receiptIds") List<Long> receiptIds);
}
