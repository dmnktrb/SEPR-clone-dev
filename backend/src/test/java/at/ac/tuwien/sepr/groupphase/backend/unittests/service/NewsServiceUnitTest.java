package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.time.LocalDateTime;
import java.util.List;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class NewsServiceUnitTest {
    @Autowired
    NewsPageService newsPageService;

    @Autowired
    NewsPageRepository newsPageRepository;

    @Autowired
    ApplicationUserRepository applicationUserRepository;

    private NewsPage defaultNewsPage;

    @BeforeEach
    public void setup() {
        applicationUserRepository.deleteAll();
        newsPageRepository.deleteAll();

        NewsPage news = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title")
            .withSummary("Example Summary")
            .withText("Example text")
            .build();

        defaultNewsPage = newsPageRepository.save(news);
    }

    @Test
    public void findAll_returnsAllNews() {

        NewsPage news1 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        newsPageRepository.save(news1);

        NewsPage news2 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        NewsPage news3 = newsPageRepository.findNewsPageById(defaultNewsPage.getId());

        newsPageRepository.save(news2);

        List<NewsPage> newsPages = newsPageRepository.findAll();

        Assertions.assertAll(
            () -> Assertions.assertFalse(newsPages.isEmpty()),
            () -> Assertions.assertEquals(3, newsPages.size()),
            () -> Assertions.assertTrue(newsPages.contains(news1)),
            () -> Assertions.assertTrue(newsPages.contains(news2)),
            () -> Assertions.assertTrue(newsPages.contains(news3)),
            () -> Assertions.assertIterableEquals(newsPages, newsPageRepository.findAll())
        );
    }

    @Test
    public void findUnread_withInvalidReadParameter_returnsAllNews() {
        NewsPage news1 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        newsPageRepository.save(news1);

        NewsPage news2 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        NewsPage news3 = newsPageRepository.findNewsPageById(defaultNewsPage.getId());

        newsPageRepository.save(news2);

        List<NewsPage> allNewsPages = newsPageRepository.findAll();

        Long[] longArray = new Long[]{-100L};

        List<NewsPage> gottenNewsPages = newsPageService.findUnread(longArray);

        Assertions.assertAll(
            () -> Assertions.assertIterableEquals(allNewsPages, gottenNewsPages),
            () -> Assertions.assertFalse(gottenNewsPages.isEmpty()),
            () -> Assertions.assertEquals(3, gottenNewsPages.size()),
            () -> Assertions.assertTrue(gottenNewsPages.contains(news1)),
            () -> Assertions.assertTrue(gottenNewsPages.contains(news2)),
            () -> Assertions.assertTrue(gottenNewsPages.contains(news3))
        );
    }

    @Test
    public void findUnread_withValidReadParameter_returnsAllUnreadNews() {
        NewsPage news1 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        newsPageRepository.save(news1);

        NewsPage news2 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        NewsPage news3 = newsPageRepository.findNewsPageById(defaultNewsPage.getId());

        newsPageRepository.save(news2);

        List<NewsPage> allNewsPages = newsPageRepository.findAll();

        Long[] longArray = new Long[]{news1.getId()};

        List<NewsPage> gottenNewsPages = newsPageService.findUnread(longArray);

        Assertions.assertAll(
            () -> Assertions.assertFalse(gottenNewsPages.isEmpty()),
            () -> Assertions.assertEquals(2, gottenNewsPages.size()),
            () -> Assertions.assertFalse(gottenNewsPages.contains(news1)),
            () -> Assertions.assertTrue(gottenNewsPages.contains(news2)),
            () -> Assertions.assertTrue(gottenNewsPages.contains(news3)),
            () -> Assertions.assertNotEquals(gottenNewsPages.size(), allNewsPages.size())
        );
    }

    @Test
    public void findUnread_withAllNewsIdAsRead_returnsEmptyList() {
        NewsPage news1 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        newsPageRepository.save(news1);

        NewsPage news2 = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title 1")
            .withSummary("Example Summary 1")
            .withText("Example text 1")
            .build();

        NewsPage news3 = newsPageRepository.findNewsPageById(defaultNewsPage.getId());

        newsPageRepository.save(news2);

        List<NewsPage> allNewsPages = newsPageRepository.findAll();

        Long[] longArray = new Long[allNewsPages.size()];

        int index = 0;
        for (NewsPage newsPage : allNewsPages) {
            longArray[index] = newsPage.getId();
            index++;
        }

        List<NewsPage> gottenNewsPages = newsPageService.findUnread(longArray);

        Assertions.assertAll(
            () -> Assertions.assertTrue(gottenNewsPages.isEmpty()),
            () -> Assertions.assertEquals(0, gottenNewsPages.size()),
            () -> Assertions.assertFalse(gottenNewsPages.contains(news1)),
            () -> Assertions.assertFalse(gottenNewsPages.contains(news2)),
            () -> Assertions.assertFalse(gottenNewsPages.contains(news3)),
            () -> Assertions.assertNotEquals(gottenNewsPages.size(), allNewsPages.size())
        );
    }
}
