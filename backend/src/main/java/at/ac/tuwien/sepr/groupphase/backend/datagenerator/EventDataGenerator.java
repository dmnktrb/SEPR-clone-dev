package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.sql.Blob;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component

public class EventDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_EVENTS_TO_GENERATE = 32;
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

                String imageFileName = "event" + (i + 1) + ".png";
                byte[] imageBytes = loadImageBytesFromClasspath(imageFileName);
                Blob imageBlob;
                try {
                    imageBlob = new SerialBlob(imageBytes);
                } catch (SQLException e) {
                    throw new RuntimeException("Failed to create Blob from image bytes", e);
                }


                Event event = Event.EventBuilder.anEvent()
                    //.withId(i * (-1) - 1) //start from -1 downwards
                    .withName(TEST_EVENT_NAME + " " + i)
                    .withArtists(eventArtists)
                    .withCategory(Category.values()[(int) i % Category.values().length])
                    .withDescription(TEST_DESCRIPTION + " " + i)
                    .withStartDate(LocalDate.now().plusDays(10).plusMonths(i))
                    .withEndDate(LocalDate.now().plusDays(10).plusMonths((i + 1)))
                    .withImage(imageBlob)
                    .withStartDate(LocalDate.now().plusDays(10))
                    .withEndDate(LocalDate.now().plusDays(10))
                    .withStageName("Großer Saal")
                    .build();
                LOGGER.debug("saving event {}", event);
                eventRepository.save(event);
            }
        }
    }

    private byte[] loadImageBytesFromClasspath(String filename) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("eventImages/" + filename)) {
            if (is == null) {
                throw new IllegalArgumentException("Image not found: " + filename);
            }
            return is.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read image: " + filename, e);
        }
    }
}