package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.SearchByArtistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class SearchByArtistServiceIntegrationTest {

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private SearchByArtistService searchByArtistService;

    @BeforeEach
    public void setup() {
        artistRepository.deleteAll();

        Artist artist1 = new Artist();
        artist1.setFirstName("Alice");
        artist1.setLastName("Smith");
        artist1.setArtistName("Jazzers");

        Artist artist2 = new Artist();
        artist2.setFirstName("Bob");
        artist2.setLastName("Smith");
        artist2.setArtistName("Blues Band");

        Artist artist3 = new Artist();
        artist3.setFirstName("Clara");
        artist3.setLastName("Jones");
        artist3.setArtistName("Smithers");

        artistRepository.saveAll(List.of(artist1, artist2, artist3));
    }

    @Test
    public void givenMatchingFirstName_returnCorrectArtist() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, "Alice", null, null);
        List<SearchByArtistDto> results = searchByArtistService.getAllMatchingArtists(dto);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().firstname()).isEqualTo("Alice");
    }

    @Test
    public void givenMatchingArtistName_returnCorrectArtist() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, null, null, "Jazzers");
        List<SearchByArtistDto> results = searchByArtistService.getAllMatchingArtists(dto);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().artistname()).isEqualTo("Jazzers");
    }

    @Test
    public void givenNoParameters_returnAllArtists() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, null, null, null);
        List<SearchByArtistDto> results = searchByArtistService.getAllMatchingArtists(dto);

        assertThat(results).hasSize(3);
    }

    @Test
    public void givenInvalidInput_shouldThrowValidationException() {
        String longstring = "x".repeat(101);
        SearchByArtistDto dto = new SearchByArtistDto(null, longstring, longstring, longstring);

        assertThatThrownBy(() -> searchByArtistService.getAllMatchingArtists(dto))
            .isInstanceOf(ValidationException.class);
    }
}
