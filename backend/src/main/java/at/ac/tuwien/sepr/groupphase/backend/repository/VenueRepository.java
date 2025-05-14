package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import java.util.List;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {

    /**
     * A query that filters all Venues by the given attributes.
     *
     * @param name     the name of the wanted venue
     * @param street   the street of the wanted venue
     * @param city     the city of the wanted venue
     * @param country  the country of the wanted venue
     * @param zipCode  the zip code of the wanted venue
     * @return a list of venues that match the given criteria
     */
    @Query("SELECT v FROM Venue v WHERE "
        + "(:street IS NULL OR LOWER(v.street) LIKE LOWER(CONCAT('%', :street, '%'))) AND "
        + "(:country IS NULL OR LOWER(v.country) LIKE LOWER(CONCAT('%', :country, '%'))) AND "
        + "(:zipCode IS NULL OR :zipCode = '' OR v.zipCode = :zipCode) AND "
        + "(:name IS NULL OR LOWER(v.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND "
        + "(:city IS NULL OR LOWER(v.city) LIKE LOWER(CONCAT('%', :city, '%')))")
    List<Venue> findByAttributes(
        @Param("name") String name,
        @Param("street") String street,
        @Param("city") String city,
        @Param("country") String country,
        @Param("zipCode") String zipCode
    );

    Venue getVenueByName(String venueName);

    /**
     * Query all venues by location name ascending.
     *
     * @return List of all venues ordered by location name
     */
    List<Venue> findAllByOrderByLocationNameAsc();

    /**
     * Query all test venues.
     *
     * @return all venues
     */
    @Query("SELECT v FROM Venue v")
    List<Venue> findAllTestVenues();

    @Transactional
    @Modifying
    @Query("DELETE FROM Venue v WHERE v.id < 0 ")
    void deleteTestData();
}
