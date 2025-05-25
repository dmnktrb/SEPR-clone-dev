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
import java.util.concurrent.ThreadLocalRandom;

@Component

public class EventDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> eventNames = Arrays.asList(
        "Summer Sound Festival", "Art Basel", "CineNights Open Air", "Jazz in the Park",
        "Winter Lights", "Food & Wine Weekend", "Urban Poetry Slam", "Global Beats",
        "Street Art Days", "Mountain Echo Fest", "Digital Dreams Expo", "BookVerse Fair",
        "Folk Rhythms Night", "Moonlight Markets", "Oceanic Film Week", "Indie Game Summit",
        "Nature Photography Camp", "Tech Futures Conference", "DIY Maker Fest", "Vintage Vibes",
        "Fire & Ice Gala", "Dance Horizons", "Green Earth Gathering", "Robot Rumble",
        "Midnight Theater", "Historical Reenactment Day", "Astronomy Picnic", "Craft Beer Carnival",
        "Neon Jungle Night", "Wellness in the Wild", "Carnival of Cultures", "Sculpture by the River",
        "Sustainable Living Expo", "Fashion Forward Runway", "Experimental Soundscapes",
        "Island Beats Bash", "The Grand Masquerade", "Legends Comic Con", "Zen & Tea Retreat",
        "Lights & Shadows Fest"
    );

    private static final List<String> eventDescriptions = Arrays.asList(
        "Live music under the stars.", "Contemporary art showcase.", "Outdoor film screenings.",
        "Smooth tunes and cool vibes.", "Light installations and music.",
        "Culinary delights and tastings.", "Spoken word and rhythm.", "World music celebration.",
        "Graffiti and mural tours.", "Alpine music and nature.", "Technology meets creativity.",
        "A haven for book lovers.", "Folk music from around the world.",
        "Night shopping and street food.", "Films with oceanic themes.",
        "Celebrating indie game developers.", "Workshops in scenic landscapes.",
        "Talks on the future of tech.", "Innovation and crafts collide.",
        "Retro fashion and classic hits.", "A fiery winter spectacle.",
        "Dance styles from every corner.", "Eco-ideas and sustainable fun.",
        "Battle of bots!", "Late-night theater performances.",
        "Live-action history brought to life.", "Stargazing and space talks.",
        "Tasting local craft beers.", "A vibrant night in neon colors.",
        "Yoga, spa, and nature.", "Parade of global traditions.",
        "Sculptures along scenic trails.", "Green ideas for everyday life.",
        "Avant-garde fashion displays.", "Immersive musical experiments.",
        "Island rhythms and sea breeze.", "A night of elegance and mystery.",
        "Pop culture celebration weekend.", "Peaceful tea ceremonies and meditation.",
        "A dance of light and shadow."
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

                String imageFileName = "event" + ((i % 32) + 1) + ".png";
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
                    .withStartDate(LocalDate.now().plusDays(ThreadLocalRandom.current().nextInt(0, 1)))
                    .withEndDate(LocalDate.now().plusDays(ThreadLocalRandom.current().nextInt(3, 4)))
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