package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByVenuesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleVenueDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.VenueService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class VenueServiceUnitTest {
    @Autowired
    private VenueService venueService;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private PerformanceRepository performanceRepository;

    private final static String VENUE_NAME = "Venue";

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
    @Transactional
    public void Filter_WithCorrectParamsAndOneVenue_GivesBackVenue() {
        SearchByVenuesDto searchByVenuesDto = new SearchByVenuesDto(VENUE_NAME, null, null, null, null);

        List<SimpleVenueDto> filter = this.venueService.filterForVenues(searchByVenuesDto);

        Venue v = venueRepository.getVenueByName(VENUE_NAME);

        Assertions.assertAll(
            () -> Assertions.assertEquals(1, filter.size()),
            () -> Assertions.assertEquals((filter.getFirst().getId()), v.getId())
        );
    }

    @Test
    @Transactional
    public void Filter_WithIncorrectParamsOneVenue_GivesBackNothing() {
        SearchByVenuesDto searchByVenuesDto = new SearchByVenuesDto("invalid", null, null, null, null);

        List<SimpleVenueDto> filter = this.venueService.filterForVenues(searchByVenuesDto);

        Assertions.assertAll(
            () -> Assertions.assertEquals(0, filter.size()),
            () -> Assertions.assertTrue(filter.isEmpty())
        );
    }

    @Test
    public void Filter_WithValidParamsAndMoreThanOneValidVenue_GivesBackAllValidVenus() {
        Venue venue1 = Venue.VenueBuilder.aVenue()
            .withName("venue 1")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 2")
            .withZipCode("1050")
            .build();

        venueRepository.save(venue1);

        Venue venue2 = Venue.VenueBuilder.aVenue()
            .withName("venue 2")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 3")
            .withZipCode("1070")
            .build();

        venueRepository.save(venue2);

        Venue venue3 = Venue.VenueBuilder.aVenue()
            .withName("venue 3")
            .withCountry("Austria")
            .withCity("Eisenstadt")
            .withStreet("Example Street 4")
            .withZipCode("1234")
            .build();

        venueRepository.save(venue3);

        SearchByVenuesDto searchByVenuesDto = new SearchByVenuesDto(null, null, "Vienna", null, null);

        List<SimpleVenueDto> filter = this.venueService.filterForVenues(searchByVenuesDto);

        Venue v = venueRepository.getVenueByName(VENUE_NAME);

        List<Long> idList = filter.stream()
            .map(SimpleVenueDto::getId)
            .toList();

        Assertions.assertAll(
            () -> Assertions.assertEquals(3, filter.size()),
            () -> Assertions.assertTrue(idList.contains(venue1.getId())),
            () -> Assertions.assertTrue(idList.contains(venue2.getId())),
            () -> Assertions.assertTrue(idList.contains(v.getId())),
            () -> Assertions.assertFalse(idList.contains(venue3.getId()))
        );
    }

}
