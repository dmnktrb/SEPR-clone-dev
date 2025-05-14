package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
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

    @Query("SELECT e FROM Event e WHERE "
        + "(:name IS NULL OR :name = '' OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND "
        + "(:description IS NULL OR :description = '' OR LOWER(e.description) LIKE LOWER(CONCAT('%', :description, '%'))) AND "
        + "((:minTime IS NULL AND :maxTime IS NULL) OR EXISTS ("
        + "  SELECT 1 FROM Performance p WHERE p.event = e AND "
        + "  (:minTime IS NULL OR (p.endDate - p.startDate) * 24 * 60 >= :minTime) AND "
        + "  (:maxTime IS NULL OR (p.endDate - p.startDate) * 24 * 60 <= :maxTime)"
        + "))")
    List<Event> findByAttributes(int maxTime, int minTime, String name, String description);
}
