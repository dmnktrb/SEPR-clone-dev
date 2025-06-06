package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseMixedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;

import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import jakarta.persistence.EntityManager;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;


import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertNotNull;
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
    private ArtistRepository artistRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private MerchProductService merchProductService;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    private MerchProduct merchProductWithImage;

    private MerchProduct testMerchProduct;
    private Artist testArtist;

    private static final String MERCH_BASE_URI = "/api/v1/merch";

    @BeforeEach
    void setup() {
        applicationUserRepository.deleteAll();
        merchProductRepository.deleteAll();
        imageRepository.deleteAll();
        artistRepository.deleteAll();

        Image image = new Image();
        image.setFiletype("image/jpeg");
        image.setData("TestImageData".getBytes());  // Dummy-Daten als Bild


        merchProductWithImage = new MerchProduct();
        merchProductWithImage.setName("Test Product");
        merchProductWithImage.setDescription("Test Description");
        merchProductWithImage.setPrice(1000L);
        merchProductWithImage.setReward(true);
        merchProductWithImage.setImages(List.of(image));
        merchProductWithImage.setItemsLeft(100);

        merchProductRepository.save(merchProductWithImage);
        setupChrissi();
        entityManager.flush();

        ApplicationUser applicationUser = ApplicationUser.Builder.anApplicationUser()
            .withEmail("user@email.com")
            .withLastName("Test")
            .withFirstName("Test")
            .withPassword("123")
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(100000)
            .build();



        applicationUserRepository.save(applicationUser);

    }

    private void setupChrissi() {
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

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithPaymentCard_validRequest_returns200() throws Exception {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        long countOrdersOfTicketBefore = merchProductRepository.findAll().getFirst().getOrders().size();

        long countOrderBefore = orderRepository.count();

        List<Long> idList = new ArrayList<>();

        idList.add(merchProductRepository.findAll().getFirst().getId());

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            idList,
            validCard,
            false,
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/card")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andDo(print())
            .andExpect(status().isOk());

        long countOrderAfter = orderRepository.count();

        long countOrdersOfTicketAfter = merchProductRepository.findAll().getFirst().getOrders().size();


        assertAll(
            () -> assertTrue(countOrderAfter > countOrderBefore),
            () -> assertTrue(countOrdersOfTicketAfter > countOrdersOfTicketBefore)
        );
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithPaymentCard_merchNotFound_returns404() throws Exception {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(-99L),
            validCard,
            false,
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/card")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(value = "invalid@email.com")
    void buyMerchProductWithPaymentCard_userNotFound_returns404() throws Exception {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            validCard,
            false,
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/card")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithPaymentCard_invalidData_returns400() throws Exception {
        PaymentCardForPaymentDto invalidCard = new PaymentCardForPaymentDto(
            "John Doe",
            123467812345670L,
            12L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            invalidCard,
            false,
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/card")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithLoyaltyPoints_validRequest_returns200() throws Exception {

        long countOrdersOfTicketBefore = merchProductRepository.findAll().getFirst().getOrders().size();

        long countOrderBefore = orderRepository.count();

        List<Long> idList = new ArrayList<>();

        idList.add(merchProductRepository.findAll().getFirst().getId());

        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            idList,
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andDo(print())
            .andExpect(status().isOk());

        long countOrderAfter = orderRepository.count();

        long countOrdersOfTicketAfter = merchProductRepository.findAll().getFirst().getOrders().size();


        assertAll(
            () -> assertTrue(countOrderAfter > countOrderBefore),
            () -> assertTrue(countOrdersOfTicketAfter > countOrdersOfTicketBefore)
        );
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithLoyaltyPoints_merchNotFound_returns404() throws Exception {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(-99L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(value = "invalid@email.com")
    void buyMerchProductWithLoyaltyPoints_userNotFound_returns404() throws Exception {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithLoyaltyPoints_invalidData_returns400() throws Exception {


        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithLoyaltyPointsAndPaymentCard_validRequest_returns200() throws Exception {

        long countOrdersOfTicketBefore = merchProductRepository.findAll().getFirst().getOrders().size();

        long countOrderBefore = orderRepository.count();


        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            validCard,
            false,
            List.of(merchProductRepository.findAll().getLast().getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/mixed")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andDo(print())
            .andExpect(status().isOk());

        long countOrderAfter = orderRepository.count();

        long countOrdersOfTicketAfter = merchProductRepository.findAll().getFirst().getOrders().size();


        assertAll(
            () -> assertTrue(countOrderAfter > countOrderBefore),
            () -> assertTrue(countOrdersOfTicketAfter > countOrdersOfTicketBefore)
        );
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithLoyaltyPointsAndPaymentCard_merchNotFound_returns404() throws Exception {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(-99L),
            validCard,
            false,
            List.of(merchProductRepository.findAll().getLast().getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/mixed")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(value = "invalid@email.com")
    void buyMerchProductWithLoyaltyPointsAndPaymentCard_userNotFound_returns404() throws Exception {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            validCard,
            false,
            List.of(merchProductRepository.findAll().getLast().getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/mixed")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(value = "user@email.com")
    void buyMerchProductWithLoyaltyPointsAndPaymentCard_invalidData_returns400() throws Exception {


        PaymentCardForPaymentDto invalid = new PaymentCardForPaymentDto(
            "John Doe",
            123456812345670L,
            13L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            invalid,
            false,
            List.of(merchProductRepository.findAll().getLast().getId()),
            "Street 1",
            "City",
            "Country",
            "",
            "Doe",
            "",
            1010
        );

        mockMvc.perform(post(MERCH_BASE_URI + "/buy/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }
}

