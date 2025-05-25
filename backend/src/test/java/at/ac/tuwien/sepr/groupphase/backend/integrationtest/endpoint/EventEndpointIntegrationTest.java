package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.EVENT_BASE_URI;
import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static at.ac.tuwien.sepr.groupphase.backend.type.Category.THEATER;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Rollback(true)
@Transactional
public class EventEndpointIntegrationTest {

    private static final String EVENT_NAME = "EventName";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private ArtistRepository artistRepository;
    @Autowired
    private VenueRepository venueRepository;
    @Autowired
    private FloorplanRepository floorplanRepository;
    @Autowired
    private NewsPageRepository newsPageRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JwtTokenizer jwtTokenizer;
    @Autowired
    private SecurityProperties securityProperties;

    private Artist artist;
    private Venue venue;
    private Floorplan floorplan;
    private Event event;
    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @BeforeEach
    public void setup() {
        // clear everything to avoid unique‐constraint collisions
        applicationUserRepository.deleteAll();
        newsPageRepository.deleteAll();
        eventRepository.deleteAll();
        artistRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();

        // seed venue
        venue = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example")
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street 1")
                .withZipCode("1010")
                .build()
        );

        // seed floorplan
        floorplan = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan()
                .withName("Stage Test")
                .build()
        );

        // seed artist
        artist = artistRepository.save(
            Artist.ArtistBuilder.anArtist()
                .withFirstName("Example Name")
                .withLastName("Example Name")
                .withArtistName("artistName")
                .build()
        );

        // seed one event
        event = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withCategory(CONCERT)
                .withDescription("Example Description")
                .withStartDate(LocalDate.now().minusMonths(2))
                .withEndDate(LocalDate.now().plusMonths(2))
                .withName(EVENT_NAME)
                .build()
        );
    }

    @Test
    public void givenValidEvents_whenFilteringWithNoParams_givesBackAllEvents() throws Exception {
        // add a second event
        eventRepository.save(
            Event.EventBuilder.anEvent()
                .withCategory(CONCERT)
                .withDescription("Example Description")
                .withStartDate(LocalDate.now().minusMonths(2))
                .withEndDate(LocalDate.now().plusMonths(2))
                .withName(EVENT_NAME + "1")
                .build()
        );

        MvcResult mvcResult = mockMvc.perform(get(EVENT_BASE_URI + "/upcoming/search/events"))
            .andExpect(status().isOk())
            .andReturn();

        EventResponseDto[] responseArray = objectMapper.readValue(
            mvcResult.getResponse().getContentAsString(),
            EventResponseDto[].class
        );
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        // ids from response
        List<Long> resultIds = responseList.stream()
            .map(EventResponseDto::getId)
            .toList();
        // ids from DB
        List<Long> dbIds = eventRepository.findAll().stream()
            .map(Event::getId)
            .toList();

        assertAll(
            () -> assertEquals(eventRepository.count(), responseList.size()),
            () -> assertIterableEquals(dbIds, resultIds)
        );
    }

    @Test
    @Transactional
    public void givenValidEvents_whenFilteringWithParams_givesBackFittingEvents() throws Exception {
        // add a theater event
        eventRepository.save(
            Event.EventBuilder.anEvent()
                .withCategory(THEATER)
                .withDescription("Example Description")
                .withStartDate(LocalDate.now().minusMonths(2))
                .withEndDate(LocalDate.now().plusMonths(2))
                .withName(EVENT_NAME + "1")
                .build()
        );

        MvcResult mvcResult = mockMvc.perform(
                get(EVENT_BASE_URI + "/upcoming/search/events")
                    .param("type", "Theater")
            )
            .andExpect(status().isOk())
            .andReturn();

        EventResponseDto[] responseArray = objectMapper.readValue(
            mvcResult.getResponse().getContentAsString(),
            EventResponseDto[].class
        );
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        assertAll(
            () -> assertTrue(responseList.size() < eventRepository.count()),
            () -> assertEquals("THEATER", responseList.get(0).getCategoryName()),
            () -> assertEquals(EVENT_NAME + "1", responseList.get(0).getTitle())
        );
    }

    @Test
    @Transactional
    public void givenValidEvents_whenFilteringWithNoMatches_givesEmptyList() throws Exception {
        MvcResult mvcResult = mockMvc.perform(
                get(EVENT_BASE_URI + "/upcoming/search/events")
                    .param("duration", "-100")
            )
            .andExpect(status().isOk())
            .andReturn();

        EventResponseDto[] responseArray = objectMapper.readValue(
            mvcResult.getResponse().getContentAsString(),
            EventResponseDto[].class
        );
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        assertAll(
            () -> assertTrue(responseList.isEmpty()),
            () -> assertNotEquals(eventRepository.count(), responseList.size())
        );
    }

    @Test
    @Transactional
    public void givenNoEvents_whenFiltering_givesEmptyList() throws Exception {
        eventRepository.deleteAll();

        MvcResult mvcResult = mockMvc.perform(
                get(EVENT_BASE_URI + "/upcoming/search/events")
                    .param("type", "Concert")
            )
            .andExpect(status().isOk())
            .andReturn();

        EventResponseDto[] responseArray = objectMapper.readValue(
            mvcResult.getResponse().getContentAsString(),
            EventResponseDto[].class
        );
        List<EventResponseDto> responseList = Arrays.asList(responseArray);

        assertAll(
            () -> assertEquals(0, responseList.size()),
            () -> assertTrue(responseList.isEmpty())
        );
    }

    @Test
    public void givenAdminUser_whenCreatingValidEvent_thenEventIsCreated() throws Exception {
        // fresh db
        eventRepository.deleteAll();

        // prepare image
        byte[] imageBytes = "test image content".getBytes();
        MockMultipartFile imageFile = new MockMultipartFile(
            "imageFile", "test.jpg", MediaType.IMAGE_JPEG_VALUE, imageBytes
        );

        // build performance DTO
        CreateNewPerformanceDto perfDto = new CreateNewPerformanceDto(
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(2),
            venue.getId(),
            List.of(artist.getId()),
            floorplan.getName(),
            400L, 300L, 600L, 100L
        );
        // build event DTO
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event",
            CONCERT,
            "This is a test event description",
            List.of(perfDto),
            null,
            null
        );

        MockMultipartFile data = new MockMultipartFile(
            "eventData", "", MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );

        // admin token
        List<String> roles = List.of("ROLE_ADMIN");
        String token = jwtTokenizer.getAuthToken("admin@example.com", roles);

        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(data)
                .file(imageFile)
                .header(securityProperties.getAuthHeader(), token)
                .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andExpect(status().isNoContent());

        List<Event> all = eventRepository.findAll();
        assertAll(
            () -> assertEquals(1, all.size()),
            () -> assertEquals("Test Event", all.get(0).getName()),
            () -> assertEquals(CONCERT, all.get(0).getCategory()),
            () -> assertEquals("This is a test event description", all.get(0).getDescription())
        );
    }

    @Test
    public void givenNonAdminUser_whenCreatingEvent_thenForbidden() throws Exception {
        eventRepository.deleteAll();

        CreateNewPerformanceDto perfDto = new CreateNewPerformanceDto(
            LocalDateTime.now(), LocalDateTime.now().plusDays(2),
            venue.getId(), List.of(artist.getId()), floorplan.getName(),
            400L, 300L, 600L, 100L
        );
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event", CONCERT, "desc", List.of(perfDto), null, null
        );

        MockMultipartFile data = new MockMultipartFile(
            "eventData", "", MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );
        String token = jwtTokenizer.getAuthToken("user@example.com", List.of("ROLE_USER"));

        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(data)
                .header(securityProperties.getAuthHeader(), token)
                .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andExpect(status().isForbidden());

        assertTrue(eventRepository.findAll().isEmpty());
    }

    @Test
    public void givenNoAuth_whenCreatingEvent_thenUnauthorized() throws Exception {
        eventRepository.deleteAll();

        CreateNewPerformanceDto perfDto = new CreateNewPerformanceDto(
            LocalDateTime.now(), LocalDateTime.now().plusDays(2),
            venue.getId(), List.of(artist.getId()), floorplan.getName(),
            400L, 300L, 600L, 100L
        );
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event", CONCERT, "desc", List.of(perfDto), null, null
        );

        MockMultipartFile data = new MockMultipartFile(
            "eventData", "", MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );

        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(data)
                .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andExpect(status().isForbidden());

        assertTrue(eventRepository.findAll().isEmpty());
    }

    @Test
    public void givenInvalidEventData_whenCreatingEvent_thenBadRequest() throws Exception {
        eventRepository.deleteAll();

        CreateNewEventDto badDto = new CreateNewEventDto(
            null, CONCERT, "desc", List.of(), null, null
        );
        MockMultipartFile data = new MockMultipartFile(
            "eventData", "", MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(badDto)
        );
        String token = jwtTokenizer.getAuthToken("admin@example.com", List.of("ROLE_ADMIN"));

        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(data)
                .header(securityProperties.getAuthHeader(), token)
                .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andExpect(status().isBadRequest());

        assertTrue(eventRepository.findAll().isEmpty());
    }

    @Test
    public void givenEventWithImage_whenCreatingEvent_thenImageIsStored() throws Exception {
        eventRepository.deleteAll();

        byte[] img = "img".getBytes();
        MockMultipartFile imageFile = new MockMultipartFile(
            "imageFile", "i.jpg", MediaType.IMAGE_JPEG_VALUE, img
        );
        CreateNewPerformanceDto perfDto = new CreateNewPerformanceDto(
            LocalDateTime.now(), LocalDateTime.now().plusDays(2),
            venue.getId(), List.of(artist.getId()), floorplan.getName(),
            400L, 300L, 600L, 100L
        );
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event With Image", THEATER, "desc", List.of(perfDto), null, null
        );
        MockMultipartFile data = new MockMultipartFile(
            "eventData", "", MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );
        String token = jwtTokenizer.getAuthToken("admin@example.com", List.of("ROLE_ADMIN"));

        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(data).file(imageFile)
                .header(securityProperties.getAuthHeader(), token)
                .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andExpect(status().isNoContent());

        assertEquals(1, eventRepository.count());
        assertEquals("Test Event With Image", eventRepository.findAll().get(0).getName());
        assertEquals(THEATER, eventRepository.findAll().get(0).getCategory());
    }
}
