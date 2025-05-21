package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleVenueDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;

import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.VENUE_BASE_URI;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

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

import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class VenueEndPointIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final static String VENUE_NAME = "Venue_name";

    @BeforeEach
    public void setup() {
        performanceRepository.deleteAll();
        venueRepository.deleteAll();
        Venue venue = Venue.VenueBuilder.aVenue()
            .withName(VENUE_NAME)
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        venueRepository.save(venue);
    }


    @Test
    public void givenNothing_whenFilteringForVenues_thenReturnNothing() throws Exception {
        venueRepository.deleteAll();

        MvcResult mvcResult = mockMvc.perform(get(VENUE_BASE_URI + "/search")
                .param("city", "Vienna")
                .param("country", "Austria")
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SimpleVenueDto[] responseArray = objectMapper.readValue(jsonResponse, SimpleVenueDto[].class);
        List<SimpleVenueDto> responseList = Arrays.asList(responseArray);

        assertAll(
            () -> assertTrue(responseList.isEmpty()),
            () -> assertEquals(venueRepository.count(), responseList.size())
        );
    }

    @Test
    public void givenVenues_whenFilteringForVenuesWithoutParams_thenReturnAllVenue() throws Exception {
        Venue venue1 = venueRepository.save(Venue.VenueBuilder.aVenue()
            .withName("VENUE_NAME1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build()
        );

        Venue venue2 = venueRepository.getVenueByName(VENUE_NAME);

        MvcResult mvcResult = mockMvc.perform(get(VENUE_BASE_URI + "/search"))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SimpleVenueDto[] responseArray = objectMapper.readValue(jsonResponse, SimpleVenueDto[].class);
        List<SimpleVenueDto> responseList = Arrays.asList(responseArray);

        List<String> resultNames = responseList.stream()
            .map(SimpleVenueDto::getName)
            .toList();

        List<Long> resultIds = responseList.stream()
            .map(SimpleVenueDto::getId)
            .toList();

        assertAll(
            () -> assertEquals(venueRepository.count(), responseList.size()),
            () -> assertTrue(resultNames.contains(venue1.getName())),
            () -> assertTrue(resultIds.contains(venue1.getId())),
            () -> assertTrue(resultIds.contains(venue2.getId())),
            () -> assertTrue(resultNames.contains(venue2.getName()))
        );
    }

    @Test
    public void givenVenues_whenFilteringForVenuesWithValidParams_thenReturnFittingVenue() throws Exception {
        Venue venue1 = venueRepository.save(Venue.VenueBuilder.aVenue()
            .withName("VENUE_NAME1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build()
        );

        Venue venue2 = venueRepository.getVenueByName(VENUE_NAME);

        MvcResult mvcResult = mockMvc.perform(get(VENUE_BASE_URI + "/search")
                .param("city", "Vienna")
                .param("country", "Austria")
                .param("zipCode", "1020")
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SimpleVenueDto[] responseArray = objectMapper.readValue(jsonResponse, SimpleVenueDto[].class);
        List<SimpleVenueDto> responseList = Arrays.asList(responseArray);

        List<String> resultNames = responseList.stream()
            .map(SimpleVenueDto::getName)
            .toList();

        List<Long> resultIds = responseList.stream()
            .map(SimpleVenueDto::getId)
            .toList();

        assertAll(
            () -> assertNotEquals(venueRepository.count(), responseList.size()),
            () -> assertTrue(resultNames.contains(venue1.getName())),
            () -> assertTrue(resultIds.contains(venue1.getId())),
            () -> assertFalse(resultIds.contains(venue2.getId())),
            () -> assertFalse(resultNames.contains(venue2.getName()))
        );
    }

    @Test
    public void givenValidVenues_whenFilteringForVenuesWithInvalidParams_returnsEmptyList() throws Exception {
        Venue venue1 = venueRepository.save(Venue.VenueBuilder.aVenue()
            .withName("VENUE_NAME1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1020")
            .build()
        );

        Venue venue2 = venueRepository.getVenueByName(VENUE_NAME);

        MvcResult mvcResult = mockMvc.perform(get(VENUE_BASE_URI + "/search")
                .param("city", "Vienna")
                .param("country", "Taiwan")
                .param("zipCode", "1020")
            )
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SimpleVenueDto[] responseArray = objectMapper.readValue(jsonResponse, SimpleVenueDto[].class);
        List<SimpleVenueDto> responseList = Arrays.asList(responseArray);

        List<String> resultNames = responseList.stream()
            .map(SimpleVenueDto::getName)
            .toList();

        List<Long> resultIds = responseList.stream()
            .map(SimpleVenueDto::getId)
            .toList();

        assertAll(
            () -> assertNotEquals(venueRepository.count(), responseList.size()),
            () -> assertFalse(resultNames.contains(venue1.getName())),
            () -> assertFalse(resultIds.contains(venue1.getId())),
            () -> assertFalse(resultIds.contains(venue2.getId())),
            () -> assertFalse(resultNames.contains(venue2.getName())),
            () -> assertTrue(responseList.isEmpty())
        );
    }

}