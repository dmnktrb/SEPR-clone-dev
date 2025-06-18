package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Order(1)
public class MerchProductDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> PRODUCT_NAMES = Arrays.asList(
        "Tour T-Shirt",
        "Limited Edition Vinyl",
        "Artist Hoodie",
        "Signed Concert Poster",
        "Logo Snapback Cap",
        "Deluxe Album CD",
        "Logo Keychain",
        "Tour Poster",
        "Exclusive Vinyl Box Set",
        "Bandana"
    );

    private static final List<String> PRODUCT_DESCRIPTIONS = Arrays.asList(
        "Official 100% cotton tour t-shirt",
        "Limited edition colored vinyl with bonus tracks",
        "Premium quality hoodie with artist logo embroidery",
        "Poster signed by the artist after the concert",
        "Adjustable snapback cap with embroidered logo",
        "Special deluxe edition CD with bonus tracks and booklet",
        "Metal keychain with artist logo",
        "High-quality tour poster with dates and locations",
        "Collector's vinyl box set with rare tracks",
        "Official bandana with artist logo print"
    );

    private static final List<Long> PRICES = Arrays.asList(
        2500L,  // €25.00
        4500L,  // €45.00
        5500L,  // €55.00
        2000L,  // €20.00
        1800L,  // €18.00
        2200L,  // €22.00
        800L,   // €8.00
        1500L,  // €15.00
        7500L,  // €75.00
        1200L   // €12.00
    );

    private static final List<Integer> ITEMS_LEFT = Arrays.asList(
        100,
        110,
        50,
        120,
        160,
        170,
        200,
        1210,
        40,
        60
    );

    private static final List<Boolean> REWARD_STATUS = Arrays.asList(
        false, false, false, true, false, true, false, false, false, true
    );

    private static final List<MerchCategory> CATEGORIES = Arrays.asList(
        MerchCategory.CLOTHING,
        MerchCategory.VINYL,
        MerchCategory.CLOTHING,
        MerchCategory.POSTER,
        MerchCategory.ACCESSOIRE,
        MerchCategory.CD,
        MerchCategory.ACCESSOIRE,
        MerchCategory.POSTER,
        MerchCategory.VINYL,
        MerchCategory.ACCESSOIRE
    );

    static List<String> sizingList = new ArrayList<>(List.of("Small", "Medium", "Large"));

    private static final int NUMBER_OF_PRODUCTS_TO_GENERATE = PRODUCT_NAMES.size();

    private final MerchProductRepository merchProductRepository;

    @Autowired
    public MerchProductDataGenerator(MerchProductRepository merchProductRepository) {
        this.merchProductRepository = merchProductRepository;
    }

    @Transactional
    public void generateMerchProducts() {
        LOGGER.info("=== Starting merchandise products data generation ===");
        List<MerchProduct> productsToSave = new ArrayList<>();

        if (merchProductRepository.count() > 0) {
            LOGGER.info("Merchandise products already generated");
        } else {
            LOGGER.info("Generating {} merchandise products", NUMBER_OF_PRODUCTS_TO_GENERATE);

            for (int i = 0; i < NUMBER_OF_PRODUCTS_TO_GENERATE; i++) {
                MerchProduct product = MerchProduct.MerchProductBuilder.aMerchProduct()
                    .withName(PRODUCT_NAMES.get(i))
                    .withDescription(PRODUCT_DESCRIPTIONS.get(i))
                    .withItemsLeft(ITEMS_LEFT.get(i))
                    .withPrice(PRICES.get(i))
                    .withReward(REWARD_STATUS.get(i))
                    .withSigned(ThreadLocalRandom.current().nextBoolean())
                    .build();

                product.setCategory(CATEGORIES.get(i));

                if (product.getCategory() == MerchCategory.CLOTHING) {
                    product.setSizing(sizingList);
                }

                LOGGER.debug("Saving merchandise product: {}", product.getName());
                productsToSave.add(product);
            }

            merchProductRepository.saveAll(productsToSave);
            LOGGER.info("Successfully generated {} merchandise products", NUMBER_OF_PRODUCTS_TO_GENERATE);
        }
    }
}