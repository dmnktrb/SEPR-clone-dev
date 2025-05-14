package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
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
    @Query(value = "SELECT e FROM Event e ORDER BY e.id DESC")
    List<Event> findAllTestEvents();

    @Transactional
    @Modifying
    @Query("DELETE FROM Event e WHERE e.id < 0 ")
    void deleteTestData();

    List<Event> findByArtists_Id(Long artistId);
}
