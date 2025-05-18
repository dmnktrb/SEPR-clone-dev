package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class NewsServiceIntegrationTest {

    @Autowired
    private NewsPageService newsPageService;

    @Autowired
    private NewsPageRepository newsPageRepository;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private EventRepository eventRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private void clearDatabase() {
        entityManager.createNativeQuery("DELETE FROM USER_READ_NEWS").executeUpdate();
        newsPageRepository.deleteAll();
        applicationUserRepository.deleteAll();
    }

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
        event.setStageName("Stage Name");
        return event;
    }

    @Test
    @Transactional
    public void givenNothing_WhenFindAllReturnsEmptyList() {
        clearDatabase();
        List<NewsPage> result = newsPageService.findAll();
        assertAll(
            () -> assertEquals(0, result.size())
        );
    }

    @Test
    @Transactional
    public void givenFiveNewsPages_WhenFindAllReturnsFivePages() {
        clearDatabase();
        List<NewsPage> pages = List.of(
            setupNewsPageWithImage("First", "First summary", "First text", new byte[]{1}),
            setupNewsPageWithImage("Second", "Second summary", "Second text", new byte[]{2}),
            setupNewsPageWithImage("Third", "Third summary", "Third text", new byte[]{3}),
            setupNewsPageWithImage("Fourth", "Fourth summary", "Fourth text", new byte[]{4}),
            setupNewsPageWithImage("Fifth", "Fifth summary", "Fifth text", new byte[]{5})
        );

        newsPageRepository.saveAll(pages);
        List<NewsPage> result = newsPageService.findAll();

        assertAll(
            () -> assertEquals(5, result.size()),
            () -> assertThat(result)
                .extracting(NewsPage::getTitle)
                .contains("First", "Second", "Third", "Fourth", "Fifth")
        );
    }

    @Test
    @Transactional
    public void givenNothing_WhenFindAllWithImages_ReturnsEmptyList() {
        clearDatabase();
        List<NewsPage> result = newsPageService.findAllWithImages();
        assertAll(
            () -> assertEquals(0, result.size())
        );
    }

    @Test
    @Transactional
    public void givenFiveNewsPages_WhenFindAllWithImages_ReturnsFivePages() {
        clearDatabase();
        List<NewsPage> pages = List.of(
            setupNewsPageWithImage("First", "First summary", "First text", new byte[]{1}),
            setupNewsPageWithImage("Second", "Second summary", "Second text", new byte[]{2}),
            setupNewsPageWithImage("Third", "Third summary", "Third text", new byte[]{3}),
            setupNewsPageWithImage("Fourth", "Fourth summary", "Fourth text", new byte[]{4}),
            setupNewsPageWithImage("Fifth", "Fifth summary", "Fifth text", new byte[]{5})
        );

        newsPageRepository.saveAll(pages);
        List<NewsPage> result = newsPageService.findAllWithImages();
        assertAll(
            () -> assertEquals(5, result.size()),
            () -> assertThat(result)
                .extracting(NewsPage::getTitle)
                .contains("First", "Second", "Third", "Fourth", "Fifth"),
            () -> result.forEach(page ->
                assertThat(page.getImages())
                    .isNotNull()
                    .hasSize(1)
                    .allSatisfy(image -> {
                        assertThat(image.getFiletype()).isEqualTo("image/jpeg");
                        assertThat(image.getData()).isNotEmpty();
                    })
            )
        );
    }

    @Test
    @Transactional
    public void givenNothing_WhenFindOneById_ThrowsException() throws ValidationException {
        clearDatabase();

        assertThrows(
            NotFoundException.class,
            () -> newsPageService.findOne(1L),
            "Expected NotFoundException when retrieving non-existing NewsPage"
        );
    }

    @Test
    @Transactional
    public void givenFiveNewsPages_WhenFindOneById_ReturnsCorrectNewsPage() throws ValidationException {
        clearDatabase();
        NewsPage expected = setupNewsPageWithImage("Target", "Target summary", "Target text", new byte[]{9});
        List<NewsPage> otherPages = new ArrayList<>(List.of(
            setupNewsPageWithImage("First", "First summary", "First text", new byte[]{1}),
            setupNewsPageWithImage("Second", "Second summary", "Second text", new byte[]{2}),
            setupNewsPageWithImage("Third", "Third summary", "Third text", new byte[]{3}),
            setupNewsPageWithImage("Fourth", "Fourth summary", "Fourth text", new byte[]{4})
        ));
        otherPages.add(expected);
        newsPageRepository.saveAll(otherPages);

        NewsPage result = newsPageService.findOne(expected.getId());

        assertAll(
            () -> assertEquals(expected.getId(), result.getId()),
            () -> assertEquals("Target", result.getTitle()),
            () -> assertEquals("Target summary", result.getSummary()),
            () -> assertEquals("Target text", result.getText()),
            () -> assertEquals(1, result.getImages().size()),
            () -> assertEquals("image/jpeg", result.getImages().get(0).getFiletype()),
            () -> assertArrayEquals(new byte[]{9}, result.getImages().get(0).getData())
        );
    }

    @Test
    @Transactional
    public void givenNothing_WhenFindOneWithImages_ThrowsException() throws ValidationException {
        clearDatabase();

        assertThrows(
            NotFoundException.class,
            () -> newsPageService.findOneWithImages(1L),
            "Expected NotFoundException when retrieving non-existing NewsPage"
        );
    }

    @Test
    @Transactional
    public void givenFiveNewsPages_WhenFindOneWithImages_ReturnsCorrectNewsPage() throws ValidationException {
        clearDatabase();
        NewsPage expected = setupNewsPageWithImage("Target", "Target summary", "Target text", new byte[]{9});
        List<NewsPage> otherPages = new ArrayList<>(List.of(
            setupNewsPageWithImage("First", "First summary", "First text", new byte[]{1}),
            setupNewsPageWithImage("Second", "Second summary", "Second text", new byte[]{2}),
            setupNewsPageWithImage("Third", "Third summary", "Third text", new byte[]{3}),
            setupNewsPageWithImage("Fourth", "Fourth summary", "Fourth text", new byte[]{4})
        ));
        otherPages.add(expected);
        newsPageRepository.saveAll(otherPages);

        NewsPage result = newsPageService.findOneWithImages(expected.getId());

        assertAll(
            () -> assertEquals(expected.getId(), result.getId()),
            () -> assertEquals("Target", result.getTitle()),
            () -> assertEquals("Target summary", result.getSummary()),
            () -> assertEquals("Target text", result.getText()),
            () -> assertEquals(1, result.getImages().size()),
            () -> assertEquals("image/jpeg", result.getImages().get(0).getFiletype()),
            () -> assertArrayEquals(new byte[]{9}, result.getImages().get(0).getData())
        );
    }

    @Test
    @Transactional
    public void givenNothing_WhenPublishingNewsPage_OneNewsPageIsCreated() throws ValidationException {
        clearDatabase();

        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(0L);
        dto.setTitle("Test News");
        dto.setSummary("Test Summary");
        dto.setText("Test Text");
        dto.setDraft(false);
        dto.setImages(List.of());
        dto.setEventIds(new Long[]{});
        dto.setPublishedAt(null);

        DetailedNewsPageDto result = newsPageService.publishNewsPage(dto);

        List<NewsPage> all = newsPageRepository.findAll();
        assertAll(
            () -> assertEquals(1, all.size()),
            () -> assertEquals("Test News", result.getTitle()),
            () -> assertEquals("Test Summary", result.getSummary()),
            () -> assertEquals("Test Text", result.getText()),
            () -> assertNotNull(result.getPublishedAt()),
            () -> assertFalse(result.isDraft())
        );
    }

    @Test
    @Transactional
    public void givenImageId_WhenFindingImage_ReturnsCorrectImage() throws ValidationException {
        clearDatabase();

        NewsPage page = setupNewsPageWithImage("News", "Summary", "Text", new byte[]{1, 2, 3});
        newsPageRepository.save(page);

        Long imageId = page.getImages().getFirst().getId();

        Image result = newsPageService.findOneImageLinkedToNewsPageByItsId(imageId);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(imageId, result.getId()),
            () -> assertArrayEquals(new byte[]{1, 2, 3}, result.getData()),
            () -> assertEquals("image/jpeg", result.getFiletype()),
            () -> assertEquals(page.getId(), result.getNewsPage().getId())
        );
    }

    @Test
    @Transactional
    public void givenNewsPageWithImages_WhenSaveChanges_ThenUpdatesCorrectly() throws ValidationException {
        clearDatabase();

        NewsPage originalPage = setupNewsPageWithImage("Original Title", "Original Summary", "Original Text", new byte[]{1});
        Image image2 = createImage(new byte[]{2}, originalPage);
        originalPage.setImages(new ArrayList<>(List.of(
            originalPage.getImages().get(0),
            image2
        )));
        newsPageRepository.save(originalPage);

        Long retainedId = originalPage.getImages().get(0).getId();
        Long newsPageId = originalPage.getId();

        Image newImage = new Image();
        newImage.setFiletype("image/jpeg");
        newImage.setData(new byte[]{9});

        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(newsPageId);
        dto.setTitle("Updated Title");
        dto.setSummary("Updated Summary");
        dto.setText("Updated Text");
        dto.setDraft(false);
        dto.setPublishedAt(originalPage.getPublishedAt());
        dto.setImages(new ArrayList<>(List.of(newImage)));

        dto.setEventIds(new Long[]{});

        DetailedNewsPageDto result = newsPageService.saveChanges(dto, new ArrayList<>(List.of(retainedId)));

        NewsPage updated = newsPageRepository.findByIdWithImages(newsPageId).orElseThrow();

        assertAll(
            () -> assertEquals("Updated Title", result.getTitle()),
            () -> assertEquals("Updated Summary", result.getSummary()),
            () -> assertEquals("Updated Text", result.getText()),
            () -> assertEquals(2, updated.getImages().size(), "Es sollten 2 Bilder vorhanden sein (1 retained, 1 neu)")
        );
    }

    @Test
    @Transactional
    public void givenNewsPage_WhenDeleteById_ThenPageIsRemoved() throws ValidationException {
        clearDatabase();

        NewsPage page = setupNewsPageWithImage("Delete me", "To be deleted", "Remove this", new byte[]{1});
        newsPageRepository.save(page);
        Long id = page.getId();

        assertThat(newsPageRepository.findById(id)).isPresent();

        newsPageService.delete(id);

        assertThat(newsPageRepository.findById(id)).isEmpty();
    }

    @Test
    @Transactional
    public void givenDraftNewsPage_WhenPublishDraft_ThenDraftIsPublished() throws ValidationException {
        clearDatabase();
        NewsPage draft = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle("Draft Title")
            .withSummary("Draft Summary")
            .withText("Draft Text")
            .withPublishedAt(LocalDateTime.now())
            .withIsDraft(true)
            .build();
        newsPageRepository.save(draft);
        Long draftId = draft.getId();
        newsPageService.publishDraft(draftId);
        NewsPage published = newsPageRepository.findById(draftId).orElseThrow();

        assertAll(
            () -> assertFalse(published.getIsDraft(), "Draft sollte auf false gesetzt sein"),
            () -> assertNotNull(published.getPublishedAt(), "publishedAt sollte gesetzt sein"),
            () -> assertEquals("Draft Title", published.getTitle())
        );
    }

    @Test
    @Transactional
    public void givenExistingImage_WhenDeleteImage_ThenImageIsRemovedAndUnlinked() throws ValidationException {
        clearDatabase();

        NewsPage page = createNewsPage("With Image", "Summary", "Text", LocalDateTime.now());
        Image image = createImage(new byte[]{1, 2, 3}, page);
        List<Image> images = new ArrayList<>();
        images.add(image);
        page.setImages(images);
        newsPageRepository.save(page);

        Long imageId = image.getId();
        Long pageId = page.getId();

        newsPageService.deleteImage(imageId);
        assertThat(imageRepository.findById(imageId)).isEmpty();

        NewsPage updatedPage = newsPageRepository.findByIdWithImages(pageId).orElseThrow();
        assertThat(updatedPage.getImages()).noneMatch(img -> img.getId()== (imageId));
    }

    @Test
    @Transactional
    public void givenNewsPageWithEvents_WhenGetEvents_ThenReturnCorrectInformation() throws ValidationException {
        clearDatabase();

        Event event = createEvent();
        eventRepository.save(event);

        NewsPage page = createNewsPage("With Event", "Summary", "Text", LocalDateTime.now());
        page.setEvents(Set.of(event));
        newsPageRepository.save(page);
        Long pageId = page.getId();

        BasicEventInfoDto[] result = newsPageService.getEvents(pageId);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(1, result.length),
            () -> assertEquals(event.getName(), result[0].title()),
            () -> assertEquals(event.getDescription(), result[0].summary()),
            () -> assertEquals(event.getId(), result[0].id())
        );
    }
}
