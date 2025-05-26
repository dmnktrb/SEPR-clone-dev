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
        // Block 1
        "The Rolling Stones Tour", "The Lion King (Musical)", "La Traviata (Vienna State Opera)", "Glastonbury Festival",
        // Block 2
        "Taylor Swift: The Eras Tour", "Hamilton", "The Magic Flute (Met Opera)", "Coachella",
        // Block 3
        "Beyoncé Renaissance World Tour", "Wicked", "Carmen (Royal Opera House)", "Tomorrowland",
        // Block 4
        "Ed Sheeran +-=÷× Tour", "Les Misérables", "Aida (La Scala)", "Oktoberfest",
        // Block 5
        "Coldplay: Music of the Spheres", "The Phantom of the Opera", "Tosca (Royal Opera House)", "Cannes Film Festival",
        // Block 6
        "U2: Las Vegas Residency", "Moulin Rouge! The Musical", "Madama Butterfly (Met Opera)", "Sziget Festival",
        // Block 7
        "Harry Styles: Love On Tour", "Chicago", "Don Giovanni (Vienna State Opera)", "Burning Man",
        // Block 8
        "Metallica M72 World Tour", "Aladdin (Musical)", "The Barber of Seville (Met Opera)", "Venice Biennale",
        // Block 9
        "Elton John Farewell Tour", "Book of Mormon", "Turandot (Arena di Verona)", "Roskilde Festival",
        // Block 10
        "Paul McCartney Got Back Tour", "Cats", "Rigoletto (La Scala)", "Montreux Jazz Festival",
        // Block 11
        "Adele Live at The Colosseum", "The Book of Dust – La Belle Sauvage", "Die Zauberflöte (Berlin State Opera)", "Exit Festival",
        // Block 12
        "Bruno Mars: 24K Magic Tour", "Matilda the Musical", "L'elisir d'amore (La Fenice)", "Isle of Wight Festival",
        // Block 13
        "Lady Gaga: Chromatica Ball", "The Curious Incident of the Dog in the Night-Time", "The Marriage of Figaro (Royal Opera House)", "Primavera Sound",
        // Block 14
        "Arctic Monkeys World Tour", "The Lehman Trilogy", "Pagliacci (Teatro Real)", "Rock am Ring",
        // Block 15
        "Billie Eilish: Happier Than Ever Tour", "Dear Evan Hansen", "Der Rosenkavalier (Vienna State Opera)", "Electric Daisy Carnival (EDC) Las Vegas"

    );


    private static final List<String> eventDescriptions = Arrays.asList(
        // Block 1
        "Legendary rock band performing their greatest hits",
        "Disney's award-winning musical based on the animated classic",
        "Verdi's timeless opera about love and sacrifice",
        "The world's most famous greenfield music festival in England",

        // Block 2
        "Taylor Swift's career-spanning concert experience",
        "Lin-Manuel Miranda's revolutionary hip-hop musical about Alexander Hamilton",
        "Mozart's beloved opera in a spectacular production",
        "Iconic music and arts festival in the California desert",

        // Block 3
        "Beyoncé's critically acclaimed Renaissance world tour",
        "The untold story of the witches of Oz, Broadway's biggest hit",
        "Bizet's passionate opera set in Spain",
        "The largest electronic dance music festival in the world",

        // Block 4
        "Ed Sheeran's stadium tour with innovative production",
        "Classic musical based on Victor Hugo's novel, running since 1985",
        "Verdi's grand Egyptian epic with stunning sets",
        "The world's largest Volksfest with beer, food, and music",

        // Block 5
        "Coldplay's eco-friendly world tour with stunning visuals",
        "Andrew Lloyd Webber's iconic musical about the Paris Opera House",
        "Puccini's dramatic opera set in Rome",
        "Prestigious international film festival on the French Riviera",

        // Block 6
        "U2's groundbreaking residency at The Sphere in Las Vegas",
        "Broadway musical based on the 2001 film featuring pop hits",
        "Puccini's heartbreaking tale of love and loss",
        "One of Europe's largest music and cultural festivals",

        // Block 7
        "Harry Styles' global tour featuring his latest album",
        "Long-running Broadway musical about murder and show business",
        "Mozart's brilliant dramma giocoso",
        "The unique community experience in Nevada's Black Rock Desert",

        // Block 8
        "Metallica's two-night concert experience in each city",
        "Disney's magical musical based on the animated classic",
        "Rossini's comic opera masterpiece",
        "International art exhibition held every two years in Venice",

        // Block 9
        "Elton John's final tour after 50+ years of performing",
        "Irreverent musical comedy from South Park creators",
        "Puccini's final opera featuring 'Nessun dorma'",
        "One of the largest music festivals in Northern Europe",

        // Block 10
        "Paul McCartney performing Beatles classics and solo hits",
        "Andrew Lloyd Webber's musical based on T.S. Eliot's poems",
        "Verdi's tragic opera about a cursed jester",
        "Legendary music festival on the shores of Lake Geneva",

        // Block 11
        "Grammy-winning singer performing an intimate residency in Las Vegas",
        "Stage adaptation of Philip Pullman’s prequel to His Dark Materials",
        "Mozart’s timeless opera in the iconic Berlin State Opera",
        "Serbian music festival known for its eclectic lineup and fortress setting",

        // Block 12
        "Bruno Mars brings funk and soul to life on his global tour",
        "Charming musical about a brilliant young girl with telekinetic powers",
        "Donizetti’s romantic comedy set in an Italian village",
        "Historic UK rock festival held on an island with legendary lineups",

        // Block 13
        "Lady Gaga’s electrifying world tour celebrating her Chromatica album",
        "A powerful story of a teenager with autism navigating the world",
        "Mozart's witty opera full of love, betrayal, and forgiveness",
        "Trendy Barcelona music festival featuring indie and electronic acts",

        // Block 14
        "British rock band tours globally with hits and new releases",
        "A sweeping family drama tracing the history of capitalism",
        "Leoncavallo’s intense opera about jealousy and betrayal",
        "Germany’s massive rock and metal festival in Nürburgring",

        // Block 15
        "Billie Eilish’s global tour of raw emotion and powerful visuals",
        "Emotional Broadway musical about identity and connection",
        "Strauss’s luxurious opera filled with comedy and nostalgia",
        "One of the largest electronic dance festivals in North America"

    );


    private static final int NUMBER_OF_EVENTS_TO_GENERATE = 40;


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

            //those in next month
            for (int i = NUMBER_OF_EVENTS_TO_GENERATE; i < NUMBER_OF_EVENTS_TO_GENERATE + 20; i++) {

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
                    .withStartDate(LocalDate.now().plusMonths(ThreadLocalRandom.current().nextInt(1, 2)))
                    .withEndDate(LocalDate.now().plusMonths(ThreadLocalRandom.current().nextInt(3, 4)))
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