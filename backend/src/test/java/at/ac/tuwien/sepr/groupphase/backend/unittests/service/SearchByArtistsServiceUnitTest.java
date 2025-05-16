package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SearchByArtistsServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.SearchByArtistValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchByArtistsServiceUnitTest {

    @Mock
    private SearchByArtistValidator validator;

    @Mock
    private ArtistRepository artistRepository;

    @InjectMocks
    private SearchByArtistsServiceImpl service;

    private Artist artist;

    @BeforeEach
    void setup() {
        artist = new Artist();
        artist.setId(1L);
        artist.setFirstName("John");
        artist.setLastName("Doe");
        artist.setArtistName("Johnny");
    }

    @Test
    void whenSearchByFirstName_thenReturnsMatchingArtist() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, "John", null, null);
        when(artistRepository.findByFirstNameContainingIgnoreCase("John")).thenReturn(List.of(artist));

        List<SearchByArtistDto> results = service.getAllMatchingArtists(dto);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).firstname()).isEqualTo("John");
        verify(validator).validateSearchForEventsByArtists(dto);
    }

    @Test
    void whenSearchByLastName_thenReturnsMatchingArtist() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, null, "Doe", null);
        when(artistRepository.findByLastNameContainingIgnoreCase("Doe")).thenReturn(List.of(artist));

        List<SearchByArtistDto> results = service.getAllMatchingArtists(dto);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).lastname()).isEqualTo("Doe");
        verify(validator).validateSearchForEventsByArtists(dto);
    }

    @Test
    void whenSearchByArtistName_thenReturnsMatchingArtist() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, null, null, "Johnny");
        when(artistRepository.findByArtistNameContainingIgnoreCase("Johnny")).thenReturn(List.of(artist));

        List<SearchByArtistDto> results = service.getAllMatchingArtists(dto);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).artistname()).isEqualTo("Johnny");
        verify(validator).validateSearchForEventsByArtists(dto);
    }

    @Test
    void whenSearchInvalid_thenThrowsValidationException() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, null, null, null);
        doThrow(new ValidationException("Invalid input", List.of())).when(validator).validateSearchForEventsByArtists(dto);

        assertThrows(ValidationException.class, () -> service.getAllMatchingArtists(dto));
    }

    @Test
    void whenNoMatch_thenReturnsEmptyList() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, "NoMatch", null, null);
        when(artistRepository.findByFirstNameContainingIgnoreCase("NoMatch")).thenReturn(Collections.emptyList());

        List<SearchByArtistDto> results = service.getAllMatchingArtists(dto);

        assertThat(results).isEmpty();
        verify(validator).validateSearchForEventsByArtists(dto);
    }
}
