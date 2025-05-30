package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aot.hint.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;


import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Rollback(true)
@Transactional
class MerchEndpointIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MerchProductRepository merchProductRepository;

    @Autowired
    private MerchProductService merchProductService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ObjectMapper objectMapper;

    private MerchProduct merchProductWithImage;

    @BeforeEach
    void setup() {
        merchProductRepository.deleteAll();

        Image image = new Image();
        image.setFiletype("image/jpeg");
        image.setData("TestImageData".getBytes());  // Dummy-Daten als Bild


        merchProductWithImage = new MerchProduct();
        merchProductWithImage.setName("Test Product");
        merchProductWithImage.setDescription("Test Description");
        merchProductWithImage.setPrice(1000L);
        merchProductWithImage.setReward(false);
        merchProductWithImage.setImages(List.of(image));

        merchProductRepository.save(merchProductWithImage);
        entityManager.flush();
    }

    @Test
    @WithMockUser(username = "user")
    void getImage_existingId_returnsImage() throws Exception {
        mockMvc.perform(get("/api/v1/merch/{id}/image", merchProductWithImage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType("image/jpeg"))
            .andExpect(content().bytes("TestImageData".getBytes()));
    }

    @Test
    @WithMockUser(username = "user")
    void getImage_nonExistingId_returns404() throws Exception {
        Long nonExistingId = 999999L;
        mockMvc.perform(get("/api/v1/merch/{id}/image", nonExistingId))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    public void getAllMerchProducts_ReturnsAll() throws Exception {
        // Anzahl der Produkte vor dem Test (optional)
        long countBefore = merchProductRepository.count();

        MvcResult mvcResult = mockMvc.perform(get("/api/v1/merch/all"))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);


        long countAfter = merchProductRepository.count();

        assertAll(
            () -> assertNotNull(products),
            () -> assertEquals(countAfter, products.size()),
            () -> assertTrue(products.size() > 0),
            () -> assertEquals("Test Product", products.get(0).name()),
            () -> assertEquals(countBefore, countAfter) // falls keine Änderung erwartet
        );
    }

}
