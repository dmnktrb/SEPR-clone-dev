package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;

@Profile("generateData")
@Component
public class NewsPageDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_NEWSPAGES_TO_GENERATE = 5;
    private static final String TEST_NEWS_TITLE = "Title";
    private static final String TEST_NEWS_SUMMARY = "Summary of the newsPage";
    private static final String TEST_NEWS_TEXT = "This is the text of the newsPage";

    private final NewsPageRepository newsPageRepository;

    public NewsPageDataGenerator(NewsPageRepository newsPageRepository) {
        this.newsPageRepository = newsPageRepository;
    }

    @PostConstruct
    private void generateNewsPage() {
        if (!newsPageRepository.findAll().isEmpty()) {
            LOGGER.debug("newsPage already generated");
        } else {
            LOGGER.debug("generating {} newsPage entries", NUMBER_OF_NEWSPAGES_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_NEWSPAGES_TO_GENERATE; i++) {
                boolean isDraft = i % 2 == 0;
                NewsPage newsPage = NewsPage.NewsPageBuilder.aNewsPage()
                    .withTitle(TEST_NEWS_TITLE + " " + i)
                    .withSummary(TEST_NEWS_SUMMARY + " " + i)
                    .withText(TEST_NEWS_TEXT + " " + i)
                    .withPublishedAt(LocalDateTime.now().minusMonths(i))
                    .withIsDraft(isDraft)
                    .build();
                LOGGER.debug("saving newsPage {}", newsPage);
                newsPageRepository.save(newsPage);
            }
        }
    }

}
