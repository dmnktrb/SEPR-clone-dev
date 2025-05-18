package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Long> {

    @Query("""
    SELECT a FROM Artist a
    WHERE
        (:firstName IS NULL OR LOWER(a.firstName) LIKE LOWER(CONCAT('%', :firstName, '%')))
        OR (:lastName IS NULL OR LOWER(a.lastName) LIKE LOWER(CONCAT('%', :lastName, '%')))
        OR (:artistName IS NULL OR LOWER(a.artistName) LIKE LOWER(CONCAT('%', :artistName, '%')))
       \s""")
    List<Artist> searchByNameParts(
        @Param("firstName") String firstName,
        @Param("lastName") String lastName,
        @Param("artistName") String artistName
    );


    @Query("SELECT a FROM Artist a ORDER BY a.firstName")
    List<Event> findAllArtists();

    @Transactional
    @Modifying
    @Query("DELETE FROM Artist a WHERE a.id < 0 ")
    void deleteTestData();
}
