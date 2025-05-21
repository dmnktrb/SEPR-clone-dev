package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;

import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.EVENT_BASE_URI;
import static at.ac.tuwien.sepr.groupphase.backend.type.Category.THEATER;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aot.hint.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

import java.time.LocalDate;
import java.util.stream.Collectors;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class EventEndpointIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    @Autowired
    private NewsPageRepository newsPageRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private FloorplanRepository floorplanRepository;

    private final static String EVENT_NAME = "EventName";

    @BeforeEach
    public void setup() {
        applicationUserRepository.deleteAll();
        newsPageRepository.deleteAll();
        performanceRepository.deleteAll();
        eventRepository.deleteAll();
        artistRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();


        Venue venue = Venue.VenueBuilder.aVenue()
            .withName("Example")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venue = venueRepository.save(venue);

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test")
            .build();

        floorplan = floorplanRepository.save(floorplan);


        Artist artist = artistRepository.save(Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name")
            .withLastName("Example Name")
            .withArtistName("artistName")
            .build()
        );

        Event event = Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME)
            .build();

        event = eventRepository.save(event);
    }

    @Test
    public void givenValidEvents_whenFilteringWithNoParams_givesBackAllEvents() throws Exception {
        Venue venue1 = Venue.VenueBuilder.aVenue()
            .withName("Example1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build();

        venue1 = venueRepository.save(venue1);

        Artist artist1 = artistRepository.save(Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name1")
            .withLastName("Example Name1")
            .withArtistName("artistName1")
            .build()
        );

        Floorplan floorplan1 = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test1")
            .build();

        floorplan1 = floorplanRepository.save(floorplan1);

        Event event1 = Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME + "1")
            .build();

        event1 = eventRepository.save(event1);

        MvcResult mvcResult = mockMvc.perform(get(EVENT_BASE_URI + "/upcoming/search/events"))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        EventResponseDto[] responseArray = objectMapper.readValue(jsonResponse, EventResponseDto[].class);
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        List<Long> resultIdList = responseList.stream()
            .map(EventResponseDto::getId)
            .toList();

        List<Long> eventIdList = eventRepository.findAll().stream()
            .map(Event::getId)
            .toList();

        assertAll(
            () -> assertEquals(eventRepository.count(), responseList.size()),
            () -> assertIterableEquals(resultIdList, eventIdList)
        );
    }

    @Test
    public void givenValidEvents_whenFilteringWithParams_givesBackFittingEvents() throws Exception {
        Venue venue1 = Venue.VenueBuilder.aVenue()
            .withName("Example1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build();

        venue1 = venueRepository.save(venue1);

        Artist artist1 = artistRepository.save(Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name1")
            .withLastName("Example Name1")
            .withArtistName("artistName1")
            .build()
        );

        Floorplan floorplan1 = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test1")
            .build();

        floorplan1 = floorplanRepository.save(floorplan1);

        Event event1 = Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME + "1")
            .build();

        event1 = eventRepository.save(event1);

        MvcResult mvcResult = mockMvc.perform(get(EVENT_BASE_URI + "/upcoming/search/events")
            .param("type", "Theater")
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        EventResponseDto[] responseArray = objectMapper.readValue(jsonResponse, EventResponseDto[].class);
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        List<Long> resultIdList = responseList.stream()
            .map(EventResponseDto::getId)
            .toList();

        List<Long> eventIdList = eventRepository.findAll().stream()
            .map(Event::getId)
            .toList();

        assertAll(
            () -> assertNotEquals(eventRepository.count(), responseList.size()),
            () -> assertEquals("THEATER", responseList.getFirst().getCategoryName()),
            () -> assertEquals((EVENT_NAME + "1"),responseList.getFirst().getTitle())
        );
    }

    @Test
    public void givenValidEvents_whenFilteringForEventsWithParamsThatDontFitAnyEvent_givesBackEmptyList() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get(EVENT_BASE_URI + "/upcoming/search/events")
                .param("duration", "-100")
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        EventResponseDto[] responseArray = objectMapper.readValue(jsonResponse, EventResponseDto[].class);
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        assertAll(
            () -> assertNotEquals(eventRepository.count(), responseList.size()),
            () -> assertTrue(responseList.isEmpty())
        );
    }

    @Test
    public void givenNothing_whenFilteringForEvents_givesBackEmptyList() throws Exception {
        eventRepository.deleteAll();

        MvcResult mvcResult = mockMvc.perform(get(EVENT_BASE_URI + "/upcoming/search/events")
                .param("type", "Concert")
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        EventResponseDto[] responseArray = objectMapper.readValue(jsonResponse, EventResponseDto[].class);
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        assertAll(
            () -> assertEquals(eventRepository.count(), responseList.size()),
            () -> assertTrue(responseList.isEmpty())
        );
    }
}