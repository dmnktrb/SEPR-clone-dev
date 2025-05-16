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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Profile("generateData")
@Component
public class NewsPageDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_NEWSPAGES_TO_GENERATE = 20;
    private static final int TOTAL_AVAILABLE_IMAGES = 32;
    private static final String TEST_NEWS_TITLE = "Title";
    private static final String TEST_NEWS_SUMMARY = "Summary of the newsPage";
    private static final String TEST_NEWS_TEXT = "This is the text of the newsPage";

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
                .withTitle(TEST_NEWS_TITLE + " " + i)
                .withSummary(TEST_NEWS_SUMMARY + " " + i)
                .withText(TEST_NEWS_TEXT + " " + i)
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
