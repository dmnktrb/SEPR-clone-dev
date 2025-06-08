package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;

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


@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    @Query(value = """
            SELECT
                e.id,
                e.name,
                e.description,
                e.image,
                e.media_type,
                e.category,
                e.start_date,
                e.end_date,
                SUM(p.sale_figures) AS totalSales
            FROM event e
            JOIN performance p ON e.id = p.event_id
            WHERE TO_CHAR(p.start_date, 'MM') = :month
              AND (:category IS NULL OR :category = 'All' OR e.category = :category)
            GROUP BY
                e.id, e.name, e.description, e.image,  e.media_type, e.category,
                e.start_date, e.end_date
            ORDER BY totalSales DESC
            LIMIT 10
        """, nativeQuery = true)
    List<EventSalesProjection> findTop10ByMonthAndOptionalCategory(
        @Param("month") String month,
        @Param("category") String category
    );

    @Query(value = """
                    SELECT COALESCE(SUM(p.sale_figures), 0)
                    FROM performance p
                    WHERE p.event_id = :eventId
                      AND TO_CHAR(p.start_date, 'MM') = :month
                    """, nativeQuery = true)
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

    Event findByName(String technoNight);

    @Query("""
            SELECT e FROM Event e
            LEFT JOIN e.performances p
            WHERE
                (:name IS NULL OR :name = '' OR e.name LIKE CONCAT('%', :name, '%'))
                AND (:description IS NULL OR :description = '' OR e.description LIKE CONCAT('%', :description, '%'))
                AND (:category IS NULL OR e.category = :category)
                AND (
                    (:minTime IS NULL AND :maxTime IS NULL) OR
                    (
                        (:minTime IS NULL OR p.duration >= :minTime) AND
                        (:maxTime IS NULL OR p.duration <= :maxTime)
                    )
                )
                GROUP BY e.id
                HAVING
                    (:minTime IS NULL AND :maxTime IS NULL) OR
                    COUNT(p.id) > 0
        """)
    List<Event> findByAttributes(
        @Param("minTime") Integer minTime,
        @Param("maxTime") Integer maxTime,
        @Param("name") String name,
        @Param("description") String description,
        @Param("category") Category category
        );

    Event getEventByName(String name);

    @Query("""
    SELECT DISTINCT e
    FROM Event e
    JOIN e.performances p
    JOIN p.artists a
    WHERE e.startDate > :today
      AND a.id = :artistId
        """)
    List<Event> findAllFutureEventsBasedOnArtist(
        @Param("today") LocalDate today,
        @Param("artistId") Long artistId
    );




    boolean existsByName(String name);


    @Query("""
            SELECT e FROM Event e
            JOIN e.performances p
            WHERE p.id = :performanceId
            """)
    Event findByPerformanceId(@Param("performanceId") Long performanceId);

    @Query("SELECT e FROM Event e WHERE e.id = :eventId")
    Event findByEventId(@Param("eventId") Long eventId);



}
