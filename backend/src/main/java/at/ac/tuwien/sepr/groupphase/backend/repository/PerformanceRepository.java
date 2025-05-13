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

@Repository
public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    /**
     * Query List of performances that match some filters.
     *
     * @param startDate lower bound for the date
     * @param endDate upper bound for the date
     * @param maxPrice maximum price the user wants to pay
     * @param eventId id of the event the performance should be part of
     * @param venueId id of the venue the performance should take place at
     * @return all events that match filters
     */
    @Query("SELECT DISTINCT p FROM Performance p "
        + "JOIN p.venue v "
        + "JOIN p.event e "
        + "WHERE (:startDate IS NULL OR p.date >= :startDate) "
        + "AND (:endDate IS NULL OR p.date <= :endDate) "
        + "AND (:eventId IS NULL OR e.id = :eventId) "
        + "AND (:venueId IS NULL OR v.id = :venueId) "
        + "AND EXISTS (SELECT 1 FROM Seat s "
        + "           WHERE s.performance = p "
        + "           AND s.seatCategory NOT IN ("
        + "               at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.NOTVALID, "
        + "               at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.RESERVED"
        + "           ) "
        + "           AND (:maxPrice IS NULL OR s.price <= :maxPrice))")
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
    @Query("SELECT MIN(s.price) "
        + "FROM Seat s "
        + "WHERE s.performance.id = :performanceId "
        + "AND s.seatCategory NOT IN ("
        + "   at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.NOTVALID, "
        + "   at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.RESERVED"
        + ")")
    Long findMinAvailableSeatPrice(@Param("performanceId") Long performanceId);

    /**
     * Query all performances.
     *
     * @return all performances
     */
    @Query("SELECT p FROM Performance p ORDER BY p.id")
    List<Performance> findAllPerformances();

    @Transactional
    @Modifying
    @Query("DELETE FROM Performance p WHERE p.id < 0 ")
    void deleteTestData();
}