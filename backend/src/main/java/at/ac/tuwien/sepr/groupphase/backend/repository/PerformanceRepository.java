package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import java.util.Collection;
import java.util.List;

@Repository
public interface PerformanceRepository extends JpaRepository<Performance, Long> {

    List<Performance> findByVenue_Id(Long venueId);

    List<Performance> findByVenue_IdIn(Collection<Long> venueId);

    /**
     * Query List of performances that match some filters.
     *
     * @param startDate lower bound for the date
     * @param endDate   upper bound for the date
     * @param maxPrice  maximum price the user wants to pay
     * @param eventId   id of the event the performance should be part of
     * @param venueId   id of the venue the performance should take place at
     * @return all events that match filters
     */
    @Query("SELECT DISTINCT p FROM Performance p "
        + "JOIN p.event e "
        + "JOIN p.venue v "
        + "WHERE (:startDate IS NULL OR p.startDate >= :startDate) "
        + "AND (:endDate IS NULL OR p.endDate <= :endDate) "
        + "AND (:eventId IS NULL OR e.id = :eventId) "
        + "AND (:venueId IS NULL OR v.id = :venueId) "
        + "AND (EXISTS (SELECT 1 FROM Seat s "
        + "            JOIN v.seats vs WHERE s = vs "
        + "            AND NOT EXISTS (SELECT 1 FROM Ticket t "
        + "                           WHERE t.seat = s "
        + "                           AND t.performance = p) "
        + "            AND NOT EXISTS (SELECT 1 FROM SeatReservation sr "
        + "                           WHERE sr.seat = s "
        + "                           AND sr.performance = p "
        + "                           AND sr.expiresAt > CURRENT_TIMESTAMP) "
        + "            AND (:maxPrice IS NULL OR "
        + "                (CASE s.seatCategory "
        + "                    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.ECONOMICAL THEN p.economicalPrice "
        + "                    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDARD THEN p.standardPrice "
        + "                    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.VIP THEN p.vipPrice "
        + "                    WHEN at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDING THEN p.standingPrice "
        + "                    ELSE 0 END) <= :maxPrice)"
        + "))")
    List<Performance> findPerformancesByFilters(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("maxPrice") Long maxPrice,
        @Param("eventId") Long eventId,
        @Param("venueId") Long venueId
    );

    /**
     * Query the minimum available seat price for a performance.
     *
     * @param performanceId id of the performance the lowest seat price should be determined
     * @return lowest seat price for this performance
     */
    @Query("SELECT MIN("
        + "  CASE "
        + "    WHEN EXISTS ("
        + "      SELECT 1 FROM Seat s "
        + "      WHERE s.venue = p.venue AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDING "
        + "        AND NOT EXISTS (SELECT 1 FROM Ticket t WHERE t.seat = s AND t.performance = p) "
        + "        AND NOT EXISTS (SELECT 1 FROM SeatReservation sr WHERE sr.seat = s AND sr.performance = p AND sr.expiresAt > CURRENT_TIMESTAMP)"
        + "    ) THEN p.standingPrice "
        + "    WHEN EXISTS ("
        + "      SELECT 1 FROM Seat s "
        + "      WHERE s.venue = p.venue AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.STANDARD "
        + "        AND NOT EXISTS (SELECT 1 FROM Ticket t WHERE t.seat = s AND t.performance = p) "
        + "        AND NOT EXISTS (SELECT 1 FROM SeatReservation sr WHERE sr.seat = s AND sr.performance = p AND sr.expiresAt > CURRENT_TIMESTAMP)"
        + "    ) THEN p.standardPrice "
        + "    WHEN EXISTS ("
        + "      SELECT 1 FROM Seat s "
        + "      WHERE s.venue = p.venue AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.ECONOMICAL "
        + "        AND NOT EXISTS (SELECT 1 FROM Ticket t WHERE t.seat = s AND t.performance = p) "
        + "        AND NOT EXISTS (SELECT 1 FROM SeatReservation sr WHERE sr.seat = s AND sr.performance = p AND sr.expiresAt > CURRENT_TIMESTAMP)"
        + "    ) THEN p.economicalPrice "
        + "    WHEN EXISTS ("
        + "      SELECT 1 FROM Seat s "
        + "      WHERE s.venue = p.venue AND s.seatCategory = at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.VIP "
        + "        AND NOT EXISTS (SELECT 1 FROM Ticket t WHERE t.seat = s AND t.performance = p) "
        + "        AND NOT EXISTS (SELECT 1 FROM SeatReservation sr WHERE sr.seat = s AND sr.performance = p AND sr.expiresAt > CURRENT_TIMESTAMP)"
        + "    ) THEN p.vipPrice "
        + "    ELSE 0 "
        + "  END"
        + ") FROM Performance p WHERE p.id = :performanceId")
    Long findMinAvailableSeatPrice(@Param("performanceId") Long performanceId);


    /**
     * Query all performances.
     *
     * @return all performances
     */
    @Query("SELECT p FROM Performance p")
    List<Performance> findAllTestPerformances();

}
