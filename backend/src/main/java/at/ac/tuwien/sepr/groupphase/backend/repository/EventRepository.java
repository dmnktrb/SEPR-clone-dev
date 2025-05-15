package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import org.springframework.data.jpa.repository.Modifying;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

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



    @Query("SELECT COALESCE(SUM(p.saleFigures), 0) FROM Performance p WHERE p.event.id = :eventId AND TO_CHAR(p.startDate, 'MM') = :month")
    Long getTotalSaleFigures(@Param("eventId") Long eventId, @Param("month") String month);


    List<Event> findByStartDateGreaterThan(LocalDate startDate);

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

    Event findByName(String technoNight);

    @Query("""
            SELECT DISTINCT e FROM Event e
            WHERE
                (:name IS NULL OR :name = '' OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))
                AND (:description IS NULL OR :description = '' OR LOWER(e.description) LIKE LOWER(CONCAT('%', :description, '%')))
                AND (
                    (:minTime IS NULL AND :maxTime IS NULL) OR EXISTS (
                        SELECT 1 FROM Performance p
                        WHERE p.event = e
                        AND (
                            (:minTime IS NULL OR p.duration >= :minTime)
                            AND (:maxTime IS NULL OR p.duration <= :maxTime)
                        )
                    )
                )
                AND (:category IS NULL OR e.category = :category)
        """)
    List<Event> findByAttributes(
        @Param("minTime") Integer minTime,
        @Param("maxTime") Integer maxTime,
        @Param("name") String name,
        @Param("description") String description,
        @Param("category") Category category
    );

    Event getEventByName(String name);
}
