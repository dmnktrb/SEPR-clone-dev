package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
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
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component

public class EventDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_EVENTS_TO_GENERATE = 10;
    private static final String TEST_EVENT_NAME = "Test Event";
    private static final String TEST_ARTIST = "Test Artist";
    private static final String TEST_DESCRIPTION = "This is a test event description";
    private static final String TEST_ARTIST_PREFIX = "Test Artist";

    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;

    @Autowired
    public EventDataGenerator(EventRepository eventRepository, ArtistRepository artistRepository) {
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
    }

    @Transactional
    public void generateEvents() {

        if (eventRepository.findAllTestEvents().size() > 0) {
            LOGGER.debug("events already generated");
        } else {
            LOGGER.debug("generating {} event entries", NUMBER_OF_EVENTS_TO_GENERATE);
            List<Artist> artists = artistRepository.findAll();

            for (long i = 0; i < NUMBER_OF_EVENTS_TO_GENERATE; i++) {

                List<Artist> eventArtists = Arrays.asList(
                    artists.get((int) i % artists.size()),
                    artists.get((int) (i + 1) % artists.size())
                );

                Event event = Event.EventBuilder.anEvent()
                    //.withId(i * (-1) - 1) //start from -1 downwards
                    .withName(TEST_EVENT_NAME + " " + i)
                    .withArtists(eventArtists)
                    .withCategory(Category.values()[(int) i % Category.values().length])
                    .withDescription(TEST_DESCRIPTION + " " + i)
                    .withStartDate(LocalDate.now().plusDays(10))
                    .withEndDate(LocalDate.now().plusDays(10))
                    .withVenue("Elbphilharmonie")
                    .withStageName("Großer Saal")
                    .build();
                LOGGER.debug("saving event {}", event);
                eventRepository.save(event);
            }
        }
    }
}