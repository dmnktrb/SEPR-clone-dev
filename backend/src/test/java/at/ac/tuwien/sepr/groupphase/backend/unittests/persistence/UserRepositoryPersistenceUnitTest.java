package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ActiveProfiles("test")
public class UserRepositoryPersistenceUnitTest {
    @Autowired
    private ApplicationUserRepository applicationUserRepository;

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

        assertAll(
            () -> assertNotNull(user.getId(), "User ID should not be null after save"),
            () -> assertTrue(applicationUserRepository.existsByEmailIgnoreCase("john.doe@example.com")),
            () -> assertEquals("John", applicationUserRepository.findUserByEmail("john.doe@example.com").getFirstName())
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

        assertAll(
            () -> assertEquals("Johnson", updatedUser.getLastName()),
            () -> assertEquals(50, updatedUser.getLoyaltyPoints())
        );
    }

    @Test
    public void givenUserWithoutEmail_whenSave_thenThrowsException() {
        ApplicationUser user = new ApplicationUser.Builder()
            .withFirstName("NoEmail")
            .withLastName("User")
            .withPassword("password123").build();

        assertThrows(DataIntegrityViolationException.class, () -> {
            applicationUserRepository.saveAndFlush(user);
        });
    }
}
