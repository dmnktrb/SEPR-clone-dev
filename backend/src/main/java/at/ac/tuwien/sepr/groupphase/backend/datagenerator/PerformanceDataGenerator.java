package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Component
@DependsOn({"venueDataGenerator", "eventDataGenerator", "artistDataGenerator"})
public class PerformanceDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    private final PerformanceRepository performanceRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final FloorplanRepository floorplanRepository;
    private final ArtistRepository artistRepository;
    private static final Random random = new Random();

    @Autowired
    public PerformanceDataGenerator(
        PerformanceRepository performanceRepository,
        VenueRepository venueRepository,
        EventRepository eventRepository,
        FloorplanRepository floorplanRepository,
        ArtistRepository artistRepository) {

        this.performanceRepository = performanceRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
        this.floorplanRepository = floorplanRepository;
        this.artistRepository = artistRepository;
    }

    @Transactional
    public void generatePerformances() {
        LOGGER.info("=== Starting complete data generation in performance ===");

        if (performanceRepository.count() > 0) {
            LOGGER.info("Performances already generated");
            return;
        }

        List<Venue> venues = venueRepository.findAll();
        List<Event> events = eventRepository.findAll();
        List<Floorplan> floorplans = floorplanRepository.findAll();
        List<Artist> artists = artistRepository.findAll();

        if (venues.isEmpty() || events.isEmpty() || floorplans.isEmpty() || artists.isEmpty()) {
            LOGGER.error("Cannot generate performances - missing venues, events, floorplans, or artists");
            return;
        }

        List<Performance> performancesToSave = new ArrayList<>();
        LOGGER.info("Generating {} performance entries", eventRepository.count() * 2);

        for (long i = 0; i < eventRepository.count() * 2; i++) { //so every event gets 2 performances
            Long randomSaleFigures = (long) (random.nextInt(10000 - 1000 + 1) + 1000);

            List<Artist> assignedArtists = new ArrayList<>();
            assignedArtists.add(artists.get((int) i % artists.size()));
            if (artists.size() > 1 && i % 3 == 0) {
                assignedArtists.add(artists.get((int) (i * 2) % artists.size()));
            }


            Event event = events.get((int) i % events.size());
            LocalDateTime eventStart = event.getStartDate().atStartOfDay();
            LocalDateTime eventEnd = event.getEndDate().atStartOfDay();

            // Calculate the duration between start and end in hours
            long eventDurationInHours = ChronoUnit.HOURS.between(eventStart, eventEnd);

            // Choose a random start offset in hours within the event's duration
            long randomStartOffset = (long) random.nextInt((int) Math.max(1, eventDurationInHours));
            LocalDateTime startDate = eventStart.plusHours(randomStartOffset).truncatedTo(ChronoUnit.HOURS);

            // Choose a random end offset after the start, still within event duration
            long maxEndOffset = ChronoUnit.HOURS.between(startDate, eventEnd);
            long randomEndOffset = 1 + (long) random.nextInt((int) Math.max(1, maxEndOffset));
            LocalDateTime endDate = startDate.plusHours(randomEndOffset).truncatedTo(ChronoUnit.HOURS);

            Performance performance = Performance.PerformanceBuilder.aPerformance()
                .withStartDate(startDate)
                .withEndDate(endDate)
                .withEvent(event)
                .withVenue(venues.get((int) i % venues.size()))
                .withSaleFigures(randomSaleFigures)
                .withEconomicalPrice(getRandomStepNumber(2000, 3000, 100) * 100)
                .withStandardPrice(getRandomStepNumber(900, 1900, 100) * 100)
                .withStandingPrice(getRandomStepNumber(50, 150, 10) * 100)
                .withVipPrice(getRandomStepNumber(4000, 5200, 100) * 100)
                .withFloorplan(floorplans.get((int) i % floorplans.size()))
                .withArtists(assignedArtists)
                .build();


            LOGGER.debug("Saving performance {}", performance);
            performancesToSave.add(performance);
        }

        performanceRepository.saveAll(performancesToSave);
        performanceRepository.flush();
    }

    public static Long getRandomStepNumber(int start, int end, int step) {
        int steps = ((end - start) / step) + 1; // Number of valid values
        int randomStep =  random.nextInt(steps); // random int from 0 to steps
        return (long) (start + (randomStep * step));
    }
}
