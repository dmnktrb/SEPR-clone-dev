package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
public class NewsRepositoryPersistenceUnitTest {

    @Autowired
    private NewsPageRepository newsPageRepository;

    private NewsPage page1;
    private NewsPage page2;

    @BeforeEach
    void setup() {
        page1 = new NewsPage();
        page1.setTitle("Title 1");
        page1.setSummary("Summary 1");
        page1.setText("Text 1");
        page1.setPublishedAt(LocalDateTime.now().minusDays(2));
        page1.setIsDraft(false);

        page2 = new NewsPage();
        page2.setTitle("Title 2");
        page2.setSummary("Summary 2");
        page2.setText("Text 2");
        page2.setPublishedAt(LocalDateTime.now());
        page2.setIsDraft(false);

        newsPageRepository.save(page1);
        newsPageRepository.save(page2);
    }

    @Test
    void givenExistingNewsPages_whenFindAllByOrderByPublishedAtDesc_thenCorrectOrderReturned() {
        List<NewsPage> result = newsPageRepository.findAllByOrderByPublishedAtDesc();
        assertEquals(2, result.size());
        assertTrue(result.get(0).getPublishedAt().isAfter(result.get(1).getPublishedAt()));
    }

    @Test
    void givenExistingId_whenFindNewsPageById_thenReturnPage() {
        NewsPage found = newsPageRepository.findNewsPageById(page1.getId());
        assertNotNull(found);
        assertEquals(page1.getTitle(), found.getTitle());
    }

    @Test
    void givenNonExistentId_whenFindNewsPageById_thenReturnNull() {
        NewsPage found = newsPageRepository.findNewsPageById(-999L);
        assertNull(found);
    }

    @Test
    void givenExistingId_whenFindByIdWithImages_thenReturnPage() {
        Optional<NewsPage> optional = newsPageRepository.findByIdWithImages(page1.getId());
        assertTrue(optional.isPresent());
        assertEquals(page1.getId(), optional.get().getId());
    }

    @Test
    void givenNonExistentId_whenFindByIdWithImages_thenReturnEmpty() {
        Optional<NewsPage> optional = newsPageRepository.findByIdWithImages(-1L);
        assertTrue(optional.isEmpty());
    }

    @Test
    void givenExistingId_whenFindByIdWithImagesAndEvents_thenReturnPage() {
        Optional<NewsPage> optional = newsPageRepository.findByIdWithImagesAndEvents(page2.getId());
        assertTrue(optional.isPresent());
        assertEquals(page2.getId(), optional.get().getId());
    }

    @Test
    void givenNonExistentId_whenFindByIdWithImagesAndEvents_thenReturnEmpty() {
        Optional<NewsPage> optional = newsPageRepository.findByIdWithImagesAndEvents(-1L);
        assertTrue(optional.isEmpty());
    }
}
