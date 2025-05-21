package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.EventServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@Import(EventServiceIntegrationTest.TestConfig.class)
public class EventServiceIntegrationTest {


    @Autowired
    private EventRepository eventRepositoryMock;

    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private FloorplanRepository floorplanRepository;

    @InjectMocks
    private EventService eventService;

    private final static String EVENT_NAME = "Example Event";


    @BeforeEach
    public void setup() {
        Venue venue = Venue.VenueBuilder.aVenue()
            .withName("Example")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test")
            .build();

        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name")
            .withLastName("Example Name")
            .withArtistName("artistName")
            .build();

        Event event = Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName(EVENT_NAME)
            .build();

        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now())
            .withEndDate(LocalDateTime.now().plusHours(2))
            .withEvent(event)
            .withVenue(venue)
            .withArtists(List.of(artist))
            .withSaleFigures(1L)
            .withFloorplan(floorplan)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build();

        when(eventRepositoryMock.getEventByName(EVENT_NAME)).thenReturn(event);
    }



    @TestConfiguration
    static class TestConfig {
        @Bean
        public EventRepository eventRepositoryMock() {
            return Mockito.mock(EventRepository.class);
        }

        @Bean
        public PerformanceRepository performanceRepository() {
            return Mockito.mock(PerformanceRepository.class);
        }

        @Bean
        public VenueRepository venueRepository() {
            return Mockito.mock(VenueRepository.class);
        }

        @Bean
        public ArtistRepository artistRepository() {
            return Mockito.mock(ArtistRepository.class);
        }

        @Bean
        public FloorplanRepository floorplanRepository() {
            return Mockito.mock(FloorplanRepository.class);
        }

    }
}
