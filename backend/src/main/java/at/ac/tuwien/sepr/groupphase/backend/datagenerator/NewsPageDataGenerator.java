package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Profile("generateData")
@Component
public class NewsPageDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int TOTAL_AVAILABLE_IMAGES = 32;

    public static final List<String> TEST_NEWS_TITLES = Arrays.asList(
        "Sunset Music Festival Announces Star-Studded Lineup",
        "Tickets Selling Fast for Gourmet Food & Wine Expo",
        "International Theater Fest Brings Drama Downtown",
        "Lakeside Jazz Nights Returns This July",
        "Global Culture Fair Opens This Weekend",
        "Mountain Film Festival Celebrates Adventure Cinema",
        "Get Ready for the Annual Rock Valley Fest",
        "Tickets Released for Fantasy Book Convention",
        "Midnight Masquerade Ball Set for October",
        "Art & Architecture Fair Highlights Creative Innovation",
        "Folk Music Gathering Expands to Four Days",
        "CineWorld Festival to Premiere 30 New Films",
        "Harvest Feast Festival Tickets Now Available",
        "Fire & Light Festival Promises Dazzling Displays",
        "Shakespeare in the Park to Feature Guest Stars",
        "Winter Lights Festival Returns With New Attractions",
        "Electronic Beats Weekender Confirmed for August",
        "Taste the World Festival Features 20+ Nations",
        "Historic Opera Weekend Debuts with Gala Night",
        "Street Theater Fest Brings Stories to the City"

    );

    public static final List<String> TEST_NEWS_SUMMARIES = Arrays.asList(
        "This year’s Sunset Music Festival will feature world-renowned DJs and live acts.",
        "Food lovers can now book their tickets for the highly-anticipated expo downtown.",
        "A diverse lineup of theater companies from around the world will perform live.",
        "Enjoy smooth jazz under the stars every weekend this July at Lakeside Park.",
        "Celebrating cultures through music, dance, and food, the fair opens Friday.",
        "Adventure filmmakers gather to screen breathtaking documentaries and short films.",
        "Rock Valley Fest brings top rock bands and rising stars together on one stage.",
        "Fantasy fans can grab passes for author panels, book signings, and themed activities.",
        "Don your finest costume and join the magical Midnight Masquerade this fall.",
        "Explore innovative art and architecture at this weekend’s exclusive ticketed event.",
        "The beloved folk music fest adds an extra day and a new acoustic stage.",
        "CineWorld will host exclusive film premieres and discussions with directors.",
        "Sample seasonal dishes and artisan goods at the countryside’s top harvest fest.",
        "A fire show like no other returns to the plaza — tickets are limited.",
        "Outdoor performances of Shakespeare’s classics will run through the summer.",
        "Enjoy winter magic, lights, and performances — ticket sales start Monday.",
        "Three days of EDM, techno, and house with headliners from across the globe.",
        "A culinary trip around the globe with live music and cooking workshops.",
        "Experience the magic of opera in a historic setting this spring.",
        "Actors take to the streets in a dynamic open-air theater experience."

    );

    public static final List<String> TEST_NEWS_TEXTS = Arrays.asList(
        "Sunset Music Festival is back with a vibrant lineup including electronic, pop, and indie headliners. This year's edition features over 40 performers, food trucks, art installations, and a fireworks finale. ",
        "The Gourmet Food & Wine Expo will showcase award-winning chefs, regional wines, and hands-on workshops. Attendees can enjoy tasting sessions, live cooking demos, and exclusive dining experiences.",
        "The International Theater Fest welcomes renowned troupes from Italy, Japan, and Brazil. With over 25 performances and public Q&A sessions, this is a must-see for theater lovers. All performances are ticketed.",
        "Lakeside Jazz Nights brings smooth tunes to the summer air with performances by leading jazz ensembles. The event runs every Saturday evening in July, and ticket packages are available for single or all nights.",
        "Opening Friday, the Global Culture Fair includes traditional dance shows, cultural exhibits, food tastings, and hands-on workshops from over 30 countries. A limited number of early access tickets are still available.",
        "The Mountain Film Festival will showcase outdoor and extreme adventure films from around the world. Held in the scenic ridge theater, the festival includes filmmaker panels, gear demos, and nightly screenings.",
        "This year’s Rock Valley Fest promises its biggest stage yet, with rock legends and newcomers performing over three action-packed days. Fans are encouraged to purchase weekend passes early due to expected sell-out crowds.",
        "Fantasy lovers rejoice as the Fantasy Book Convention opens registration. Highlights include a costume contest, live readings, author meet-and-greets, and a medieval-themed banquet night — all ticketed and limited in space.",
        "The Midnight Masquerade Ball offers an enchanting night of dancing, live music, and theatrical performances. Masks and formal attire are required, and VIP tickets include access to the rooftop lounge.",
        "Creative minds come together at the Art & Architecture Fair, a curated showcase of modern design and interactive installations. General admission and VIP preview night tickets are now on sale.",
        "The annual Folk Music Gathering returns with an extended lineup of acoustic and traditional performances. Camping packages, single-day, and full weekend tickets are all available now.",
        "The CineWorld Festival features film premieres, director panels, and networking events across multiple theaters. Attendees can choose themed bundles or all-access passes for the full weekend.",
        "The Harvest Feast Festival offers farm-to-table tasting tents, cider samples, and rustic decor workshops. Family-friendly and full of seasonal charm, tickets are now live.",
        "Fire & Light Festival transforms the town square into a glowing spectacle of fire dancers, pyrotechnic shows, and interactive light art. Only ticket holders can access the evening shows.",
        "Shakespeare in the Park returns with nightly performances of Hamlet and A Midsummer Night’s Dream. Special guest actors and live musicians will enrich the outdoor experience. Tickets are limited.",
        "Back by popular demand, the Winter Lights Festival will feature new installations, ice sculpting, and seasonal treats. Entry is ticketed with options for general admission and family bundles.",
        "Electronic Beats Weekender features international DJs, light shows, and a silent disco zone. Hosted at the riverside warehouse, this is a 3-day party for music lovers aged 18 and up.",
        "Taste the World Festival combines food, dance, and cooking lessons with cultural storytelling. Enjoy music and meals from over 20 countries — one ticket gives access to it all.",
        "Opera returns to the historic Grand Hall with a weekend of arias, quartets, and a gala event. Attendees can choose between matinee, evening, and VIP packages for the full experience.",
        "The Street Theater Fest spreads performances across the city, with acts from puppetry to monologue. Grab a city pass for full access and behind-the-scenes artist talks."
    );

    private static final int NUMBER_OF_NEWSPAGES_TO_GENERATE = TEST_NEWS_TEXTS.size();

    private final NewsPageRepository newsPageRepository;
    private final EventRepository eventRepository;

    public NewsPageDataGenerator(NewsPageRepository newsPageRepository, EventRepository eventRepository) {
        this.newsPageRepository = newsPageRepository;
        this.eventRepository = eventRepository;
    }

    @PostConstruct
    private void generateNewsPage() {
        if (!newsPageRepository.findAll().isEmpty()) {
            LOGGER.debug("newsPage already generated");
            return;
        }

        List<Event> availableEvents = eventRepository.findAll();
        if (availableEvents.isEmpty()) {
            LOGGER.warn("No events found in database. Cannot link NewsPages to Events.");
            return;
        }

        LOGGER.debug("generating {} newsPage entries", NUMBER_OF_NEWSPAGES_TO_GENERATE);

        int imageCounter = 1;

        for (int i = 0; i < NUMBER_OF_NEWSPAGES_TO_GENERATE; i++) {
            boolean isDraft = i % 2 == 0;
            LocalDateTime publishedAt = isDraft
                ? LocalDateTime.of(LocalDate.of(LocalDate.MAX.getYear() - 1, 12, 31), LocalTime.MIDNIGHT)
                : LocalDateTime.now().plusDays(i);

            NewsPage newsPage = NewsPage.NewsPageBuilder.aNewsPage()
                .withTitle(TEST_NEWS_TITLES.get(i))
                .withSummary(TEST_NEWS_SUMMARIES.get(i))
                .withText(TEST_NEWS_TEXTS.get(i))
                .withPublishedAt(publishedAt)
                .withIsDraft(isDraft)
                .build();

            List<Image> images = new ArrayList<>();
            for (int j = 0; j < 3; j++) {
                int imageIndex = ((imageCounter - 1) % TOTAL_AVAILABLE_IMAGES) + 1;
                String imageFileName = "event" + imageIndex + ".png";

                byte[] imageBytes = loadImageBytesFromClasspath(imageFileName);

                Image image = Image.ImageBuilder.anImage()
                    .withFiletype("image/png")
                    .withData(imageBytes)
                    .withNewsPage(newsPage)
                    .build();

                images.add(image);
                imageCounter++;
            }

            newsPage.setImages(images);

            Set<Event> linkedEvents = new HashSet<>();
            linkedEvents.add(availableEvents.get(i % availableEvents.size()));
            if (availableEvents.size() > 1) {
                linkedEvents.add(availableEvents.get((i + 1) % availableEvents.size()));
            }
            newsPage.setEvents(linkedEvents);

            LOGGER.debug("saving newsPage {}", newsPage.getTitle());
            LOGGER.debug(" -> isDraft: {}, publishedAt: {}, linkedEvents: {}",
                newsPage.getIsDraft(), newsPage.getPublishedAt(), linkedEvents.stream().map(Event::getId).toList());

            newsPageRepository.save(newsPage);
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
