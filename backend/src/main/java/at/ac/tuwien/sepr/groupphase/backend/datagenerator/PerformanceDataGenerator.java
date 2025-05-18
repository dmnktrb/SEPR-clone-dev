package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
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
import java.util.concurrent.ThreadLocalRandom;

@Component
@DependsOn({"venueDataGenerator", "eventDataGenerator"})
public class PerformanceDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_PERFORMANCES = 200;

    private final PerformanceRepository performanceRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final FloorplanRepository floorplanRepository;

    @Autowired
    public PerformanceDataGenerator(PerformanceRepository performanceRepository,
                                    VenueRepository venueRepository,
                                    EventRepository eventRepository,
                                    FloorplanRepository floorplanRepository) {
        this.performanceRepository = performanceRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
        this.floorplanRepository = floorplanRepository;
    }

    @Transactional
    public void generatePerformances() {
        LOGGER.info("=== Starting complete data generation in performance ===");
        List<Performance> performancesToSave = new ArrayList<>();

        if (performanceRepository.count() > 0) {
            LOGGER.info("Performances already generated");
        } else {
            LOGGER.info("Generating {} performance entries", NUMBER_OF_PERFORMANCES);

            List<Venue> venues = venueRepository.findAll().stream().limit(10).toList();
            List<Event> events = eventRepository.findAll().stream().limit(10).toList();
            List<Floorplan> floorplans = floorplanRepository.findAll();

            if (venues.isEmpty() || events.isEmpty()) {
                LOGGER.error("Cannot generate performances - no venues or events available");
                return;
            }


            for (long i = 0; i < NUMBER_OF_PERFORMANCES; i++) {

                Long randomSaleFigures = ThreadLocalRandom.current().nextLong(50, 10000);

                Performance performance = Performance.PerformanceBuilder.aPerformance()
                    .withStartDate(LocalDateTime.now().plusDays(i).plusMonths(i).truncatedTo(ChronoUnit.HOURS))
                    .withEndDate(LocalDateTime.now().plusDays(i).plusMonths((i + 1)).plusHours(i + 1).truncatedTo(ChronoUnit.HOURS))
                    .withEvent(events.get((int) i % events.size()))
                    .withVenue(venues.get((int) i % venues.size()))
                    .withSaleFigures(randomSaleFigures)
                    .withEconomicalPrice(3000L)
                    .withStandardPrice(1000L)
                    .withStandingPrice(100L)
                    .withVipPrice(10000L)
                    .withFloorplan(floorplans.get((int) i % floorplans.size()))
                    .build();

                LOGGER.debug("Saving performance {}", performance);
                performancesToSave.add(performance);
            }
            performanceRepository.saveAll(performancesToSave);
            performanceRepository.flush();
        }
    }
}