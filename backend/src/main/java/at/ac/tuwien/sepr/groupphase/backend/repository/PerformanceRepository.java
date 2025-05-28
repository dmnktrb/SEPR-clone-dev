package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

import java.util.Collection;

@Repository
public interface PerformanceRepository extends JpaRepository<Performance, Long> {

    List<Performance> findByVenue_Id(Long venueId);

    List<Performance> findByVenue_IdIn(Collection<Long> venueId);

    /**
     * Query list of performances that fulfill given requirements and additionally still have seats left.
     *
     * @param startDate lower bound for the date
     * @param endDate   upper bound for the date
     * @param maxPrice  maximum price the user wants to pay
     * @param title     title of the corresponding event
     * @param hallId    id of the floorplan the performance is taking place at
     * @return all events that match filters
     */
    @Query
        ("SELECT p from Performance p "
        + "JOIN p.event e "
        + "JOIN p.venue v "
        + "WHERE (:startDate IS NULL OR p.startDate >= :startDate) "
        + "AND (:endDate IS NULL OR p.endDate <= :endDate) "
        + "AND (:title IS NULL OR e.name = :title) "
        + "AND (:hallId IS NULL OR p.floorplan.id = :hallId) "
        + "AND ("
        + "  ("
        + "    (SELECT COUNT(s) FROM Seat s WHERE s.floorplan = p.floorplan AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDARD) > "
        + "    (SELECT COUNT(t) FROM Ticket t WHERE t.performance = p AND t.seat.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDARD)"
        + "    AND (:maxPrice IS NULL OR p.standardPrice <= :maxPrice)"
        + "  ) OR "
        + "  ("
        + "    (SELECT COUNT(s) FROM Seat s WHERE s.floorplan = p.floorplan AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.VIP) > "
        + "    (SELECT COUNT(t) FROM Ticket t WHERE t.performance = p AND t.seat.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.VIP)"
        + "    AND (:maxPrice IS NULL OR p.vipPrice <= :maxPrice)"
        + "  ) OR "
        + "  ("
        + "    (SELECT COUNT(s) FROM Seat s WHERE s.floorplan = p.floorplan AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.ECONOMICAL) > "
        + "    (SELECT COUNT(t) FROM Ticket t WHERE t.performance = p AND t.seat.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.ECONOMICAL)"
        + "    AND (:maxPrice IS NULL OR p.economicalPrice <= :maxPrice)"
        + "  ) OR "
        + "  ("
        + "    (SELECT COUNT(s) FROM Seat s WHERE s.floorplan = p.floorplan AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDING) > "
        + "    (SELECT COUNT(t) FROM Ticket t WHERE t.performance = p AND t.seat.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDING)"
        + "    AND (:maxPrice IS NULL OR p.standingPrice <= :maxPrice)"
        + "  ) "
        + ") "
        + "ORDER BY p.startDate ASC"
    )
    List<Performance> findPerformancesByFilters(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("maxPrice") Long maxPrice,
        @Param("title") String title,
        @Param("hallId") Long hallId
    );

    /**
     * Query the minimum available seat price for a performance.
     *
     * @param performanceId id of the performance the lowest seat price should be determined
     * @return lowest seat price for this performance
     */
    @Query("SELECT MIN("
        + "  CASE s.seatCategory "
        + "    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDING THEN p.standingPrice "
        + "    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.ECONOMICAL THEN p.economicalPrice "
        + "    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDARD THEN p.standardPrice "
        + "    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.VIP THEN p.vipPrice "
        + "  END"
        + ") "
        + "FROM Seat s "
        + "JOIN Performance p ON s.floorplan = p.floorplan "
        + "WHERE p.id = :performanceId "
        + "AND NOT EXISTS ("
        + "  SELECT 1 FROM Ticket t "
        + "  WHERE t.seat = s AND t.performance = p"
        + ") "
        + "AND NOT EXISTS ("
        + "  SELECT 1 FROM SeatReservation sr "
        + "  WHERE sr.seat = s AND sr.performance = p "
        + "    AND sr.expiresAt > CURRENT_TIMESTAMP"
        + ")")
    Long findMinAvailableSeatPrice(@Param("performanceId") Long performanceId);


    /**
     * Query all performances.
     *
     * @return all performances
     */
    @Query("SELECT p FROM Performance p")
    List<Performance> findAllTestPerformances();

    List<Performance> findByEvent(Event event);

    List<Performance> findByStartDateBetween(LocalDateTime start, LocalDateTime end);

}
