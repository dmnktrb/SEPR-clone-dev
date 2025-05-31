package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class MerchEndpointIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MerchProductRepository merchProductRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String MERCH_BASE_URI = "/api/v1/merch";

    private MerchProduct testMerchProduct;
    private Artist testArtist;

    @BeforeEach
    public void setup() {
        // Cleanup
        merchProductRepository.deleteAll();
        imageRepository.deleteAll();
        artistRepository.deleteAll();

        // Setup test data
        testArtist = new Artist();
        testArtist.setArtistName("Test Artist");
        artistRepository.save(testArtist);

        testMerchProduct = new MerchProduct();
        testMerchProduct.setName("Test Merch");
        testMerchProduct.setDescription("Test Description");
        testMerchProduct.setPrice(999L);
        testMerchProduct.setItemsLeft(10);
        testMerchProduct.setReward(false);
        testMerchProduct.setCategory(MerchCategory.CLOTHING);
        testMerchProduct.setSigned(true);
        testMerchProduct.setArtist(testArtist);
        testMerchProduct.setImages(List.of());

        merchProductRepository.save(testMerchProduct);
    }

    @Test
    public void givenValidId_whenGetById_thenReturnMerchProductDetailDto() throws Exception {
        // Act
        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/" + testMerchProduct.getId()))
            .andExpect(status().isOk())
            .andReturn();

        // Deserialize response
        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchProductDetailDto responseDto = objectMapper.readValue(jsonResponse, MerchProductDetailDto.class);

        // Assert
        assertAll(
            () -> assertEquals(testMerchProduct.getId(), responseDto.id()),
            () -> assertEquals(testMerchProduct.getName(), responseDto.name()),
            () -> assertEquals(testMerchProduct.getDescription(), responseDto.description()),
            () -> assertEquals(testMerchProduct.getPrice(), responseDto.price()),
            () -> assertEquals(testMerchProduct.getItemsLeft(), responseDto.itemsLeft()),
            () -> assertEquals(testMerchProduct.isReward(), responseDto.isReward()),
            () -> assertEquals(testMerchProduct.getCategory(), responseDto.category()),
            () -> assertEquals(testMerchProduct.isSigned(), responseDto.isSigned()),
            () -> assertEquals(testArtist.getArtistName(), responseDto.artistName())
        );
    }

    @Test
    public void givenInvalidId_whenGetById_thenReturn404() throws Exception {
        long invalidId = 999L;

        mockMvc.perform(get(MERCH_BASE_URI + "/" + invalidId))
            .andExpect(status().isNotFound());
    }

    @Test
    public void givenMerchWithoutArtist_whenGetById_thenReturnDtoWithEmptyArtistName() throws Exception {
        // Setup merch without artist
        MerchProduct noArtistMerch = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("No Artist Merch")
            .withDescription("No Artist Desc")
            .withPrice(1000L)
            .withArtist(null)
            .withReward(true)
            .withSigned(false)
            .withImages(List.of())
            .build();

        merchProductRepository.save(noArtistMerch);

        // Act
        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/" + noArtistMerch.getId()))
            .andExpect(status().isOk())
            .andReturn();

        // Assert
        MerchProductDetailDto responseDto = objectMapper.readValue(
            mvcResult.getResponse().getContentAsString(),
            MerchProductDetailDto.class
        );
        assertEquals("", responseDto.artistName());
    }
}