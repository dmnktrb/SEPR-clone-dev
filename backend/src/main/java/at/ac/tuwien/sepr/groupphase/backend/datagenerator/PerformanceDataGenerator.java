package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class PerformanceDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_PERFORMANCES = 10;

    private final PerformanceRepository performanceRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;

    public PerformanceDataGenerator(PerformanceRepository performanceRepository,
                                    VenueRepository venueRepository,
                                    EventRepository eventRepository) {
        this.performanceRepository = performanceRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    @PostConstruct
    public void generatePerformances() {

        if (performanceRepository.findAllTestPerformances().size() > 0) {
            LOGGER.debug("Performances already generated");
        } else {
            LOGGER.debug("Generating {} performance entries", NUMBER_OF_PERFORMANCES);

            List<Venue> venues = venueRepository.findAllTestVenues();
            List<Event> events = eventRepository.findAllEvents();

            if (venues.isEmpty() || events.isEmpty()) {
                LOGGER.error("Cannot generate performances - no venues or events available");
                return;
            }

            for (long i = 0; i < NUMBER_OF_PERFORMANCES; i++) {

                Performance performance = Performance.PerformanceBuilder.aPerformance()
                    //.withId(i * (-1) - 1) //start from -1 downwards
                    .withDate(LocalDateTime.now().plusDays(i).truncatedTo(ChronoUnit.HOURS))
                    .withEvent(events.get((int) i % events.size()))
                    .withFloorplan(venues.get((int) i % venues.size()))
                    .withEconomicalPrice(3000L)
                    .withStandardPrice(1000L)
                    .withStandingPrice(100L)
                    .withVipPrice(10000L)
                    .build();

                LOGGER.debug("Saving performance {}", performance);
                performanceRepository.save(performance);
            }
        }
    }
}