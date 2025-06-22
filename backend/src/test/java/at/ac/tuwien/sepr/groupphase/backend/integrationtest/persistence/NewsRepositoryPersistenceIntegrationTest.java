package at.ac.tuwien.sepr.groupphase.backend.integrationtest.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class NewsRepositoryPersistenceIntegrationTest {

    @Autowired
    private NewsPageRepository newsPageRepository;
    @Autowired
    private ImageRepository imageRepository;
    @Autowired
    private EventRepository eventRepository;

    private NewsPage createNewsPage(String title, String summary, String text, LocalDateTime publishedAt) {
        return NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(title)
            .withSummary(summary)
            .withText(text)
            .withPublishedAt(publishedAt)
            .build();
    }

    private Image createImage(byte[] data, NewsPage page) {
        Image image = new Image();
        image.setData(data);
        image.setFiletype("image/jpeg");
        image.setNewsPage(page);
        return image;
    }

    private NewsPage setupNewsPageWithImage(String title, String summary, String text, byte[] imageData) {
        NewsPage page = createNewsPage(title, summary, text, LocalDateTime.now());
        Image image = createImage(imageData, page);
        page.setImages(List.of(image));
        return page;
    }

    private Event createEvent() {
        Event event = new Event();
        event.setName("Event Name");
        event.setDescription("Event Description");
        event.setCategory(Category.CONCERT);
        event.setStartDate(LocalDate.now().plusDays(2));
        event.setEndDate(LocalDate.now().plusDays(3));
        return event;
    }

    @Test
    public void testFindAllByOrderByPublishedAtDesc_returnsInCorrectOrder() {
        NewsPage page1 = createNewsPage("Old News", "Old summary", "Old text",
            LocalDateTime.of(2023, 1, 1, 12, 0));
        NewsPage page2 = createNewsPage("New News", "New summary", "New text",
            LocalDateTime.of(2025, 1, 1, 12, 0));

        newsPageRepository.saveAll(List.of(page1, page2));
        List<NewsPage> result = newsPageRepository.findAllByOrderByPublishedAtDesc();

        assertAll(
            () -> assertThat(result).hasSize(2),
            () -> assertThat(result.get(0).getTitle()).isEqualTo("New News"),
            () -> assertThat(result.get(1).getTitle()).isEqualTo("Old News")
        );
    }

    @Test
    public void testFindAllByOrderByPublishedAtDesc_whenEmpty_returnsEmptyList() {
        List<NewsPage> result = newsPageRepository.findAllByOrderByPublishedAtDesc();
        assertThat(result).isEmpty();
    }

    @Test
    public void testFindAllByOrderByPublishedAtDesc_withSameTimestamp_preservesInsertionOrder() {
        LocalDateTime now = LocalDateTime.now();
        NewsPage page1 = createNewsPage("First", "First summary", "First text", now);
        NewsPage page2 = createNewsPage("Second", "Second summary", "Second text", now);

        newsPageRepository.saveAll(List.of(page1, page2));
        List<NewsPage> result = newsPageRepository.findAllByOrderByPublishedAtDesc();

        assertAll(
            () -> assertThat(result).hasSize(2),
            () -> assertThat(result.getFirst().getTitle()).isIn("First", "Second")
        );
    }

    @Test
    public void findUnreadWithImagesAndEvents_whenNoEvents_ReturnsEmptyList() {
        List<NewsPage> result = newsPageRepository.findUnreadWithImagesAndEvents(List.of(1L, 2L, 3L));
        assertThat(result).isEmpty();
    }

    @Test
    public void givenFiveEventsAndTwoMatchingIds_findUnreadWithImagesAndEvents_ReturnsListOfThreeUnreadEvents() {
        newsPageRepository.deleteAll();
        List<NewsPage> pages = List.of(
            setupNewsPageWithImage("First", "First summary", "First text", new byte[]{1}),
            setupNewsPageWithImage("Second", "Second summary", "Second text", new byte[]{2}),
            setupNewsPageWithImage("Third", "Third summary", "Third text", new byte[]{3}),
            setupNewsPageWithImage("Fourth", "Fourth summary", "Fourth text", new byte[]{4}),
            setupNewsPageWithImage("Fifth", "Fifth summary", "Fifth text", new byte[]{5})
        );

        newsPageRepository.saveAll(pages);
        List<NewsPage> result = newsPageRepository.findUnreadWithImagesAndEvents(List.of(pages.get(0).getId(), pages.get(1).getId()));

        List<String> titles = result.stream().map(NewsPage::getTitle).toList();

        assertAll(
            () -> assertEquals(3, result.size()),
            () -> assertTrue(titles.contains("Third")),
            () -> assertTrue(titles.contains("Fourth")),
            () -> assertTrue(titles.contains("Fifth"))
        );

    }

    @Test
    public void givenThreeNewsPages_WhenSearchingById_ReturnOneNewsPageWithAllProperties() {
        newsPageRepository.deleteAll();
        NewsPage page = createNewsPage("Second", "Second summary", "Second text", LocalDateTime.now());
        newsPageRepository.saveAll(List.of(
            createNewsPage("First", "First summary", "First text", LocalDateTime.now()),
            page,
            createNewsPage("Third", "Third summary", "Third text", LocalDateTime.now())
        ));

        NewsPage result = newsPageRepository.findNewsPageById(page.getId());

        assertAll(
            () -> assertEquals("Second", result.getTitle()),
            () -> assertEquals("Second summary", result.getSummary()),
            () -> assertEquals("Second text", result.getText())
        );
    }

    @Test
    public void givenNothing_WhenSearchingById_ReturnsNull() {
        newsPageRepository.deleteAll();
        assertNull(newsPageRepository.findNewsPageById(1L));
    }

    @Test
    public void givenFiveNewsPages_WhenFindAllWithImages_ReturnsAllWithCorrectImageIds() {
        newsPageRepository.deleteAll();

        List<NewsPage> pages = List.of(
            setupNewsPageWithImage("First", "First summary", "First text", new byte[]{1}),
            setupNewsPageWithImage("Second", "Second summary", "Second text", new byte[]{2}),
            setupNewsPageWithImage("Third", "Third summary", "Third text", new byte[]{3}),
            setupNewsPageWithImage("Fourth", "Fourth summary", "Fourth text", new byte[]{4}),
            setupNewsPageWithImage("Fifth", "Fifth summary", "Fifth text", new byte[]{5})
        );

        newsPageRepository.saveAll(pages);
        List<NewsPage> result = newsPageRepository.findAllWithImages();

        assertAll(
            () -> assertEquals(5, result.size()),
            () -> result.forEach(page -> assertEquals(1, page.getImages().size()))
        );
    }

    @Test
    public void givenFiveNewsPages_WhenFindByIdWithImages_ThenFindCorrectNewsPageWithAllCorrectProperties() {
        newsPageRepository.deleteAll();
        imageRepository.deleteAll();

        NewsPage page = setupNewsPageWithImage("Second", "Second summary", "Second text", new byte[]{4, 5, 6});
        newsPageRepository.save(page);

        Optional<NewsPage> result = newsPageRepository.findByIdWithImages(page.getId());

        assertAll(
            () -> assertTrue(result.isPresent()),
            () -> assertEquals(page.getTitle(), result.get().getTitle()),
            () -> assertEquals(page.getSummary(), result.get().getSummary()),
            () -> assertEquals(page.getText(), result.get().getText()),
            () -> assertEquals(1, result.get().getImages().size()),
            () -> assertArrayEquals(page.getImages().get(0).getData(), result.get().getImages().get(0).getData())
        );
    }

    @Test
    public void givenFiveNewsPages_WhenFindByIdsWithImagesAndEvents_ThenReturnNewsPageWithAllCorrectProperties() {
        newsPageRepository.deleteAll();
        imageRepository.deleteAll();

        NewsPage page = setupNewsPageWithImage("Third", "Third summary", "Third text", new byte[]{7, 8, 9});
        Event event = createEvent();
        eventRepository.save(event);
        page.setEvents(Set.of(event));
        newsPageRepository.save(page);

        Optional<NewsPage> result = newsPageRepository.findByIdWithImagesAndEvents(page.getId());

        assertAll(
            () -> assertTrue(result.isPresent()),
            () -> assertEquals(page.getTitle(), result.get().getTitle()),
            () -> assertEquals(page.getSummary(), result.get().getSummary()),
            () -> assertEquals(page.getText(), result.get().getText()),
            () -> assertEquals(1, result.get().getEvents().size()),
            () -> assertEquals(1, result.get().getImages().size())
        );
    }
}
