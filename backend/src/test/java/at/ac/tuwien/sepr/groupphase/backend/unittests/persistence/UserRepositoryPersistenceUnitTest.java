package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ActiveProfiles("test")
public class UserRepositoryPersistenceUnitTest {
    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private NewsPageRepository newsPageRepository;

    @Test
    public void givenNothing_whenSaveUser_thenFindByIdAndEmail() {
        ApplicationUser user = new ApplicationUser.Builder()
            .withFirstName("John")
            .withLastName("Doe")
            .withEmail("john.doe@example.com")
            .withPassword("hashedPassword123")
            .withLoyaltyPoints(10)
            .withAdmin(false)
            .withBanned(false).build();

        applicationUserRepository.save(user);

        Assertions.assertAll(
            () -> Assertions.assertNotNull(user.getId(), "User ID should not be null after save"),
            () -> Assertions.assertTrue(applicationUserRepository.existsByEmailIgnoreCase("john.doe@example.com")),
            () -> Assertions.assertEquals("John", applicationUserRepository.findUserByEmail("john.doe@example.com").getFirstName())
        );
    }

    @Test
    public void givenSavedUser_whenUpdate_thenChangesPersist() {
        ApplicationUser user = new ApplicationUser.Builder()
            .withFirstName("Alice")
            .withLastName("Smith")
            .withEmail("alice@example.com")
            .withPassword("pw")
            .withAdmin(false)
            .withBanned(false).build();
        applicationUserRepository.save(user);

        user.setLastName("Johnson");
        user.setLoyaltyPoints(50);
        applicationUserRepository.save(user);

        ApplicationUser updatedUser = applicationUserRepository.findUserByEmail("alice@example.com");

        Assertions.assertAll(
            () -> Assertions.assertEquals("Johnson", updatedUser.getLastName()),
            () -> Assertions.assertEquals(50, updatedUser.getLoyaltyPoints())
        );
    }

    @Test
    public void givenUserWithoutEmail_whenSave_thenThrowsException() {
        ApplicationUser user = new ApplicationUser.Builder()
            .withFirstName("NoEmail")
            .withLastName("User")
            .withPassword("password123").build();

        Assertions.assertThrows(DataIntegrityViolationException.class, () -> {
            applicationUserRepository.saveAndFlush(user);
        });
    }

    @Test
    public void givenUserWithReadNews_whenGetReadNews_thenReturnReadNewsAsList(){
        NewsPage news = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title")
            .withSummary("Example Summary")
            .withText("Example text")
            .build();

        newsPageRepository.save(news);

        List<NewsPage> alreadyReadNews = new ArrayList<>();
        alreadyReadNews.add(newsPageRepository.findNewsPageById(news.getId()));

        ApplicationUser user = new ApplicationUser.Builder()
            .withFirstName("ReadNews")
            .withLastName("hasReadNews")
            .withPassword("iReadNews123")
            .withEmail("readNews@gmail.com")
            .withReadNews(alreadyReadNews)
            .build();

        applicationUserRepository.save(user);

        List<NewsPage> gottenReadNews = applicationUserRepository.findUserByEmail("readNews@gmail.com").getReadNews();

        Assertions.assertAll(
            () -> Assertions.assertIterableEquals(gottenReadNews, alreadyReadNews),
            () -> Assertions.assertFalse(gottenReadNews.isEmpty()),
            () -> Assertions.assertTrue(gottenReadNews.contains(news))
        );
    }

    @Test
    public void givenUserWithoutReadNews_whenMarkNewsAsReadAndGetReadNews_thenReturnReadNewsAsList(){
        NewsPage news = new NewsPage.NewsPageBuilder()
            .withPublishedAt(LocalDateTime.of(2025, 5, 10, 14, 30))
            .withTitle("Example Title")
            .withSummary("Example Summary")
            .withText("Example text")
            .build();

        newsPageRepository.save(news);

        List<NewsPage> alreadyReadNews = new ArrayList<>();
        alreadyReadNews.add(newsPageRepository.findNewsPageById(news.getId()));

        ApplicationUser user = new ApplicationUser.Builder()
            .withFirstName("ReadNews")
            .withLastName("hasReadNews")
            .withPassword("iReadNews123")
            .withEmail("readNews@gmail.com")
            .build();

        applicationUserRepository.save(user);

        user.setReadNews(alreadyReadNews);

        List<NewsPage> gottenReadNews = applicationUserRepository.findUserByEmail("readNews@gmail.com").getReadNews();

        Assertions.assertAll(
            () -> Assertions.assertIterableEquals(gottenReadNews, alreadyReadNews),
            () -> Assertions.assertFalse(gottenReadNews.isEmpty()),
            () -> Assertions.assertTrue(gottenReadNews.contains(news))
        );
    }

}
