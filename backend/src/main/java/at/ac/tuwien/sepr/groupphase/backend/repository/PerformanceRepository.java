package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import jakarta.xml.bind.SchemaOutputResolver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Repository
public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    /**
     * Queries the performances that match the filters, and that have at least one seat available
     *
     * @param startDate lowerBound of date range
     * @param endDate upper bound of date range
     * @param maxPrice maximum price the user wants to pay
     * @param eventId event the performance is part of
     * @param venueId venue where event takes place
     * @return List of performances that match the filters AND have at least one seat still available
     */
    @Query("SELECT DISTINCT p FROM Performance p " +
        "JOIN p.venue v " +
        "JOIN p.event e " +
        "WHERE p.date BETWEEN :startDate AND :endDate " +
        "AND (:eventId IS NULL OR e.id = :eventId) " +
        "AND (:venueId IS NULL OR v.id = :venueId) " +
        "AND EXISTS (SELECT 1 FROM Seat s " +
        "           JOIN s.seatRow sr " +
        "           WHERE sr.performance = p " +
        "           AND s.seatCategory NOT IN (" +
        "               T(at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory).NOTVALID, " +
        "               T(at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory).RESERVED" +
        "           ) " +
        "           AND (:maxPrice IS NULL OR s.price <= :maxPrice))")
    List<Performance> getPerformancesByFilters(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("maxPrice") Long maxPrice,
        @Param("eventId") Long eventId,
        @Param("venueId") Long venueId
    );

    /**
     * Queries the lowest price of an available seat for an event
     *
     * @param performanceId id of the performance where the cheapest price should be determined
     * @return lowerst price available for this performance
     */
    @Query("SELECT MIN(s.price) " +
        "FROM Seat s " +
        "JOIN s.seatRow sr " +
        "WHERE sr.performance.id = :performanceId " +
        "AND s.seatCategory NOT IN (" +
        "   T(at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory).NOTVALID, " +
        "   T(at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory).RESERVED" +
        ")")
    Long findMinAvailableSeatPrice(@Param("performanceId") Long performanceId);
}

