package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.TimeZone;

@Profile("generateData")
@Component
@Order(0) // Highest precedence
public class MainDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final VenueDataGenerator venueDataGenerator;
    private final EventDataGenerator eventDataGenerator;
    private final PerformanceDataGenerator performanceDataGenerator;
    private final SeatDataGenerator seatDataGenerator;
    private final ArtistDataGenerator artistDataGenerator;
    private final SeatRepository seatRepository;
    private final PerformanceRepository performanceRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final ArtistRepository artistRepository;

    @Autowired
    public MainDataGenerator(VenueDataGenerator venueDataGenerator,
                             EventDataGenerator eventDataGenerator,
                             PerformanceDataGenerator performanceDataGenerator,
                             SeatDataGenerator seatDataGenerator,
                             ArtistDataGenerator artistDataGenerator,
                             SeatRepository seatRepository,
                             PerformanceRepository performanceRepository,
                             EventRepository eventRepository,
                             VenueRepository venueRepository,
                             ArtistRepository artistRepository
                             ) {
        this.venueDataGenerator = venueDataGenerator;
        this.eventDataGenerator = eventDataGenerator;
        this.performanceDataGenerator = performanceDataGenerator;
        this.seatDataGenerator = seatDataGenerator;
        this.artistDataGenerator = artistDataGenerator;
        this.seatRepository = seatRepository;
        this.performanceRepository = performanceRepository;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.artistRepository = artistRepository;
    }

    @PostConstruct
    @Transactional
    public void generateAllData() {
        LOGGER.info("=== Starting complete data generation ===");

        // Generate in correct order
        artistDataGenerator.generateArtists();
        venueDataGenerator.generateVenues();
        eventDataGenerator.generateEvents();
        performanceDataGenerator.generatePerformances();
        seatDataGenerator.generateSeats();

        LOGGER.info("=== Data generation completed successfully ===");
        for (int i = 0; i < 2; i++) {
            LOGGER.info(seatRepository.findAll().get(0).toString());
        }
    }

    //@Transactional
    public void regenerateAllData() {
        generateAllData();
    }
}