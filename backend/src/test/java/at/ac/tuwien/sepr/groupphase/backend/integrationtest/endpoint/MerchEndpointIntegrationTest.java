package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.*;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

        applicationUser = applicationUserRepository.save(applicationUser);
        entityManager.flush();


        Order testOrder1 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withHouseNr(applicationUser.getHouseNr())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.MERCH)
                .build()
        );

        merchProductWithImage.setOrders(List.of(testOrder1));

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
    // Additional fields to add to the existing MerchEndpointIntegrationTest class:

    // Additional test data for filter tests
    private Artist rockArtist;
    private Artist jazzArtist;
    private MerchProduct expensiveTShirt;
    private MerchProduct cheapPoster;
    private MerchProduct expensiveRewardItem;
    private MerchProduct cheapRewardItem;
    private MerchProduct signedAlbum;
    private MerchProduct unsignedAlbum;
    private ApplicationUser userWithManyPoints;
    private ApplicationUser userWithFewPoints;

// Additional setup method to add to the setup() method:

    private void setupFilterTestData() {
        deleteAllData();
        // Create additional artists
        rockArtist = new Artist();
        rockArtist.setArtistName("Rock Band");
        rockArtist.setFirstName("John");
        rockArtist.setLastName("Rocker");
        artistRepository.save(rockArtist);

        jazzArtist = new Artist();
        jazzArtist.setArtistName("Jazz Master");
        jazzArtist.setFirstName("Miles");
        jazzArtist.setLastName("Davis");
        artistRepository.save(jazzArtist);

        // Create various merch products for testing filters
        expensiveTShirt = new MerchProduct();
        expensiveTShirt.setName("Expensive T-Shirt");
        expensiveTShirt.setDescription("Premium quality t-shirt");
        expensiveTShirt.setPrice(5000L); // 50 EUR
        expensiveTShirt.setReward(false);
        expensiveTShirt.setCategory(MerchCategory.CLOTHING);
        expensiveTShirt.setSigned(false);
        expensiveTShirt.setItemsLeft(5);
        expensiveTShirt.setArtist(rockArtist);
        expensiveTShirt.setImages(List.of());
        merchProductRepository.save(expensiveTShirt);

        cheapPoster = new MerchProduct();
        cheapPoster.setName("Cheap Poster");
        cheapPoster.setDescription("Affordable poster");
        cheapPoster.setPrice(500L); // 5 EUR
        cheapPoster.setReward(false);
        cheapPoster.setCategory(MerchCategory.POSTER);
        cheapPoster.setSigned(false);
        cheapPoster.setItemsLeft(20);
        cheapPoster.setArtist(jazzArtist);
        cheapPoster.setImages(List.of());
        merchProductRepository.save(cheapPoster);

        expensiveRewardItem = new MerchProduct();
        expensiveRewardItem.setName("Premium Reward Item");
        expensiveRewardItem.setDescription("Expensive reward item");
        expensiveRewardItem.setPrice(10000L); // 100 EUR = 1000 loyalty points
        expensiveRewardItem.setReward(true);
        expensiveRewardItem.setCategory(MerchCategory.CLOTHING);
        expensiveRewardItem.setSigned(true);
        expensiveRewardItem.setItemsLeft(3);
        expensiveRewardItem.setArtist(rockArtist);
        expensiveRewardItem.setImages(List.of());
        merchProductRepository.save(expensiveRewardItem);

        cheapRewardItem = new MerchProduct();
        cheapRewardItem.setName("Affordable Reward Item");
        cheapRewardItem.setDescription("Cheap reward item");
        cheapRewardItem.setPrice(1000L); // 10 EUR = 100 loyalty points
        cheapRewardItem.setReward(true);
        cheapRewardItem.setCategory(MerchCategory.POSTER);
        cheapRewardItem.setSigned(false);
        cheapRewardItem.setItemsLeft(15);
        cheapRewardItem.setArtist(jazzArtist);
        cheapRewardItem.setImages(List.of());
        merchProductRepository.save(cheapRewardItem);

        signedAlbum = new MerchProduct();
        signedAlbum.setName("Signed Album");
        signedAlbum.setDescription("Personally signed album");
        signedAlbum.setPrice(3000L); // 30 EUR
        signedAlbum.setReward(false);
        signedAlbum.setCategory(MerchCategory.CD);
        signedAlbum.setSigned(true);
        signedAlbum.setItemsLeft(8);
        signedAlbum.setArtist(rockArtist);
        signedAlbum.setImages(List.of());
        merchProductRepository.save(signedAlbum);

        unsignedAlbum = new MerchProduct();
        unsignedAlbum.setName("Regular Album");
        unsignedAlbum.setDescription("Standard album");
        unsignedAlbum.setPrice(2000L); // 20 EUR
        unsignedAlbum.setReward(false);
        unsignedAlbum.setCategory(MerchCategory.CD);
        unsignedAlbum.setSigned(false);
        unsignedAlbum.setItemsLeft(12);
        unsignedAlbum.setArtist(jazzArtist);
        unsignedAlbum.setImages(List.of());
        merchProductRepository.save(unsignedAlbum);

        // Create users with different loyalty points
        userWithManyPoints = ApplicationUser.Builder.anApplicationUser()
            .withEmail("rich-user@email.com")
            .withLastName("Rich")
            .withFirstName("User")
            .withPassword("123")
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(1500) // 1500 loyalty points = 150 EUR equivalent (15000L)
            .build();
        applicationUserRepository.save(userWithManyPoints);
        entityManager.flush();

        userWithFewPoints = ApplicationUser.Builder.anApplicationUser()
            .withEmail("poor-user@email.com")
            .withLastName("Poor")
            .withFirstName("User")
            .withPassword("123")
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(50) // 50 loyalty points = 5 EUR equivalent (500L)
            .build();
        applicationUserRepository.save(userWithFewPoints);
        entityManager.flush();
    }

    // ============ MERCH FILTER TESTS ============

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_noFilters_returnsAllProducts() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, null, null, false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should return all products (original + test data)
        assertEquals(products.size(), 6); // At least our test products plus original ones
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_filterByArtistName_returnsMatchingProducts() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,"Rock", null, null, false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should only return products from "Rock Band" artist
        assertAll(
            () -> assertEquals(3, products.size()),
            () -> assertTrue(products.stream().allMatch(p -> "Rock Band".equals(p.artistName())))
        );
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_filterByArtistNameCaseInsensitive_returnsMatchingProducts() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,"jazz", null, null, false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should return products from "Jazz Master" artist (case insensitive)
        assertAll(
            () -> assertEquals(3, products.size()),
            () -> assertTrue(products.stream().allMatch(p -> "Jazz Master".equals(p.artistName())))
        );
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_filterByMaxPrice_returnsAffordableProducts() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, 2500L, null, false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should only return products with price <= 2500L
        assertTrue(products.stream().allMatch(p -> p.price() <= 2500L));
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_filterByCategory_returnsMatchingProducts() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, null, "CLOTHING", false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should return clothing items (including original test product)
        assertTrue(products.size() >= 2); // At least expensiveTShirt and expensiveRewardItem
        assertTrue(products.stream().anyMatch(p -> "Expensive T-Shirt".equals(p.name())));
        assertTrue(products.stream().anyMatch(p -> "Premium Reward Item".equals(p.name())));
    }

    @Test
    @WithMockUser(username = "rich-user@email.com")
    void searchMerchProducts_onlyAffordableRewards_withEnoughPoints_returnsAffordableRewards() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, null, null, true);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        assertAll(
            () -> assertTrue(products.stream().allMatch(MerchInfoDto::isReward)),
            () -> assertTrue(products.stream().allMatch(p -> p.price() <= 15000L)), //1500 Points -> 15000L Cents
            () -> assertTrue(products.size() >= 2) // those where reward=true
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

    @WithMockUser(username = "poor-user@email.com")
    void searchMerchProducts_onlyAffordableRewards_withNotEnoughPoints_ReturnsNoRewards() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, null, null, true);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should only return reward items that user can afford with their limited points
        // User has 5000 points = 500L in money equivalent
        assertAll(
            () -> assertTrue(products.stream().allMatch(MerchInfoDto::isReward)),
            () -> assertTrue(products.stream().allMatch(p -> p.price() <= 500L)),
            () -> assertEquals(0, products.size()) // No reward items are that cheap in our test data
        );
    }

    @Test
    void searchMerchProducts_onlyAffordableRewards_anonymousUser_returnsNothing() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, null, null, true);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Anonymous users should see all reward items (no point limit applied)
        assertAll(
            () -> assertTrue(products.isEmpty())  // 0 because anonymus user doesnt have any loyalty points
        );
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_combinedFilters_returnsCorrectProducts() throws Exception {
        setupFilterTestData();

        // Filter for Jazz artist, max price 2000L, CD category, not rewards only
        SearchForMerchDto searchDto = new SearchForMerchDto(null,"Jazz", 2000L, "CD", false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should only return the "Regular Album" (Jazz artist, price 2000L, CD category)
        assertAll(
            () -> assertEquals(1, products.size()),
            () -> assertEquals("Regular Album", products.get(0).name()),
            () -> assertEquals("Jazz Master", products.get(0).artistName()),
            () -> assertEquals(2000L, products.get(0).price()),
            () -> assertFalse(products.get(0).isReward())
        );
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_restrictiveFilters_returnsEmptyResult() throws Exception {
        setupFilterTestData();

        // Very restrictive filters that should match no products
        SearchForMerchDto searchDto = new SearchForMerchDto(null,"NonExistentArtist", 100L, "CLOTHING", false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should return empty list
        assertEquals(0, products.size());
    }

    @Test
    @WithMockUser(username = "rich-user@email.com")
    void searchMerchProducts_rewardsOnlyWithCategoryFilter_returnsCorrectRewards() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, null, "POSTER", true);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should only return reward items in POSTER category that user can afford
        assertAll(
            () -> assertTrue(products.stream().allMatch(MerchInfoDto::isReward)),
            () -> assertEquals(1, products.size()),
            () -> assertEquals("Affordable Reward Item", products.get(0).name())
        );
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_partialArtistNameMatch_returnsMatchingProducts() throws Exception {
        setupFilterTestData();

        // Search for partial artist name
        SearchForMerchDto searchDto = new SearchForMerchDto(null,"Band", null, null, false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should return products from "Rock Band" artist
        assertAll(
            () -> assertEquals(3, products.size()),
            () -> assertTrue(products.stream().allMatch(p -> "Rock Band".equals(p.artistName())))
        );
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_zeroMaxPrice_returnsEmptyResult() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, 0L, null, false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should return empty list since no products are free
        assertEquals(0, products.size());
    }

    @Test
    @WithMockUser(username = "user@email.com")
    void searchMerchProducts_highMaxPrice_returnsAllProducts() throws Exception {
        setupFilterTestData();

        SearchForMerchDto searchDto = new SearchForMerchDto(null,null, 999999L, null, false);

        MvcResult mvcResult = mockMvc.perform(get(MERCH_BASE_URI + "/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        MerchInfoDto[] productsArray = objectMapper.readValue(jsonResponse, MerchInfoDto[].class);
        List<MerchInfoDto> products = Arrays.asList(productsArray);

        // Should return all products since max price is very high
        assertEquals(6, products.size()); // All our test products
    }

    @Test
    @WithMockUser(value = "user@email.com")
    @Transactional
    void getMyMerchandiseByInput_validSearch_returnsMatchingMerch() throws Exception {
        SearchMyTicketsDto dto = new SearchMyTicketsDto("user@email.com", "Test Product" , "ALL");

        mockMvc.perform(post("/api/v1/merch/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andDo(print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].merchProducts[0].price").value(1000L))
            .andExpect(jsonPath("$[0].merchProducts[0].name").value("Test Product"))
            .andExpect(jsonPath("$[0].totalPrice").value(150f));

    }

    private void deleteAllData() {
        // Clear the persistence context first
        entityManager.clear();

        // First find and clear all relationships
        List<MerchProduct> allMerch = merchProductRepository.findAll();
        allMerch.forEach(merch -> {
            merch.setOrders(new ArrayList<>());
            merchProductRepository.save(merch);
        });
        entityManager.flush();

        // Now delete in proper order
        orderRepository.deleteAll();
        merchProductRepository.deleteAll();
        applicationUserRepository.deleteAll();
        imageRepository.deleteAll();
        artistRepository.deleteAll();

        // Flush changes
        orderRepository.flush();
        merchProductRepository.flush();
        applicationUserRepository.flush();
        imageRepository.flush();
        artistRepository.flush();
    }
}

