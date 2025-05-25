package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    @Transactional
    @Modifying
    @Query("DELETE FROM Seat s WHERE s.id < 0 ")
    void deleteTestData();

    @Query("SELECT s from Seat s")
    List<Seat> findAll();

    /**
     * Gets a Seat for a ticket matched with the tickets performance ids and the given seat row / column.
     *
     * @param performanceId the id of the performance we want the seat from
     * @param rowNr the row nr the wanted seat is in
     * @param colNr the col nr the wanted seat is in
     * @return a fitting seat
     */
    @Query("SELECT s FROM Seat s "
        + "WHERE s.floorplan = (SELECT p.floorplan FROM Performance p WHERE p.id = :performanceId) "
        + "AND s.rowNr = :rowNr AND s.colNr = :colNr")
    Seat findByPerformanceIdAndCoordinates(
        @Param("performanceId") Long performanceId,
        @Param("rowNr") int rowNr,
        @Param("colNr") int colNr);


    /**
     * Gets the nr of rows of a floorplan.
     *
     * @param floorplanId the id of the floorplan the seats should correspond to
     * @return the number of rows of the floorplan
     */
    @Query("SELECT MAX(s.rowNr) FROM Seat s WHERE s.floorplan.id = :floorplanId")
    Integer findMaxRowNrByFloorplanId(@Param("floorplanId") Long floorplanId);

    /**
     * Gets the nr of cols of a floorplan.
     *
     * @param floorplanId the id of the floorplan the seats should correspond to
     * @return the number of cols of the floorplan
     */
    @Query("SELECT MAX(s.colNr) FROM Seat s WHERE s.floorplan.id = :floorplanId")
    Integer findMaxColNrByFloorplanId(@Param("floorplanId") Long floorplanId);
}
