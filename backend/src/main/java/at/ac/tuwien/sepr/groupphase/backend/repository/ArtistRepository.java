package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Long> {

    List<Artist> findByFirstNameContainingIgnoreCase(String firstName);

    List<Artist> findByLastNameContainingIgnoreCase(String lastName);

    List<Artist> findByArtistNameContainingIgnoreCase(String artistName);

    @Query("SELECT a FROM Artist a ORDER BY a.firstName")
    List<Event> findAllArtists();

    @Transactional
    @Modifying
    @Query("DELETE FROM Artist a WHERE a.id < 0 ")
    void deleteTestData();
}
