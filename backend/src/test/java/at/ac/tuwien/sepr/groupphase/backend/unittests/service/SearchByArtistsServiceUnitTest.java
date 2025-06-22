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
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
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
    void whenSearchInvalid_thenThrowsValidationException() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, null, null, null);
        doThrow(new ValidationException("Invalid input", List.of())).when(validator).validateSearchForEventsByArtists(dto);

        assertThrows(ValidationException.class, () -> service.getAllMatchingArtists(dto));
    }

    @Test
    void whenAllFieldsEmpty_thenReturnsAllArtists() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, "", "", "");

        when(artistRepository.findAll()).thenReturn(List.of(artist));

        List<SearchByArtistDto> result = service.getAllMatchingArtists(dto);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).artistname()).isEqualTo("Johnny");
        verify(validator).validateSearchForEventsByArtists(dto);
        verify(artistRepository).findAll();
    }

    @Test
    void whenValidFieldsProvided_thenReturnsMatchingArtists() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, "John", null, null);
        when(artistRepository.searchByNameParts("John", null, null)).thenReturn(List.of(artist));

        List<SearchByArtistDto> result = service.getAllMatchingArtists(dto);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).firstname()).isEqualTo("John");
        verify(validator).validateSearchForEventsByArtists(dto);
        verify(artistRepository).searchByNameParts("John", null, null);
    }

    @Test
    void whenNoMatches_thenReturnsEmptyList() throws ValidationException {
        SearchByArtistDto dto = new SearchByArtistDto(null, "NonExistent", null, null);
        when(artistRepository.searchByNameParts("NonExistent", null, null)).thenReturn(Collections.emptyList());

        List<SearchByArtistDto> result = service.getAllMatchingArtists(dto);

        assertThat(result).isEmpty();
        verify(validator).validateSearchForEventsByArtists(dto);
        verify(artistRepository).searchByNameParts("NonExistent", null, null);
    }
}
