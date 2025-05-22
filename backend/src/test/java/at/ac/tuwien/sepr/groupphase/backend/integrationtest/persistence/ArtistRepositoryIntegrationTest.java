package at.ac.tuwien.sepr.groupphase.backend.integrationtest.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@DataJpaTest
public class ArtistRepositoryIntegrationTest {

    @Autowired
    private ArtistRepository artistRepository;

    @BeforeEach
    public void setup() {
        artistRepository.deleteAll();

        Artist artist1 = new Artist();
        artist1.setFirstName("John");
        artist1.setLastName("Doe");
        artist1.setArtistName("Rockers");

        Artist artist2 = new Artist();
        artist2.setFirstName("Alice");
        artist2.setLastName("Smith");
        artist2.setArtistName("Jazzers");

        Artist artist3 = new Artist();
        artist3.setFirstName("Bob");
        artist3.setLastName("Smith");
        artist3.setArtistName("Blues Band");

        artistRepository.saveAll(List.of(artist1, artist2, artist3));
    }

    @Test
    public void searchByNameParts_withFirstName_returnsCorrectArtist() {
        List<Artist> results = artistRepository.searchByNameParts("Alice", null, null);

        assertThat(results)
            .hasSize(1)
            .extracting(Artist::getFirstName)
            .containsExactly("Alice");
    }

    @Test
    public void searchByNameParts_withLastName_returnsMatchingArtists() {
        List<Artist> results = artistRepository.searchByNameParts(null, "Smith", null);

        assertThat(results)
            .hasSize(2)
            .extracting(Artist::getLastName)
            .allMatch(name -> name.equals("Smith"));
    }

    @Test
    public void searchByNameParts_withArtistName_returnsSingleArtist() {
        List<Artist> results = artistRepository.searchByNameParts(null, null, "Rockers");

        assertThat(results)
            .hasSize(1)
            .extracting(Artist::getArtistName)
            .containsExactly("Rockers");
    }

    @Test
    public void searchByNameParts_withNullParameters_returnsEmptyList() {
        List<Artist> results = artistRepository.searchByNameParts(null, null, null);
        assertThat(results).isEmpty();
    }

    @Test
    public void searchByNameParts_withEmptyStrings_returnsEmptyList() {
        List<Artist> results = artistRepository.searchByNameParts("", "", "");
        assertThat(results).isEmpty();
    }
}
