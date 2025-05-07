package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Long> {

    List<Artist> findByFirstNameContainingIgnoreCase(String firstName);

    List<Artist> findByLastNameContainingIgnoreCase(String lastName);

    List<Artist> findByBandNameContainingIgnoreCase(String bandName);

    List<Artist> findByStageNameContainingIgnoreCase(String stageName);
}
