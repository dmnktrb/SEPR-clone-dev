package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;

@Profile("generateData")
@Component
@Order(2)
public class EventDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_EVENTS_TO_GENERATE = 10;
    private static final String TEST_EVENT_NAME = "Test Event";
    private static final String TEST_ARTIST = "Test Artist";
    private static final String TEST_DESCRIPTION = "This is a test event description";

    private final EventRepository eventRepository;

    public EventDataGenerator(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    @PostConstruct
    public void generateEvents() {

        if (eventRepository.findAllEvents().size() > 0) {
            LOGGER.debug("events already generated");
        } else {
            LOGGER.debug("generating {} event entries", NUMBER_OF_EVENTS_TO_GENERATE);
            for (long i = 0; i < NUMBER_OF_EVENTS_TO_GENERATE; i++) {
                Event event = Event.EventBuilder.anEvent()
                    .withId(i * (-1) - 1) //start from -1 downwards
                    .withName(TEST_EVENT_NAME + " " + i)
                    .withArtist(TEST_ARTIST + " " + i)
                    .withCategory(Category.values()[(int) i % Category.values().length])
                    .withDescription(TEST_DESCRIPTION + " " + i)
                    .build();
                LOGGER.debug("saving event {}", event);
                eventRepository.save(event);
            }
        }
    }
}