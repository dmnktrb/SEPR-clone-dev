package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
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
    private final FloorplanDataGenerator floorplanDataGenerator;
    private final ArtistDataGenerator artistDataGenerator;
    private final SeatRepository seatRepository;
    private final PerformanceRepository performanceRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final ArtistRepository artistRepository;
    private final FloorplanRepository floorplanRepository;
    private final PaymentCardDataGenerator paymentCardDataGenerator;
    private final TicketDataGenerator ticketDataGenerator;
    private final TicketRepository ticketRepository;
    private final MerchProductDataGenerator merchProductDataGenerator;

    @Autowired
    public MainDataGenerator(VenueDataGenerator venueDataGenerator,
                             EventDataGenerator eventDataGenerator,
                             PerformanceDataGenerator performanceDataGenerator,
                             FloorplanDataGenerator floorplanDataGenerator,
                             ArtistDataGenerator artistDataGenerator,
                             SeatRepository seatRepository,
                             PerformanceRepository performanceRepository,
                             EventRepository eventRepository,
                             VenueRepository venueRepository,
                             ArtistRepository artistRepository,
                             FloorplanRepository floorplanRepository,
                             PaymentCardDataGenerator paymentCardDataGenerator,
                             TicketDataGenerator ticketDataGenerator,
                             TicketRepository ticketRepository,
                             MerchProductDataGenerator merchProductDataGenerator
                             ) {
        this.venueDataGenerator = venueDataGenerator;
        this.eventDataGenerator = eventDataGenerator;
        this.performanceDataGenerator = performanceDataGenerator;
        this.floorplanDataGenerator = floorplanDataGenerator;
        this.artistDataGenerator = artistDataGenerator;
        this.seatRepository = seatRepository;
        this.performanceRepository = performanceRepository;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.artistRepository = artistRepository;
        this.floorplanRepository = floorplanRepository;
        this.paymentCardDataGenerator = paymentCardDataGenerator;
        this.ticketDataGenerator = ticketDataGenerator;
        this.ticketRepository = ticketRepository;
        this.merchProductDataGenerator = merchProductDataGenerator;
    }

    @PostConstruct
    @Transactional
    public void generateAllData() {
        LOGGER.info("=== Starting complete data generation ===");

        // Generate in correct order
        merchProductDataGenerator.generateMerchProducts();
        artistDataGenerator.generateArtists();
        venueDataGenerator.generateVenues();
        eventDataGenerator.generateEvents();
        floorplanDataGenerator.generateFloorplanWithSeats();
        performanceDataGenerator.generatePerformances();
        paymentCardDataGenerator.generatePaymentCards();
        ticketDataGenerator.generateTickets();



        LOGGER.info("=== Data generation completed successfully ===");
    }

    //@Transactional
    public void regenerateAllData() {
        generateAllData();
    }
}