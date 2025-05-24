package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component

public class EventDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> eventNames = Arrays.asList(
        "Summer Sound Festival",
        "Art Basel",
        "CineNights Open Air",
        "Jazz in the Park",
        "Winter Lights",
        "Food & Wine Weekend",
        "Urban Poetry Slam",
        "Global Beats",
        "Street Art Days",
        "Mountain Echo Fest"
    );

    private static final List<String> eventDescriptions = Arrays.asList(
        "Live music under the stars.",
        "Contemporary art showcase.",
        "Outdoor film screenings.",
        "Smooth tunes and cool vibes.",
        "Light installations and music.",
        "Culinary delights and tastings.",
        "Spoken word and rhythm.",
        "World music celebration.",
        "Graffiti and mural tours.",
        "Alpine music and nature."
    );

    private static final int NUMBER_OF_EVENTS_TO_GENERATE = eventDescriptions.size();

    private final EventRepository eventRepository;

    @Autowired
    public EventDataGenerator(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public void generateEvents() {
        List<Event> eventsToSave = new ArrayList<>();

        if (eventRepository.findAllTestEvents().size() > 0) {
            LOGGER.debug("events already generated");
        } else {
            LOGGER.debug("generating {} event entries", NUMBER_OF_EVENTS_TO_GENERATE);

            for (int i = 0; i < NUMBER_OF_EVENTS_TO_GENERATE; i++) {

                String imageFileName = "event" + (i + 1) + ".png";
                byte[] imageBytes = loadImageBytesFromClasspath(imageFileName);
                Blob imageBlob;
                try {
                    imageBlob = new SerialBlob(imageBytes);
                } catch (SQLException e) {
                    throw new RuntimeException("Failed to create Blob from image bytes", e);
                }


                Event event = Event.EventBuilder.anEvent()
                    .withName(eventNames.get(i))
                    .withCategory(Category.values()[(int) i % Category.values().length])
                    .withDescription(eventDescriptions.get(i))
                    .withImage(imageBlob)
                    .withStartDate(LocalDate.now().plusDays(NUMBER_OF_EVENTS_TO_GENERATE - i))
                    .withEndDate(LocalDate.now().plusDays(NUMBER_OF_EVENTS_TO_GENERATE + i + 1))
                    .withMediaType("png")
                    .build();
                LOGGER.debug("saving event {}", event);
                eventsToSave.add(event);
            }
            eventRepository.saveAll(eventsToSave);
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