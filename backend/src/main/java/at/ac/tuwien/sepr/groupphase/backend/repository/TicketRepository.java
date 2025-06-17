package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderEnddate;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findTicketsByUserId(Long id);

    @Modifying
    @Query("UPDATE Ticket t SET t.paymentStatus = :newStatus "
        + "WHERE t.performance.startDate BETWEEN :start AND :end "
        + "AND t.paymentStatus IN :oldStatuses")
    int bulkUpdateStatusForPerformancesBetween(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end,
        @Param("newStatus") PaymentStatus newStatus,
        @Param("oldStatuses") List<PaymentStatus> oldStatuses);

    @Query("""
        SELECT DISTINCT t.order.id FROM Ticket t
        JOIN t.user u
        WHERE u.email          = :email
          AND t.paymentStatus  = :category
        """)
    List<Long> findOrderIdsByUserEmailAndTicketStatus(
        @Param("email") String email,
        @Param("category") PaymentStatus category
    );

    @Query("""
            SELECT t.order.id AS orderId, e.endDate AS endDate
            FROM Ticket t
            JOIN t.user u
            JOIN t.performance e
            JOIN e.event k
            WHERE u.email = :email
              AND (:input IS NULL OR LOWER(REPLACE(k.name, ' ', '')) LIKE LOWER(CONCAT('%', REPLACE(:input, ' ', ''), '%')))
              AND NOT (
                t.paymentStatus = 'RESERVED' AND e.startDate <= :nowPlus30
              )
            ORDER BY e.startDate ASC
            """)
    List<OrderEnddate> findOrderIdsByUserEmailAndOptionalInput(
        @Param("email") String email,
        @Param("input") String input,
        @Param("nowPlus30") LocalDateTime nowPlus30
    );

    @Query("SELECT t.paymentStatus FROM Ticket t WHERE t.id = :ticketId")
    PaymentStatus getPaymentStatusOfTicketWithId(@Param("ticketId") Long ticketId);

    @Query("SELECT o.price FROM Order o WHERE o.id = :orderId")
    BigDecimal findTotalPriceByOrderId(@Param("orderId") Long orderId);

    @Query("""
            SELECT e.name
            FROM Ticket t
            JOIN t.performance p
            JOIN p.event e
            WHERE t.id = :ticketId
            """)
    String findEventNameByTicketId(@Param("ticketId") Long ticketId);

    List<Ticket> findByPerformanceIdAndPaymentStatusIn(Long performanceId, List<PaymentStatus> statuses);

    List<Ticket> findByPerformanceIdAndPaymentStatusAndUserNotNull(Long performanceId, PaymentStatus status);

    @Query("""
        SELECT t
        FROM Ticket t
        JOIN t.seat s
        WHERE s.rowNr = :rowNr
          AND s.colNr = :colNr
          AND t.performance.id = :performanceId
        """)
    List<Ticket> findBySeatPositionAndPerformance(@Param("rowNr") int rowNr,
                                                  @Param("colNr") int colNr,
                                                  @Param("performanceId") Long performanceI);

    @Query("""
        SELECT p.startDate
        FROM Ticket t
        JOIN t.performance p
        WHERE t.id = :ticketId
        """)
    LocalDateTime findPerformanceDateByTicketId(@Param("ticketId") Long ticketId);

    @Query("""
        SELECT COUNT(t)
        FROM Ticket t
        WHERE t.performance.id = :performanceId
          AND t.user.id = :userId
          AND t.paymentStatus = :status
        """)
    long countTicketsByUserAndPerformanceAndStatus(
        @Param("performanceId") Long performanceId,
        @Param("userId") Long userId,
        @Param("status") PaymentStatus status
    );

    @Modifying
    @Query("UPDATE Ticket t SET t.paymentStatus = at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus.CANCELLED WHERE t.order.id = :orderId")
    void changeToCancelledBasedOnOrderId(@Param("orderId") Long orderId);

    @Modifying
    @Query("UPDATE Ticket t SET t.paymentStatus = at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus.CANCELLED WHERE t.order.id = :orderId AND t.id = :ticketId ")
    void changeCancelledBasedOnOrderAndTicketId(@Param("orderId") Long orderId, @Param("ticketId") Long ticketId);

    @Modifying
    @Query("UPDATE Ticket t SET t.order = :order WHERE t.id = :ticketId")
    void changeOrderIdToCancellationOrderId(@Param("order") Order order, @Param("ticketId") Long ticketId);

    @Query("SELECT t FROM Ticket t WHERE t.id = :id")
    Ticket getTicketById(@Param("id") Long id);

    @Query("SELECT t FROM Ticket t WHERE t.uuid = :ticketUuidForData")
    Ticket findTicketByUuid(@Param("ticketUuidForData") UUID ticketUuidForData);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.order.id = :orderId")
    long countTicketsByOrderId(@Param("orderId") Long orderId);

    @Query("""
        SELECT t.paymentStatus
        FROM Ticket t
        WHERE t.order.id = :orderId
        """)
    List<PaymentStatus> getPaymentStatusesByOrderId(@Param("orderId") Long orderId);

    @Modifying
    @Query("DELETE FROM Ticket t WHERE t.order.id = :orderId")
    void deleteAllTicketsByOrderId(@Param("orderId") Long orderId);

    List<Ticket> order(Order order);

    @Query("SELECT t FROM Ticket t WHERE t.order.id = :orderId")
    List<Ticket> getAllTicketsMatchingOrderId(@Param("orderId") Long orderId);

    @Query("SELECT t.uuid FROM Ticket t WHERE t.order.id = :orderId")
    List<UUID> getUuidsByTicketId(@Param("orderId") Long orderId);

    @Query("SELECT t.order FROM Ticket t WHERE t.id = :ticketId")
    Order getOrderByTicketId(@Param("ticketId") Long ticketId);

    @Query("""
        SELECT t.order.id AS orderId, p.endDate AS endDate
        FROM Ticket t
        JOIN t.user u
        JOIN t.performance p
        JOIN p.event e
        WHERE u.email = :email
          AND t.paymentStatus = :category
          AND (
            :input IS NULL OR :input = '' OR
            LOWER(e.name) LIKE LOWER(CONCAT('%', :input, '%'))
          )
          AND NOT (
            t.paymentStatus = 'RESERVED' AND p.startDate <= :nowPlus30
          )
        ORDER BY e.startDate ASC
        """)
    List<OrderEnddate> findOrderIdsByUserEmailCategoryAndEventTitle(
        @Param("email") String email,
        @Param("category") PaymentStatus category,
        @Param("input") String input,
        @Param("nowPlus30") LocalDateTime nowPlus30
    );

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
        JOIN t.performance u
        WHERE t.order.id = :orderId
        ORDER BY u.endDate ASC
        """)
    List<TicketDto> findTicketDtosByOrderId(@Param("orderId") Long orderId);
}