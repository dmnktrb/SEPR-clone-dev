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
    @Query("SELECT DISTINCT p FROM Performance p " +
        "JOIN p.venue v " +
        "JOIN p.event e " +
        "WHERE p.date BETWEEN :startDate AND :endDate " +
        "AND e.id = :eventId " +
        "AND v.id = :venueId " +
        "AND (SELECT MIN(s.price) FROM Seat s " +
        "WHERE s.seatCategory NOT IN (" +
        "at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.NOTVALID, " +
        "at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory.RESERVED)) " +
        "BETWEEN 0 AND :maxPrice")
    List<Performance> getPerformancesByFilters(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("maxPrice") Long maxPrice,
        @Param("eventId") Long eventId,
        @Param("venueId") Long venueId
    );

    @Query("SELECT MIN(s.price) " +
        "FROM SeatRow s " +
        "WHERE s.performance.id = :performanceId " +
        "AND s.seatCategory NOT IN (" +
        "   T(at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory).NOTVALID, " +
        "   T(at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory).RESERVED" +
        ")")
    Optional<Long> findMinAvailableSeatPrice(@Param("performanceId") Long performanceId);
}

