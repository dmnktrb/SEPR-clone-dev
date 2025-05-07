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
        ApplicationUser user = new ApplicationUser();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john.doe@example.com");
        user.setPassword("hashedPassword123");
        user.setLoyaltyPoints(10);
        user.setAdmin(false);
        user.setBanned(false);

        applicationUserRepository.save(user);

        assertAll(
            () -> assertNotNull(user.getId(), "User ID should not be null after save"),
            () -> assertTrue(applicationUserRepository.existsByEmailIgnoreCase("john.doe@example.com")),
            () -> assertEquals("John", applicationUserRepository.findUserByEmail("john.doe@example.com").getFirstName())
        );
    }

    @Test
    public void givenSavedUser_whenUpdate_thenChangesPersist() {
        ApplicationUser user = new ApplicationUser();
        user.setFirstName("Alice");
        user.setLastName("Smith");
        user.setEmail("alice@example.com");
        user.setPassword("pw");
        user.setAdmin(false);
        user.setBanned(false);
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
        ApplicationUser user = new ApplicationUser();
        user.setFirstName("NoEmail");
        user.setLastName("User");
        user.setPassword("password123");

        assertThrows(DataIntegrityViolationException.class, () -> {
            applicationUserRepository.saveAndFlush(user);
        });
    }
}
