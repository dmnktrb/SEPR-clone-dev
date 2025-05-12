package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SearchByArtistsServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.SearchByArtistValidator;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchByArtistsServiceUnitTest {

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private SearchByArtistValidator validator;

    @InjectMocks
    private SearchByArtistsServiceImpl service;

    private SearchByArtistDto searchDto;

    @BeforeEach
    void setUp() {
        searchDto = new SearchByArtistDto("John", "Doe", "The Band", "JohnnyD");
    }

    @Test
    void searchForEventsByArtist_shouldReturnEvents_whenSearchByFirstName() throws ValidationException {
        Event event = createEvent(1L, "Concert", "Live show");

        Artist artist = new Artist();
        artist.setFirstName("John");
        artist.setEvents(List.of(event));

        when(artistRepository.findByFirstNameContainingIgnoreCase("John")).thenReturn(List.of(artist));

        List<EventInfoDto> results = service.searchForEventsByArtist(new SearchByArtistDto("John", "", "", ""));

        assertThat(results).hasSize(1);
        assertThat(results.get(0).eventId()).isEqualTo(1L);
        verify(validator).validateSearchForEventsByArtists(any());
        verify(artistRepository).findByFirstNameContainingIgnoreCase("John");
    }

    @Test
    void searchForEventsByArtist_shouldReturnEvents_whenSearchByStageName() throws ValidationException {
        Event event = createEvent(2L, "Jazz Night", "Smooth jazz");

        Artist artist = new Artist();
        artist.setStageName("StageQueen");
        artist.setEvents(List.of(event));

        when(artistRepository.findByStageNameContainingIgnoreCase("StageQueen")).thenReturn(List.of(artist));

        List<EventInfoDto> results = service.searchForEventsByArtist(new SearchByArtistDto("", "", "", "StageQueen"));

        assertThat(results).hasSize(1);
        assertThat(results.get(0).eventId()).isEqualTo(2L);
        verify(validator).validateSearchForEventsByArtists(any());
        verify(artistRepository).findByStageNameContainingIgnoreCase("StageQueen");
    }

    @Test
    void searchForEventsByArtist_shouldReturnEvents_whenSearchByBandName() throws ValidationException {
        Event event = createEvent(3L, "Rock Show", "Hard rock");

        Artist artist = new Artist();
        artist.setBandName("The Band");
        artist.setEvents(List.of(event));

        when(artistRepository.findByBandNameContainingIgnoreCase("The Band")).thenReturn(List.of(artist));

        List<EventInfoDto> results = service.searchForEventsByArtist(new SearchByArtistDto("", "", "The Band", ""));

        assertThat(results).hasSize(1);
        assertThat(results.get(0).eventId()).isEqualTo(3L);
        verify(validator).validateSearchForEventsByArtists(any());
        verify(artistRepository).findByBandNameContainingIgnoreCase("The Band");
    }

    @Test
    void searchForEventsByArtist_shouldReturnEvents_whenSearchByLastName() throws ValidationException {
        Event event = createEvent(4L, "Indie Gig", "Indie night");

        Artist artist = new Artist();
        artist.setLastName("Doe");
        artist.setEvents(List.of(event));

        when(artistRepository.findByLastNameContainingIgnoreCase("Doe")).thenReturn(List.of(artist));

        List<EventInfoDto> results = service.searchForEventsByArtist(new SearchByArtistDto("", "Doe", "", ""));

        assertThat(results).hasSize(1);
        assertThat(results.get(0).eventId()).isEqualTo(4L);
        verify(validator).validateSearchForEventsByArtists(any());
        verify(artistRepository).findByLastNameContainingIgnoreCase("Doe");
    }

    @Test
    void searchForEventsByArtist_shouldThrowValidationException_whenInvalidInput() throws ValidationException {
        doThrow(new ValidationException("Invalid input", List.of("error")))
            .when(validator).validateSearchForEventsByArtists(searchDto);

        assertThatThrownBy(() -> service.searchForEventsByArtist(searchDto))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Invalid input");

        verify(validator).validateSearchForEventsByArtists(searchDto);
        verifyNoMoreInteractions(artistRepository);
    }

    @Test
    void searchForEventsByArtist_shouldReturnOnlyFutureEvents() throws ValidationException {
        Event futureEvent = createEvent(1L, "Upcoming Show", "Live soon");
        futureEvent.setDate(LocalDate.now().plusDays(5));

        Event pastEvent = createEvent(2L, "Old Show", "Already happened");
        pastEvent.setDate(LocalDate.now().minusDays(5));

        Artist artist = new Artist();
        artist.setFirstName("John");
        artist.setEvents(List.of(futureEvent, pastEvent));

        when(artistRepository.findByFirstNameContainingIgnoreCase("John")).thenReturn(List.of(artist));

        List<EventInfoDto> result = service.searchForEventsByArtist(new SearchByArtistDto("John", "", "", ""));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).eventId()).isEqualTo(1L);
    }

    @Test
    void searchForEventsByArtist_shouldNotReturnDuplicateEvents() throws ValidationException {
        Event sharedEvent = createEvent(1L, "Shared Concert", "Common show");

        Artist artist1 = new Artist();
        artist1.setFirstName("John");
        artist1.setEvents(List.of(sharedEvent));

        Artist artist2 = new Artist();
        artist2.setLastName("Doe");
        artist2.setEvents(List.of(sharedEvent));

        when(artistRepository.findByFirstNameContainingIgnoreCase("John")).thenReturn(List.of(artist1));
        when(artistRepository.findByLastNameContainingIgnoreCase("Doe")).thenReturn(List.of(artist2));

        SearchByArtistDto dto = new SearchByArtistDto("John", "Doe", "", "");
        List<EventInfoDto> result = service.searchForEventsByArtist(dto);

        assertThat(result).hasSize(1); // No duplicates
        assertThat(result.get(0).eventId()).isEqualTo(1L);
    }

    @Test
    void searchForEventsByArtist_shouldMatchCaseInsensitiveAndPartial() throws ValidationException {
        Event event = createEvent(1L, "Chill Fest", "Relax vibes");

        Artist artist = new Artist();
        artist.setFirstName("Jonathan");
        artist.setEvents(List.of(event));

        when(artistRepository.findByFirstNameContainingIgnoreCase("jo")).thenReturn(List.of(artist));

        List<EventInfoDto> result = service.searchForEventsByArtist(new SearchByArtistDto("jo", "", "", ""));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).eventId()).isEqualTo(1L);
    }

    @Test
    void searchWithNoMatchingArtistShouldReturnEmptyList() throws ValidationException {
        when(artistRepository.findByFirstNameContainingIgnoreCase("Nonexistent")).thenReturn(List.of());

        List<EventInfoDto> result = service.searchForEventsByArtist(new SearchByArtistDto("Nonexistent", "", "", ""));
        assertThat(result).isEmpty();
    }

    @Test
    void eventWithDateTodayShouldBeIncluded() throws ValidationException {
        Event event = createEvent(99L, "Today Fest", "It happens today");
        event.setDate(LocalDate.now());

        Artist artist = new Artist();
        artist.setFirstName("Tod");
        artist.setEvents(List.of(event));

        when(artistRepository.findByFirstNameContainingIgnoreCase("Tod")).thenReturn(List.of(artist));

        List<EventInfoDto> result = service.searchForEventsByArtist(new SearchByArtistDto("Tod", "", "", ""));
        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Today Fest");
    }

    private Event createEvent(Long id, String name, String description) {
        Event event = new Event();
        event.setId(id);
        event.setName(name);
        event.setDescription(description);
        event.setDate(LocalDate.now().plusDays(30));
        event.setDuration(120);
        event.setPerformances(Collections.emptyList());
        return event;
    }
}
