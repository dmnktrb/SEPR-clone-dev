package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.SearchByArtistEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@WithMockUser
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Rollback
public class SearchByArtistEndpointIntegrationTest {

    @Autowired
    private SearchByArtistEndpoint artistEndpoint;
    @Autowired
    private ArtistRepository artistrepository;
    @Autowired
    private EventRepository eventRepository;

    @Test
    void searchBasedOnFirstNameShouldReturnCorrectEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);

        List<EventInfoDto> matchingEvents= artistEndpoint.searchForEventsByArtist("John", "", "", "");

        assertAll(
            () -> assertThat(matchingEvents).asList().hasSize(2),
            () -> assertThat(matchingEvents.get(0).title()).isEqualTo("Spring Festival"),
            () -> assertThat(matchingEvents.get(1).title()).isEqualTo("Jazz Night")
        );
    }

    @Test
    void searchBasedOnLastNameShouldReturnCorrectEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);

        List<EventInfoDto> matchingEvents= artistEndpoint.searchForEventsByArtist("", "Maxy", "", "");

        assertAll(
            () -> assertThat(matchingEvents).asList().hasSize(1),
            () -> assertThat(matchingEvents.get(0).title()).isEqualTo("Theatre Premiere")
        );
    }

    @Test
    void searchBasedOnBandNameShouldReturnCorrectEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);

        List<EventInfoDto> matchingEvents = artistEndpoint.searchForEventsByArtist("", "", "Jazzers", "");

        assertAll(
            () -> assertThat(matchingEvents).asList().hasSize(2),
            () -> assertThat(matchingEvents)
                .extracting(EventInfoDto::title)
                .contains("Jazz Night", "Spring Festival")
        );
    }

    @Test
    void searchBasedOnStageNameShouldReturnCorrectEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        List<EventInfoDto> matchingEvents = artistEndpoint.searchForEventsByArtist("", "", "", "Apex");
        assertAll(
            () -> assertThat(matchingEvents).asList().hasSize(1),
            () -> assertThat(matchingEvents.get(0).title()).isEqualTo("Theatre Premiere")
        );
    }

    @Test
    void searchBasedOnArtistFirstNameAndArtistLastNameShouldReturnCorrectEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        List<EventInfoDto> matchingEvents = artistEndpoint.searchForEventsByArtist("John", "Doe", "", "");

        assertThat(matchingEvents)
            .extracting(EventInfoDto::title)
            .containsExactlyInAnyOrder("Spring Festival", "Jazz Night");
    }

    @Test
    void searchBasedOnArtistStageNameAndArtistLastNameShouldReturnCorrectEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        List<EventInfoDto> matchingEvents = artistEndpoint.searchForEventsByArtist("", "Maxy", "", "Apex");

        assertThat(matchingEvents)
            .extracting(EventInfoDto::title)
            .containsExactly("Theatre Premiere");
    }

    @Test
    void searchBasedOnArtistBandNameAndArtistStageNameShouldReturnCorrectEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        List<EventInfoDto> matchingEvents = artistEndpoint.searchForEventsByArtist("", "", "Jazzers", "AliS");

        assertThat(matchingEvents)
            .extracting(EventInfoDto::title)
            .containsExactlyInAnyOrder("Jazz Night", "Spring Festival");
    }

    @Test
    void searchForEmptyInputsThrowsException() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);

        assertThatThrownBy(() -> artistEndpoint.searchForEventsByArtist("", "", "", ""))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Please enter at least one search parameter.");
    }

    @Test
    void searchForNullInputsThrowsException() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);

        assertThatThrownBy(() -> artistEndpoint.searchForEventsByArtist(null, null, null, null))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Please enter at least one search parameter.");
    }

    @Test
    void searchWithTooLongFirstNameThrowsException() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        String tooLong = "x".repeat(105);

        assertThatThrownBy(() -> artistEndpoint.searchForEventsByArtist(tooLong, null, null, null))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("First name must be shorter than 100 characters.");
    }

    @Test
    void searchWithTooLongLastNameThrowsException() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        String tooLong = "x".repeat(105);

        assertThatThrownBy(() -> artistEndpoint.searchForEventsByArtist(null, tooLong, null, null))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Second name must be shorter than 100 characters.");
    }

    @Test
    void searchWithTooLongBandNameThrowsException() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        String tooLong = "x".repeat(105);

        assertThatThrownBy(() -> artistEndpoint.searchForEventsByArtist(null, null, tooLong, null))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Band name must be shorter than 100 characters.");
    }

    @Test
    void searchWithTooLongStageNameThrowsException() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);
        String tooLong = "x".repeat(105);

        assertThatThrownBy(() -> artistEndpoint.searchForEventsByArtist(null, null, null, tooLong))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Stage name must be shorter than 100 characters.");
    }

    @Test
    void searchShouldBeCaseInsensitiveAndPartial() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);

        List<EventInfoDto> result = artistEndpoint.searchForEventsByArtist("jo", null, null, null);

        assertThat(result)
            .extracting(EventInfoDto::title)
            .contains("Spring Festival", "Jazz Night");
    }

    @Test
    void searchShouldNotReturnPastEvents() throws ValidationException {
        fillDatabase(this.artistrepository, this.eventRepository);

        List<EventInfoDto> result = artistEndpoint.searchForEventsByArtist("John", "", "", "");

        assertThat(result)
            .extracting(EventInfoDto::title)
            .doesNotContain("Spring Festival OLD", "Jazz Night OLD");
    }

    private void fillDatabase(ArtistRepository artistRepository, EventRepository eventRepository) {
        Artist artist1 = new Artist();
        artist1.setFirstName("John");
        artist1.setLastName("Doe");
        artist1.setBandName("Rockers");
        artist1.setStageName("Johnny");

        Artist artist2 = new Artist();
        artist2.setFirstName("Alice");
        artist2.setLastName("Smith");
        artist2.setBandName("Jazzers");
        artist2.setStageName("AliS");

        Artist artist3 = new Artist();
        artist3.setFirstName("Bob");
        artist3.setLastName("Smith");
        artist3.setBandName("Jazzers");
        artist3.setStageName("Bobby");

        Artist artist4 = new Artist();
        artist4.setFirstName("Andy");
        artist4.setLastName("Maxy");
        artist4.setBandName(null);
        artist4.setStageName("Apex");

        Event event1 = Event.EventBuilder.anEvent()
            .withName("Spring Festival")
            .withDescription("A seasonal outdoor festival with music and food.")
            .withDate(LocalDate.now())
            .withDuration(180)
            .withCategory(Category.FESTIVAL)
            .withPerformances(Collections.emptyList())
            .withArtists(List.of(artist1, artist2))
            .build();

        Event event2 = Event.EventBuilder.anEvent()
            .withName("Jazz Night")
            .withDescription("An evening of smooth jazz with local artists.")
            .withDate(LocalDate.now().plusDays(60))
            .withDuration(120)
            .withCategory(Category.CONCERT)
            .withPerformances(Collections.emptyList())
            .withArtists(List.of(artist1, artist2, artist3))
            .build();

        Event event3 = Event.EventBuilder.anEvent()
            .withName("Theatre Premiere")
            .withDescription("Opening night for the summer drama series.")
            .withDate(LocalDate.now().plusDays(90))
            .withDuration(150)
            .withCategory(Category.THEATER)
            .withPerformances(Collections.emptyList())
            .withArtists(List.of(artist4))
            .build();

        Event event4 = Event.EventBuilder.anEvent()
            .withName("Spring Festival OLD")
            .withDescription("A seasonal outdoor festival with music and food. OLD")
            .withDate(LocalDate.now().minusDays(30))
            .withDuration(240)
            .withCategory(Category.CONCERT)
            .withPerformances(Collections.emptyList())
            .withArtists(List.of(artist1, artist2))
            .build();

        Event event5 = Event.EventBuilder.anEvent()
            .withName("Jazz Night OLD")
            .withDescription("An evening of smooth jazz with local artists. OLD")
            .withDate(LocalDate.now().minusDays(60))
            .withDuration(560)
            .withCategory(Category.THEATER)
            .withPerformances(Collections.emptyList())
            .withArtists(List.of(artist1, artist2, artist3))
            .build();

        Event event6 = Event.EventBuilder.anEvent()
            .withName("Theatre Premiere OLD")
            .withDescription("Opening night for the summer drama series. OLD")
            .withDate(LocalDate.now().minusDays(90))
            .withDuration(430)
            .withCategory(Category.THEATER)
            .withPerformances(Collections.emptyList())
            .withArtists(List.of(artist4))
            .build();


        artist1.setEvents(List.of(event1, event2, event4, event5));
        artist2.setEvents(List.of(event1, event2, event4, event5));
        artist3.setEvents(List.of(event2, event5));
        artist4.setEvents(List.of(event3, event6));

        artistrepository.saveAll(List.of(artist1, artist2, artist3, artist4));
        eventRepository.saveAll(List.of(event1, event2, event3, event4, event5, event6  ));
    }
}
