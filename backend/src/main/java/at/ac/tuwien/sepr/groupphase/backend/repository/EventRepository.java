package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import org.springframework.data.jpa.repository.Modifying;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query(value = """
                    SELECT
                        e.id,
                        e.name,
                        e.description,
                        e.image,
                        e.venue,
                        e.stage_name,
                        e.category,
                        e.start_date,
                        e.end_date,
                        SUM(p.sale_figures) AS totalSales
                    FROM event e
                    JOIN performance p ON e.id = p.event_id
                    WHERE TO_CHAR(p.start_date, 'MM') = :month
                    GROUP BY
                        e.id, e.name, e.description, e.image,
                        e.venue, e.stage_name, e.category,
                        e.start_date, e.end_date
                    ORDER BY totalSales DESC
                    LIMIT 10
                    """, nativeQuery = true)
    List<EventSalesProjection> findTop10ByMonthOrderBySalesDesc(@Param("month") String month);


    @Query(value = """
                    SELECT
                        e.id,
                        e.name,
                        e.description,
                        e.image,
                        e.venue,
                        e.stage_name,
                        e.category,
                        e.start_date,
                        e.end_date,
                        SUM(p.sale_figures) AS totalSales
                    FROM event e
                    JOIN performance p ON e.id = p.event_id
                    WHERE TO_CHAR(p.start_date, 'MM') = :month
                     AND e.category = 'CONCERT'
                    GROUP BY
                        e.id, e.name, e.description, e.image,
                        e.venue, e.stage_name, e.category,
                        e.start_date, e.end_date
                    ORDER BY totalSales DESC
                    LIMIT 10
                    """, nativeQuery = true)
    List<EventSalesProjection> findTop10ByMonthAndCategoryConcertOrderBySalesDesc(@Param("month") String month);


    @Query(value = """
                    SELECT
                        e.id,
                        e.name,
                        e.description,
                        e.image,
                        e.venue,
                        e.stage_name,
                        e.category,
                        e.start_date,
                        e.end_date,
                        SUM(p.sale_figures) AS totalSales
                    FROM event e
                    JOIN performance p ON e.id = p.event_id
                    WHERE TO_CHAR(p.start_date, 'MM') = :month
                     AND e.category = 'THEATER'
                    GROUP BY
                        e.id, e.name, e.description, e.image,
                        e.venue, e.stage_name, e.category,
                        e.start_date, e.end_date
                    ORDER BY totalSales DESC
                    LIMIT 10
                    """, nativeQuery = true)
    List<EventSalesProjection> findTop10ByMonthAndCategoryTheaterOrderBySalesDesc(@Param("month") String month);



    @Query(value = """
                    SELECT
                        e.id,
                        e.name,
                        e.description,
                        e.image,
                        e.venue,
                        e.stage_name,
                        e.category,
                        e.start_date,
                        e.end_date,
                        SUM(p.sale_figures) AS totalSales
                    FROM event e
                    JOIN performance p ON e.id = p.event_id
                    WHERE TO_CHAR(p.start_date, 'MM') = :month
                     AND e.category = 'OPERA'
                    GROUP BY
                        e.id, e.name, e.description, e.image,
                        e.venue, e.stage_name, e.category,
                        e.start_date, e.end_date
                    ORDER BY totalSales DESC
                    LIMIT 10
                    """, nativeQuery = true)
    List<EventSalesProjection> findTop10ByMonthAndCategoryOperaOrderBySalesDesc(@Param("month") String month);


    @Query(value = """
                    SELECT
                        e.id,
                        e.name,
                        e.description,
                        e.image,
                        e.venue,
                        e.stage_name,
                        e.category,
                        e.start_date,
                        e.end_date,
                        SUM(p.sale_figures) AS totalSales
                    FROM event e
                    JOIN performance p ON e.id = p.event_id
                    WHERE TO_CHAR(p.start_date, 'MM') = :month
                     AND e.category = 'FESTIVAL'
                    GROUP BY
                        e.id, e.name, e.description, e.image,
                        e.venue, e.stage_name, e.category,
                        e.start_date, e.end_date
                    ORDER BY totalSales DESC
                    LIMIT 10
                    """, nativeQuery = true)
    List<EventSalesProjection> findTop10ByMonthAndCategoryFestivalOrderBySalesDesc(@Param("month") String month);



    @Query(value = """
                    SELECT COALESCE(SUM(p.sale_figures), 0)
                    FROM performance p
                    WHERE p.event_id = :eventId
                      AND TO_CHAR(p.start_date, 'MM') = :month
                    """, nativeQuery = true)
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
