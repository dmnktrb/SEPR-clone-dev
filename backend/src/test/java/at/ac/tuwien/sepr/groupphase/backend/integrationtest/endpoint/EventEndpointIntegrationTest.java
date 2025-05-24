package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;

import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.EVENT_BASE_URI;
import static at.ac.tuwien.sepr.groupphase.backend.type.Category.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aot.hint.TypeReference;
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

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import java.time.LocalDate;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Rollback(true)
@Transactional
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

    private Artist artist;
    private Venue venue;
    private Floorplan floorplan;
    private Event event;

    //events with category = CONCERT
    private Event event1;
    private Event event2;
    private Event event3;
    private Event event4;
    private Event event5;
    private Event event6;
    private Event event7;
    private Event event8;
    private Event event9;
    private Event event10;
    private Event event11;

    //events with category = THEATER
    private Event event12;
    private Event event13;
    private Event event14;
    private Event event15;
    private Event event16;
    private Event event17;
    private Event event18;
    private Event event19;
    private Event event20;
    private Event event21;
    private Event event22;

    //events with category = OPERA
    private Event event23;
    private Event event24;
    private Event event25;
    private Event event26;
    private Event event27;
    private Event event28;
    private Event event29;
    private Event event30;
    private Event event31;
    private Event event32;
    private Event event33;

    //events with category = FESTIVAL
    private Event event34;
    private Event event35;
    private Event event36;
    private Event event37;
    private Event event38;
    private Event event39;
    private Event event40;
    private Event event41;
    private Event event42;
    private Event event43;
    private Event event44;


    @BeforeEach
    public void setup() {
        applicationUserRepository.deleteAll();
        newsPageRepository.deleteAll();
        performanceRepository.deleteAll();
        eventRepository.deleteAll();
        artistRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();

        venue = Venue.VenueBuilder.aVenue()
            .withName("Example")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venue = venueRepository.save(venue);

        floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test")
            .build();

        floorplan = floorplanRepository.save(floorplan);


        artist = artistRepository.save(Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name")
            .withLastName("Example Name")
            .withArtistName("artistName")
            .build()
        );


        event = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME+"djdjjdjjd")
            .build());


    }


    @Test
    @Transactional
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
    @Transactional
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
    @Transactional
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

    @Test
    public void givenAdminUser_whenCreatingValidEvent_thenEventIsCreated() throws Exception {
        //For event creation, the db should be fresh so @beforeeach has to be reset
        eventRepository.deleteAll();

        //Craete test image
        byte[] imageBytes = "test image content".getBytes();
        MockMultipartFile imageFile = new MockMultipartFile(
            "imageFile",
            "test-image.jpg",
            MediaType.IMAGE_JPEG_VALUE,
            imageBytes
        );

        //Create test Performacne
        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(2),
            venue.getId(),
            List.of(artist.getId()),
            floorplan.getName(),
            400L,
            300L,
            600L,
            100L
        );

        //Create test data
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event",
            Category.CONCERT,
            "This is a test event description",
            List.of(performanceDto),
            null, // Added later in multipart
            null  //same as image
        );

        //Data to Json
        MockMultipartFile eventDataFile = new MockMultipartFile(
            "eventData",
            "",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );

        //Admin roles
        List<String> roles = new ArrayList<>();
        roles.add("ROLE_ADMIN");

        //Request
        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(eventDataFile)
                .file(imageFile)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("admin@email.com", roles))
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isNoContent());

        List<Event> events = eventRepository.findAll();
        assertAll(
            () -> assertEquals(1, events.size()),
            () -> assertEquals("Test Event", events.get(0).getName()),
            () -> assertEquals(Category.CONCERT, events.get(0).getCategory()),
            () -> assertEquals("This is a test event description", events.get(0).getDescription())
        );
    }

    @Test
    @Transactional
    public void givenNonAdminUser_whenCreatingEvent_thenAccessDenied() throws Exception {

        //For event creation, the db should be fresh so @beforeeach has to be reset
        eventRepository.deleteAll();


        //Create test performance
        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(2),
            venue.getId(),
            List.of(artist.getId()),
            floorplan.getName(),
            400L,
            300L,
            600L,
            100L
        );

        //Create test data
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event",
            Category.CONCERT,
            "This is a test event description",
            List.of(performanceDto),
            null,
            null
        );

        //Data to Json
        MockMultipartFile eventDataFile = new MockMultipartFile(
            "eventData",
            "",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );

        //List Non-admin roles
        List<String> roles = new ArrayList<>();
        roles.add("ROLE_USER");

        //Perform the request
        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(eventDataFile)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("user@email.com", roles))
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isForbidden());

        List<Event> events = eventRepository.findAll();
        assertEquals(0, events.size());
    }

    @Test
    @Transactional
    public void givenNoAuthentication_whenCreatingEvent_thenUnauthorized() throws Exception {

        //For event creation, the db should be fresh so @beforeeach has to be reset
        eventRepository.deleteAll();


        //Create test performance
        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(2),
            venue.getId(),
            List.of(artist.getId()),
            floorplan.getName(),
            400L,
            300L,
            600L,
            100L
        );

        //Create test data
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event",
            Category.CONCERT,
            "This is a test event description",
            List.of(performanceDto),
            null,
            null
        );

        //Data to Json
        MockMultipartFile eventDataFile = new MockMultipartFile(
            "eventData",
            "",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );

        //Request
        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(eventDataFile)
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isForbidden());

        // Verify no event was created
        List<Event> events = eventRepository.findAll();
        assertEquals(0, events.size());
    }

    @Test
    @Transactional
    public void givenInvalidEventData_whenCreatingEvent_thenBadRequest() throws Exception {

        //For event creation, the db should be fresh so @beforeeach has to be reset
        eventRepository.deleteAll();


        //Create invalid event data
        CreateNewEventDto invalidEventDto = new CreateNewEventDto(
            null, //Missing name (required)
            Category.CONCERT,
            "This is a test event description",
            List.of(), //Empty list (at least one is required)
            null,
            null
        );

        //Data to Json
        MockMultipartFile eventDataFile = new MockMultipartFile(
            "eventData",
            "",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(invalidEventDto)
        );

        //List admin roles
        List<String> roles = new ArrayList<>();
        roles.add("ROLE_ADMIN");

        //Request
        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(eventDataFile)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("admin@email.com", roles))
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isBadRequest());

        List<Event> events = eventRepository.findAll();
        assertEquals(0, events.size());
    }

    @Test
    @Transactional
    public void givenEventWithImage_whenCreatingEvent_thenEventIsCreatedWithImage() throws Exception {
        //for event creation, the db should be fresh so @beforeeach has to be reset
        eventRepository.deleteAll();

        // Create test image
        byte[] imageBytes = "test image content".getBytes();
        MockMultipartFile imageFile = new MockMultipartFile(
            "imageFile",
            "test-image.jpg",
            MediaType.IMAGE_JPEG_VALUE,
            imageBytes
        );

        //Create test performance
        CreateNewPerformanceDto performanceDto = new CreateNewPerformanceDto(
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(2),
            venue.getId(),
            List.of(artist.getId()),
            floorplan.getName(),
            400L,
            300L,
            600L,
            100L
        );

        // reate test data
        CreateNewEventDto eventDto = new CreateNewEventDto(
            "Test Event With Image",
            Category.THEATER,
            "This is a test event with an image",
            List.of(performanceDto),
            null, //Added later in multipart
            null  //same as image
        );

        //Data to Json
        MockMultipartFile eventDataFile = new MockMultipartFile(
            "eventData",
            "",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(eventDto)
        );

        // List admin roles
        List<String> roles = new ArrayList<>();
        roles.add("ROLE_ADMIN");

        //Request
        mockMvc.perform(multipart(EVENT_BASE_URI)
                .file(eventDataFile)
                .file(imageFile)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken("admin@email.com", roles))
                .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isNoContent());

        List<Event> events = eventRepository.findAll();
        assertAll(
            () -> assertEquals(1, events.size()),
            () -> assertEquals("Test Event With Image", events.get(0).getName()),
            () -> assertEquals(Category.THEATER, events.get(0).getCategory())
        );
    }


}