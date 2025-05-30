package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct.MerchProductBuilder.aMerchProduct;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class MerchRepositoryPersistenceUnitTest {



    @Autowired
    private MerchProductRepository merchProductRepository;

    @Autowired
    private ArtistRepository artistRepository;


    private Artist artist1;
    private Artist artist2;
    private MerchProduct tshirt;
    private MerchProduct poster;
    private MerchProduct expensiveVinyl;
    private MerchProduct cheapSticker;
    private MerchProduct rewardProduct;

    @BeforeEach
    public void setUp() {

        artist1 = Artist.ArtistBuilder.anArtist()
            .withFirstName("John")
            .withLastName("Doe")
            .withArtistName("JohnnyDoey")
            .build();
        artistRepository.saveAndFlush(artist1);

        artist2 = Artist.ArtistBuilder.anArtist()
            .withFirstName("Jane")
            .withLastName("Smith")
            .withArtistName("JaneSmithy")
            .build();
        artistRepository.saveAndFlush(artist2);

        tshirt = aMerchProduct()
            .withName("Band T-Shirt")
            .withDescription("Official band merchandise")
            .withPrice(2500L) // 25.00 EUR in cents
            .withReward(false)
            .withArtist(artist1)
            .build();
        tshirt.setCategory(MerchCategory.CLOTHING);
        merchProductRepository.saveAndFlush(tshirt);

        poster = aMerchProduct()
            .withName("Concert Poster")
            .withDescription("Limited edition poster")
            .withPrice(1500L) // 15.00 EUR in cents
            .withReward(false)
            .withArtist(artist2)
            .build();
        poster.setCategory(MerchCategory.POSTER);
        merchProductRepository.saveAndFlush(poster);

        expensiveVinyl = aMerchProduct()
            .withName("Vinyl Record")
            .withDescription("Collector's vinyl")
            .withPrice(5000L) // 50.00 EUR in cents
            .withReward(false)
            .withArtist(artist1)
            .build();
        expensiveVinyl.setCategory(MerchCategory.VINYL);
        merchProductRepository.saveAndFlush(expensiveVinyl);

        cheapSticker = aMerchProduct()
            .withName("Logo Sticker")
            .withDescription("Small logo sticker")
            .withPrice(500L) // 5.00 EUR in cents
            .withReward(false)
            .withArtist(artist2)
            .build();
        cheapSticker.setCategory(MerchCategory.ACCESSOIRE);
        merchProductRepository.saveAndFlush(cheapSticker);

        rewardProduct = aMerchProduct()
            .withName("Reward Badge")
            .withDescription("Special reward item")
            .withPrice(300L) // 3.00 EUR in cents (30 points needed)
            .withReward(true)
            .withArtist(artist1)
            .build();
        rewardProduct.setCategory(MerchCategory.ACCESSOIRE);
        merchProductRepository.saveAndFlush(rewardProduct);
    }

    @Test
    public void findMerchProductByFilter_whenNoFilters_shouldReturnAllProducts() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, null, null, false
        );


        assertEquals(5, result.size());
        assertTrue(result.contains(tshirt));
        assertTrue(result.contains(poster));
        assertTrue(result.contains(expensiveVinyl));
        assertTrue(result.contains(cheapSticker));
        assertTrue(result.contains(rewardProduct));
    }

    @Test
    public void findMerchProductByFilter_whenFilterByArtistId_shouldReturnOnlyProductsFromThatArtistAndHigher() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            artist1.getId(), null, null, null, false
        );


        assertTrue(result.size() >= 3);
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Band T-Shirt")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Vinyl Record")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Reward Badge")));
    }

    @Test
    public void findMerchProductByFilter_whenFilterByMaxPrice_shouldReturnOnlyProductsUnderOrEqualToPrice() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, 2000L, null, null, false
        );


        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Concert Poster")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Logo Sticker")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Reward Badge")));
        assertFalse(result.stream().anyMatch(p -> p.getName().equals("Band T-Shirt")));
        assertFalse(result.stream().anyMatch(p -> p.getName().equals("Vinyl Record")));
    }

    @Test
    public void findMerchProductByFilter_whenFilterByCategory_shouldReturnOnlyProductsInThatCategory() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, MerchCategory.ACCESSOIRE, null, false
        );


        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Logo Sticker")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Reward Badge")));
    }

    @Test
    public void findMerchProductByFilter_whenOnlyAffordableRewardsTrue_shouldReturnOnlyAffordableProducts() {

        int userPoints = 400; //5000Cent = 50 Euro

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, null, userPoints, true
        );


        assertEquals(4, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Band T-Shirt")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Concert Poster")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Logo Sticker")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Reward Badge")));
    }

    @Test
    public void findMerchProductByFilter_whenOnlyAffordableRewardsTrueWithLowPoints_shouldReturnOnlyAffordableProducts() {

        int userPoints = 50; //50=500C=5Euro


        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, null, userPoints, true
        );


        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Logo Sticker")));
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Reward Badge")));
    }

    @Test
    public void findMerchProductByFilter_whenOnlyAffordableRewardsFalse_shouldIgnoreUserPoints() {

        int userPoints = 10;

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, null, userPoints, false
        );


        assertEquals(5, result.size());
    }

    @Test
    public void findMerchProductByFilter_whenCombiningMultipleFilters_shouldApplyAllFilters() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            artist1.getId(), 3000L, MerchCategory.ACCESSOIRE, null, false
        );


        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Reward Badge")));
    }

    @Test
    public void findMerchProductByFilter_whenCombiningAllFilters_shouldApplyAllFilters() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            artist1.getId(), 1000L, MerchCategory.ACCESSOIRE, 5000, true //user has 50 Euros worth of points (5000P = 500L = 50Euro
        );

        assertEquals(1, result.size(), result.toString());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Reward Badge")));
    }

    @Test
    public void findMerchProductByFilter_whenNoProductsMatchCriteria_shouldReturnEmptyList() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            artist1.getId(), 100L, MerchCategory.VINYL, null, false
        );

        assertEquals(0, result.size());
    }

    @Test
    public void findMerchProductByFilter_whenFilterByCategoryClothing_shouldReturnOnlyClothingItems() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, MerchCategory.CLOTHING, null, false
        );

        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Band T-Shirt")));
    }

    @Test
    public void findMerchProductByFilter_whenFilterByCategoryMusic_shouldReturnOnlyMusicItems() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, MerchCategory.VINYL, null, false
        );
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Vinyl Record")));
    }

    @Test
    public void findMerchProductByFilter_whenFilterByCategoryPoster_shouldReturnOnlyPosterItems() {

        List<MerchProduct> result = merchProductRepository.findMerchProductByFilter(
            null, null, MerchCategory.POSTER, null, false
        );

        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Concert Poster")));
    }
}