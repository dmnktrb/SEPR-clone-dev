package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;

import static at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser.Builder.anApplicationUser;
import static at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory.*;
import static org.junit.jupiter.api.Assertions.*;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class MerchServiceUnitTest {

    @Autowired
    private MerchProductService merchProductService;
    @Autowired
    private MerchProductRepository merchProductRepository;
    @Autowired
    private ArtistRepository artistRepository;
    @Autowired
    private ApplicationUserRepository applicationUserRepository;
    @Autowired
    private JdbcTemplate jdbc;

    private static final String ARTIST_NAME = "Test Artist";
    private static final String USER_EMAIL = "test@example.com";
    private static final String MERCH_NAME_1 = "Test T-Shirt";
    private static final String MERCH_NAME_2 = "Test Poster";
    private static final String MERCH_NAME_3 = "Test Mug";

    private Artist testArtist;
    private ApplicationUser testUser;
    private MerchProduct testMerch1;
    private MerchProduct testMerch2;
    private MerchProduct testMerch3;

    @BeforeEach
    public void setup() {
        clearRepositories();
        setupTestData();
    }

    private void clearRepositories() {
        // Clear join tables first to avoid FK violations
        merchProductRepository.deleteAll();
        artistRepository.deleteAll();
        applicationUserRepository.deleteAll();
    }

    private void setupTestData() {
        testArtist = createAndSaveArtist("Test", "Artist", ARTIST_NAME);
        testUser = createAndSaveUser(USER_EMAIL, 1000); // User with 1000 loyalty points

        // Create test merchandise with different properties
        testMerch1 = createAndSaveMerchProduct(MERCH_NAME_1, "Cool T-Shirt", 2500L, false, CLOTHING, testArtist);
        testMerch2 = createAndSaveMerchProduct(MERCH_NAME_2, "Awesome Poster", 1500L, true, POSTER, testArtist);
        testMerch3 = createAndSaveMerchProduct(MERCH_NAME_3, "Coffee Mug", 800L, true, ACCESSOIRE, null);
    }

    @Test
    @Transactional
    public void filter_withoutParams_returnsAllMerch() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(null, null, null, false);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();

        assertAll(
            () -> assertEquals(3, resultList.size()),
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_1))),
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_2))),
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_3)))
        );
    }

    @Test
    @Transactional
    public void filter_withArtistName_returnsOnlyArtistMerch() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(ARTIST_NAME, null, null, false);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();

        assertAll(
            () -> assertEquals(2, resultList.size()),
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_1))),
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_2))),
            () -> assertFalse(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_3)))
        );
    }

    @Test
    @Transactional
    public void filter_withInvalidArtistName_returnsEmptyList() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto("Nonexistent Artist", null, null, false);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();

        assertTrue(resultList.isEmpty(), resultList.toString());
    }

    @Test
    @Transactional
    public void filter_withMaxPrice_returnsOnlyAffordableMerch() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(null, 1600L, null, false);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();


        assertAll(
            () -> assertEquals(2, resultList.size()),
            () -> assertFalse(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_1))), // 2500L > 1600L
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_2))), // 1500L <= 1600L
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_3))) // 800L <= 1600L
        );
    }

    @Test
    @Transactional
    public void filter_withCategory_returnsOnlyMatchingCategory() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(null, null, "CLOTHING", false);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();

        assertAll(
            () -> assertEquals(1, resultList.size()),
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_1))),
            () -> assertFalse(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_2))),
            () -> assertFalse(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_3)))
        );
    }

    @Test
    @Transactional
    public void filter_withRewardFilter_returnsOnlyRewards() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(null, null, null, true);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();

        assertAll(
            () -> assertEquals(2, resultList.size()),
            () -> assertFalse(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_1))), // not a reward
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_2))), // is a reward
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_3))) // is a reward
        );
    }

    @Test
    @Transactional
    public void filter_withUserEmailAndReward_considersUserLoyaltyPoints() throws ValidationException {
        // Create expensive reward merchandise that user can't afford
        MerchProduct expensiveReward = createAndSaveMerchProduct("Expensive Item", "Very expensive",
            1500L, true, ACCESSOIRE, testArtist);

        SearchForMerchDto search = new SearchForMerchDto(null, null, null, true);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, USER_EMAIL);
        List<MerchInfoDto> resultList = result.toList();

        // User has 1000 points, so should only see rewards they can afford
        assertAll(
            () -> assertFalse(resultList.isEmpty()),
            () -> assertTrue(resultList.stream().allMatch(m -> m.isReward())),
            () -> assertTrue(resultList.stream().noneMatch(m -> m.name().equals("Expensive Item")))
        );
    }

    @Test
    @Transactional
    public void filter_withMultipleFilters_returnsCorrectResults() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(ARTIST_NAME, 2000L, "POSTER", false);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();

        assertAll(
            () -> assertEquals(1, resultList.size()),
            () -> assertTrue(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_2))),
            () -> assertFalse(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_1))), // wrong category
            () -> assertFalse(resultList.stream().anyMatch(m -> m.name().equals(MERCH_NAME_3))) // no artist
        );
    }

    @Test
    @Transactional
    public void filter_withNonexistentUser_handlesGracefully() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(null, null, null, true);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, "nonexistent@email.com");
        List<MerchInfoDto> resultList = result.toList();

        // Should still return rewards, just without considering user points
        assertAll(
            () -> assertFalse(resultList.isEmpty()),
            () -> assertTrue(resultList.stream().allMatch(m -> m.isReward()))
        );
    }

    @Test
    @Transactional
    public void filter_withInvalidCategory_throwsValidationException() {
        SearchForMerchDto search = new SearchForMerchDto(null, null, "INVALID_CATEGORY", false);

        assertThrows(ValidationException.class, () -> {
            merchProductService.getMerchProductsByFilters(search, null).toList();
        });
    }

    @Test
    @Transactional
    public void filter_withVeryLowMaxPrice_returnsEmptyList() throws ValidationException {
        SearchForMerchDto search = new SearchForMerchDto(null, 100L, null, false);
        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(search, null);
        List<MerchInfoDto> resultList = result.toList();

        assertTrue(resultList.isEmpty());
    }

    // --- helpers ---

    private Artist createAndSaveArtist(String firstName, String lastName, String artistName) {
        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName(firstName)
            .withLastName(lastName)
            .withArtistName(artistName)
            .build();
        return artistRepository.saveAndFlush(artist);
    }

    private ApplicationUser createAndSaveUser(String email, Integer loyaltyPoints) {
        ApplicationUser user = anApplicationUser()
            .withEmail(email)
            .withLoyaltyPoints(loyaltyPoints)
            .withFirstName("Test")
            .withLastName("User")
            .withPassword("password")
            .build();
        return applicationUserRepository.saveAndFlush(user);
    }

    private MerchProduct createAndSaveMerchProduct(String name, String description, Long price,
                                                   boolean reward, MerchCategory category, Artist artist) {
        MerchProduct merchProduct = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName(name)
            .withDescription(description)
            .withPrice(price)
            .withReward(reward)
            .withArtist(artist)
            .build();

        // Set category separately since it's not in the builder pattern in your provided code
        merchProduct.setCategory(category);

        return merchProductRepository.saveAndFlush(merchProduct);
    }
}