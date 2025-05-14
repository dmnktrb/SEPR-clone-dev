package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    /**
     * Query all venues by location name ascending.
     *
     * @return List of all venues ordered by location name
     */
    List<Venue> findAllByOrderByLocationNameAsc();

    /**
     * Query all venues.
     *
     * @return all venues
     */
    @Query("SELECT v FROM Venue v WHERE v.id < 0 ORDER BY v.locationName")
    List<Venue> findAllTestVenues();

    @Transactional
    @Modifying
    @Query("DELETE FROM Venue v WHERE v.id < 0 ")
    void deleteTestData();
}
