package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.PERFORMANCE_BASE_URI;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class PerformanceEndPointIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private NewsPageRepository newsPageRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private FloorplanRepository floorplanRepository;

    @Autowired
    private PaymentCardRepository paymentCardRepository;

    private final static String EVENT_NAME = "EventName";

    private final static String VENUE_NAME = "VenueName";

    @BeforeEach
    public void setup() {
        paymentCardRepository.deleteAll();
        applicationUserRepository.deleteAll();
        newsPageRepository.deleteAll();
        performanceRepository.deleteAll();
        eventRepository.deleteAll();
        artistRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();

        Venue venue = Venue.VenueBuilder.aVenue()
            .withName(VENUE_NAME)
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venueRepository.save(venue);

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("FLOORPLAN_NAME 1")
            .build();

        floorplan = floorplanRepository.save(floorplan);

        Event event = Event.EventBuilder.anEvent()
            .withName(EVENT_NAME)
            .withDescription("An evening of smooth jazz.")
            .withCategory(Category.CONCERT)
            .withStartDate(LocalDate.now().plusDays(10))
            .withEndDate(LocalDate.now().plusDays(10))
            .withPerformances(List.of())
            .build();

        eventRepository.save(event);

        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.MIN)
            .withEndDate(LocalDateTime.MAX)
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withSaleFigures(1L)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withArtists(null)
            .withStandingPrice(800L)
            .build();

        performanceRepository.save(performance);
    }

    @Test
    public void givenPerformance_whenSearchingAllPerformancesForAVenueWithInvalidId_ReturnsNotFound() throws Exception {
        mockMvc.perform(get(PERFORMANCE_BASE_URI + "/search/venues")
                .param("venueId", "-100")
            )
            .andExpect(status().isNotFound());
    }

    @Test
    public void givenVenuesAndPerformances_whenSearchingForPerformancesInVenue_ReturnsCorrectPerformances() throws Exception {
        Venue venue = venueRepository.save(Venue.VenueBuilder.aVenue()
            .withName("Test Venue 1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build()
        );

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("FLOORPLAN_NAME")
            .build();

        floorplan = floorplanRepository.save(floorplan);

        Event event = Event.EventBuilder.anEvent()
            .withName(EVENT_NAME + "1")
            .withDescription("An evening of smooth jazz.")
            .withCategory(Category.CONCERT)
            .withStartDate(LocalDate.now().plusDays(10))
            .withEndDate(LocalDate.now().plusDays(10))
            .withPerformances(List.of())
            .build();

        eventRepository.save(event);

        Performance performance = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.MIN)
            .withEndDate(LocalDateTime.MAX)
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withSaleFigures(1L)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withArtists(null)
            .withStandingPrice(800L)
            .build()
        );

        MvcResult mvcResult = mockMvc.perform(get(PERFORMANCE_BASE_URI + "/search/venues")
                .param("venueId", String.valueOf(venue.getId()))
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SimplePerformanceDto[] responseArray = objectMapper.readValue(jsonResponse, SimplePerformanceDto[].class);
        List<SimplePerformanceDto> responseList = Arrays.asList(responseArray);

        List<Long> resultIds = responseList.stream()
            .map(SimplePerformanceDto::getId)
            .toList();

        assertAll(
            () -> assertNotEquals(responseList.size(), performanceRepository.count()),
            () -> assertTrue(resultIds.contains(performance.getId()))
        );
    }

    @Test
    public void givenVenueWithoutPerformances_whenSearchingForAllPerformancesInVenue_returnsEmptyList() throws Exception {
        performanceRepository.deleteAll();

        Venue venue = venueRepository.getVenueByName(VENUE_NAME);

        MvcResult mvcResult = mockMvc.perform(get(PERFORMANCE_BASE_URI + "/search/venues")
                .param("venueId", String.valueOf(venue.getId()))
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SimplePerformanceDto[] responseArray = objectMapper.readValue(jsonResponse, SimplePerformanceDto[].class);
        List<SimplePerformanceDto> responseList = Arrays.asList(responseArray);


        assertTrue(responseList.isEmpty());
    }

    @Test
    public void givenPerformance_whenSearchingAllPerformancesForAEventWithInvalidId_ReturnsNotFound() throws Exception {
        mockMvc.perform(get(PERFORMANCE_BASE_URI + "/search/events")
                .param("eventId", "-100")
            )
            .andExpect(status().isNotFound());
    }

    @Test
    public void givenEventsAndPerformances_whenSearchingForPerformancesInEvent_ReturnsCorrectPerformances() throws Exception {
        Venue venue = venueRepository.save(Venue.VenueBuilder.aVenue()
            .withName("Test Venue 1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build()
        );

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("FLOORPLAN_NAME")
            .build();

        floorplan = floorplanRepository.save(floorplan);

        Event event = Event.EventBuilder.anEvent()
            .withName(EVENT_NAME + "1")
            .withDescription("An evening of smooth jazz.")
            .withCategory(Category.CONCERT)
            .withStartDate(LocalDate.now().plusDays(10))
            .withEndDate(LocalDate.now().plusDays(10))
            .withPerformances(List.of())
            .build();

        eventRepository.save(event);

        Performance performance = performanceRepository.save(Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.MIN)
            .withEndDate(LocalDateTime.MAX)
            .withEvent(event)
            .withVenue(venue)
            .withFloorplan(floorplan)
            .withSaleFigures(1L)
            .withStandardPrice(1000L)
            .withEconomicalPrice(900L)
            .withVipPrice(2000L)
            .withArtists(null)
            .withStandingPrice(800L)
            .build()
        );

        MvcResult mvcResult = mockMvc.perform(get(PERFORMANCE_BASE_URI + "/search/events")
                .param("eventId", event.getId().toString())
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SimplePerformanceDto[] responseArray = objectMapper.readValue(jsonResponse, SimplePerformanceDto[].class);
        List<SimplePerformanceDto> responseList = Arrays.asList(responseArray);

        List<Long> resultIds = responseList.stream()
            .map(SimplePerformanceDto::getId)
            .toList();

        List<Performance> eventPerformances = event.getPerformances();


        assertAll(
            () -> assertNotEquals(responseList.size(), performanceRepository.count()),
            () -> assertTrue(resultIds.contains(performance.getId()))
        );
    }

}