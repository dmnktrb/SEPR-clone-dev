package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;


import com.fasterxml.jackson.core.type.TypeReference;
import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.SearchByArtistEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class SearchByArtistEndpointIntegrationTest implements TestData{

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private SearchByArtistEndpoint artistEndpoint;
    @Autowired
    private ArtistRepository artistrepository;
    @Autowired
    private EventRepository eventRepository;

    private void fillDatabase(ArtistRepository artistRepository, EventRepository eventRepository) {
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
        artist3.setArtistName("Smithers");

        Artist artist4 = new Artist();
        artist4.setFirstName("Andy");
        artist4.setLastName("Maxy");
        artist4.setArtistName("Maxer");

        Event event1 = Event.EventBuilder.anEvent()
            .withName("Spring Festival")
            .withDescription("A seasonal outdoor festival with music and food.")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusMonths(1))
            .withCategory(Category.FESTIVAL)
            .withPerformances(Collections.emptyList())
            .build();

        Event event2 = Event.EventBuilder.anEvent()
            .withName("Jazz Night")
            .withDescription("An evening of smooth jazz with local artists.")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusMonths(1))
            .withCategory(Category.CONCERT)
            .withPerformances(Collections.emptyList())
            .build();

        Event event3 = Event.EventBuilder.anEvent()
            .withName("Theatre Premiere")
            .withDescription("Opening night for the summer drama series.")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusMonths(1))
            .withCategory(Category.THEATER)
            .withPerformances(Collections.emptyList())
            .build();

        Event event4 = Event.EventBuilder.anEvent()
            .withName("Spring Festival OLD")
            .withDescription("A seasonal outdoor festival with music and food. OLD")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusMonths(1))
            .withCategory(Category.CONCERT)
            .withPerformances(Collections.emptyList())
            .build();

        Event event5 = Event.EventBuilder.anEvent()
            .withName("Jazz Night OLD")
            .withDescription("An evening of smooth jazz with local artists. OLD")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusMonths(1))
            .withCategory(Category.THEATER)
            .withPerformances(Collections.emptyList())
            .build();

        Event event6 = Event.EventBuilder.anEvent()
            .withName("Theatre Premiere OLD")
            .withDescription("Opening night for the summer drama series. OLD")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusMonths(1))
            .withCategory(Category.THEATER)
            .withPerformances(Collections.emptyList())
            .build();
        artistrepository.saveAll(List.of(artist1, artist2, artist3, artist4));
        eventRepository.saveAll(List.of(event1, event2, event3, event4, event5, event6));
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @Transactional
    @Rollback
    public void givenNoArtist_getAllMatchingArtistsReturnsEmptyList() throws Exception {
        artistrepository.deleteAll();
        eventRepository.deleteAll();
        fillDatabase(artistrepository, eventRepository);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/search/artist/all")
                .param("firstname", "Nonexistent")
                .param("lastname", "Name")
                .param("artistname", "UnknownBand")
                .contentType(MediaType.APPLICATION_JSON))
            .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();
        List<SearchByArtistDto> artists = mapper.readValue(responseContent,  new TypeReference<List<SearchByArtistDto>>() {});

        assertThat(artists).isEmpty();
    }


    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @Transactional
    @Rollback
    public void givenValidArtistName_getAllMatchingArtistsReturnsList() throws Exception {
        fillDatabase(artistrepository, eventRepository);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/search/artist/all")
                .param("artistname", "Jazzers")
                .contentType(MediaType.APPLICATION_JSON))
            .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();
        List<SearchByArtistDto> artists = mapper.readValue(responseContent,  new TypeReference<List<SearchByArtistDto>>() {});

        assertThat(artists).isNotEmpty();
        assertThat(artists).anyMatch(artist -> "Jazzers".equals(artist.artistname()));
        assertThat(artists).hasSize(1);
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @Transactional
    @Rollback
    public void givenPartialFirstName_getAllMatchingArtistsReturnsFilteredList() throws Exception {
        fillDatabase(artistrepository, eventRepository);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/search/artist/all")
                .param("firstname", "Ali")
                .contentType(MediaType.APPLICATION_JSON))
            .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();
        List<SearchByArtistDto> artists = mapper.readValue(responseContent,  new TypeReference<List<SearchByArtistDto>>() {});

        assertThat(artists).isNotEmpty();
        assertThat(artists).anyMatch(artist -> artist.firstname().contains("Ali"));
    }

}
