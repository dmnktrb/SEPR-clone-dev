package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


import java.util.List;

public interface EventRepository extends JpaRepository<ApplicationUser, Long> {

    @Query(value = """
                SELECT
                    e.id AS id,
                    e.name AS name,
                    e.artist AS artist,
                    e.category AS category,
                    e.description AS description,
                    e.image AS image,
                    SUM(p.sale_figures) AS totalSales
                FROM event e
                JOIN performance p ON e.id = p.event_id
                WHERE TO_CHAR(p.date, 'MM') = :month
                GROUP BY e.id, e.name, e.artist, e.category, e.description, e.image
                ORDER BY totalSales DESC
                LIMIT 10
                """, nativeQuery = true)
    List<Event> findTop10ByMonthOrderBySalesDesc(@Param("month") String month);


    @Query(value = """
                SELECT
                    e.id AS id,
                    e.name AS name,
                    e.artist AS artist,
                    e.category AS category,
                    e.description AS description,
                    e.image AS image,
                    SUM(p.sale_figures) AS totalSales
                FROM event e
                JOIN performance p ON e.id = p.event_id
                WHERE TO_CHAR(p.date, 'MM') = :month AND e.category = 'CONCERT'
                GROUP BY e.id, e.name, e.artist, e.category, e.description, e.image
                ORDER BY totalSales DESC
                LIMIT 10
                """, nativeQuery = true)
    List<Event> findTop10ByMonthAndCategoryConcertOrderBySalesDesc(@Param("month") String month);


    @Query(value = """
                SELECT
                    e.id AS id,
                    e.name AS name,
                    e.artist AS artist,
                    e.category AS category,
                    e.description AS description,
                    e.image AS image,
                    SUM(p.sale_figures) AS totalSales
                FROM event e
                JOIN performance p ON e.id = p.event_id
                WHERE TO_CHAR(p.date, 'MM') = :month AND e.category = 'THEATER'
                GROUP BY e.id, e.name, e.artist, e.category, e.description, e.image
                ORDER BY totalSales DESC
                LIMIT 10
                """, nativeQuery = true)
    List<Event> findTop10ByMonthAndCategoryTheaterOrderBySalesDesc(@Param("month") String month);


    @Query(value = """
                SELECT
                    e.id AS id,
                    e.name AS name,
                    e.artist AS artist,
                    e.category AS category,
                    e.description AS description,
                    e.image AS image,
                    SUM(p.sale_figures) AS totalSales
                FROM event e
                JOIN performance p ON e.id = p.event_id
                WHERE TO_CHAR(p.date, 'MM') = :month AND e.category = 'OPERA'
                GROUP BY e.id, e.name, e.artist, e.category, e.description, e.image
                ORDER BY totalSales DESC
                LIMIT 10
                """, nativeQuery = true)
    List<Event> findTop10ByMonthAndCategoryOperaOrderBySalesDesc(@Param("month") String month);


    @Query(value = """
                SELECT
                    e.id AS id,
                    e.name AS name,
                    e.artist AS artist,
                    e.category AS category,
                    e.description AS description,
                    e.image AS image,
                    SUM(p.sale_figures) AS totalSales
                FROM event e
                JOIN performance p ON e.id = p.event_id
                WHERE TO_CHAR(p.date, 'MM') = :month AND e.category = 'FESTIVAL'
                GROUP BY e.id, e.name, e.artist, e.category, e.description, e.image
                ORDER BY totalSales DESC
                LIMIT 10
                """, nativeQuery = true)
    List<Event> findTop10ByMonthAndCategoryFestivalOrderBySalesDesc(@Param("month") String month);



    @Query("SELECT COALESCE(SUM(p.saleFigures), 0) FROM Performance p WHERE p.event.id = :eventId AND TO_CHAR(p.date, 'MM') = :month")
    Long getTotalSaleFigures(@Param("eventId") Long eventId, @Param("month") String month);

    /**
     * Query all events with event name ascending.
     *
     * @return List of all events ordered by event name
     */
    List<Event> findAllByOrderByNameAsc();

    /**
     * Query all test events.
     */
    @Query("SELECT e FROM Event e")
    List<Event> findAllTestEvents();

    @Transactional
    @Modifying
    @Query("DELETE FROM Event e WHERE e.id < 0 ")
    void deleteTestData();

    List<Event> findByArtists_Id(Long artistId);

    /*
    @Query("SELECT e FROM Event e WHERE "
        + "(:name IS NULL OR :name = '' OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND "
        + "(:description IS NULL OR :description = '' OR LOWER(e.description) LIKE LOWER(CONCAT('%', :description, '%'))) AND "
        + "((:minTime IS NULL AND :maxTime IS NULL) OR EXISTS ("
        + "  SELECT 1 FROM Performance p WHERE p.event = e AND "
        + "  (:minTime IS NULL OR (p.endDate - p.startDate) * 24 * 60 >= :minTime) AND "
        + "  (:maxTime IS NULL OR (p.endDate - p.startDate) * 24 * 60 <= :maxTime)"
        + "))")
    List<Event> findByAttributes(int maxTime, int minTime, String name, String description);
    */


}
