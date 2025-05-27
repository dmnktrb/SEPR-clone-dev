package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class ArtistRepositoryUnitTest {

    @Autowired
    private ArtistRepository artistRepository;

    private Artist saveArtist(String firstName, String lastName, String artistName, Long id) {
        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName(firstName)
            .withLastName(lastName)
            .withArtistName(artistName)
            .build();

        if (id != null) {
            artist.setId(id);
        }

        return artistRepository.save(artist);
    }

    @BeforeEach
    void setup() {
        artistRepository.deleteAll(); // Clean slate before each test
    }

    @Test
    @DisplayName("searchByNameParts should find artists by name fragments")
    void testSearchByNameParts() {
        saveArtist("Alice", "Wonder", "AW", null);
        saveArtist("Bob", "Builder", "FixIt", null);

        List<Artist> byFirstName = artistRepository.searchByNameParts("Alice", null, null);
        assertThat(byFirstName).hasSize(1).extracting(Artist::getFirstName).contains("Alice");

        List<Artist> byLastName = artistRepository.searchByNameParts(null, "Builder", null);
        assertThat(byLastName).hasSize(1).extracting(Artist::getLastName).contains("Builder");

        List<Artist> byArtistName = artistRepository.searchByNameParts(null, null, "AW");
        assertThat(byArtistName).hasSize(1).extracting(Artist::getArtistName).contains("AW");

        List<Artist> allParams = artistRepository.searchByNameParts("Bob", "Builder", "FixIt");
        assertThat(allParams).hasSize(1).extracting(Artist::getArtistName).contains("FixIt");
    }
}
