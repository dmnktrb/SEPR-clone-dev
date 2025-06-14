package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseMixedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.EmailServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.MerchProductServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.MerchProductValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@Transactional
class MerchServiceUnitTest {
    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private ApplicationUserRepository applicationUserRepository;

    @Mock
    private MerchProductMapper merchProductMapper;

    @Mock
    private MerchProductRepository merchProductRepository;

    @Mock
    private MerchProductValidator merchProductValidator;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EmailServiceImpl emailService;

    @InjectMocks
    private MerchProductServiceImpl merchProductService;

    private MerchProduct merchProduct;
    private Image image;

    private MerchProduct mockMerchProduct;
    private MerchProductDetailDto mockDto;

    @BeforeEach
    void setup() {
        merchProductRepository.deleteAll();
        artistRepository.deleteAll();
        image = new Image();
        image.setId(1L);
        image.setData(new byte[]{1, 2, 3});

        merchProduct = new MerchProduct();
        merchProduct.setId(100L);
        merchProduct.setImages(List.of(image));
        merchProduct.setReward(true);

        setupTestData();
    }

    private void setupTestData() {
        mockMerchProduct = new MerchProduct();
        mockMerchProduct.setId(1L);
        mockMerchProduct.setName("Test Product");
        mockMerchProduct.setDescription("Test Description");
        mockMerchProduct.setPrice(999L);
        mockMerchProduct.setItemsLeft(10);
        mockMerchProduct.setReward(true);
        mockMerchProduct.setCategory(MerchCategory.CLOTHING);
        mockMerchProduct.setSigned(true);

        Artist mockArtist = new Artist();
        mockArtist.setArtistName("Test Artist");
        mockMerchProduct.setArtist(mockArtist);

        Image image1 = new Image();
        image1.setId(1L);
        Image image2 = new Image();
        image2.setId(2L);
        mockMerchProduct.setImages(List.of(image1, image2));

        // Setup the expected DTO
        mockDto = new MerchProductDetailDto(
            1L,
            "Test Product",
            "Test Description",
            999L,
            10,
            false,
            MerchCategory.CLOTHING,
            true,
            "Test Artist",
            List.of(1L, 2L)
        );
    }

    @Test
    void findOneImageLinkedToMerchProductByItsId_existingId_returnsImage() {
        when(merchProductRepository.findById(100L)).thenReturn(Optional.of(merchProduct));

        Image result = merchProductService.findOneImageLinkedToMerchProductByItsId(100L);

        assertNotNull(result);
        assertEquals(image, result);
    }

    @Test
    void findOneImageLinkedToMerchProductByItsId_nonexistentId_throwsNotFoundException() {
        when(merchProductRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> merchProductService.findOneImageLinkedToMerchProductByItsId(999L));

        assertTrue(ex.getMessage().contains("Cannot find merchProduct with id 999"));
    }

    @Test
    void getAllMerchProducts_returnsAllMappedDtos() {
        MerchProduct merch1 = new MerchProduct();
        merch1.setId(1L);
        MerchProduct merch2 = new MerchProduct();
        merch2.setId(2L);

        MerchInfoDto dto1 = new MerchInfoDto(1L, 1000L, true, "Tshirt", "A tshirt", "Tung Tung Tung Sahur");
        MerchInfoDto dto2 = new MerchInfoDto(2L, 200L, false, "Cap", "a cap", "Bobadiro Crocodilo");

        when(merchProductRepository.findAll()).thenReturn(List.of(merch1, merch2));
        when(merchProductMapper.entityToInfoDto(merch1)).thenReturn(dto1);
        when(merchProductMapper.entityToInfoDto(merch2)).thenReturn(dto2);

        Stream<MerchInfoDto> resultStream = merchProductService.getAllMerchProducts();
        List<MerchInfoDto> resultList = resultStream.toList();

        assertAll(
            () -> assertEquals(2, resultList.size()),
            () -> assertEquals("Tshirt", resultList.get(0).name()),
            () -> assertEquals("Cap", resultList.get(1).name())
        );
    }

    @Test
    public void givenValidId_whenFindById_thenReturnMerchProductDetailDto() {
        // Given
        when(merchProductRepository.findById(1L))
            .thenReturn(Optional.of(mockMerchProduct));
        when(merchProductMapper.entityToDetailDto(mockMerchProduct))
            .thenReturn(mockDto);

        // When
        MerchProductDetailDto result = merchProductService.findById(1L);

        // Then
        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(1L, result.id()),
            () -> assertEquals("Test Product", result.name()),
            () -> assertEquals(List.of(1L, 2L), result.imageIds())
        );

        verify(merchProductRepository).findById(1L);
        verify(merchProductMapper).entityToDetailDto(mockMerchProduct);
    }

    @Test
    public void givenInvalidId_whenFindById_thenThrowNotFoundException() {
        // Given
        when(merchProductRepository.findById(99L))
            .thenReturn(Optional.empty());

        // When / Then
        assertThrows(NotFoundException.class, () -> {
            merchProductService.findById(99L);
        });

        verify(merchProductRepository).findById(99L);
        verify(merchProductMapper, never()).entityToDetailDto(any());
    }

    @Test
    public void givenNullId_whenFindById_thenThrowIllegalArgumentException() {
        assertThrows(NotFoundException.class, () -> {
            merchProductService.findById(null);
        });
    }

    @Test
    @Transactional
    void buyMerchProductWithLoyaltyPoints_thenThrowValidationException_whenDtoIsInvalid() throws ValidationException {
        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(1L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductValidator.validatePurchaseMerchandiseWithLoyaltyPointsDto(dto))
            .thenThrow(new ValidationException("Validation failed", List.of("Firstname is required")));

        assertThrows(ValidationException.class, () ->
            merchProductService.buyMerchProductWithLoyaltyPoints(dto)
        );
    }

    @Test
    void buyMerchProductWithLoyaltyPoints_shouldThrowNotFoundException_whenMerchProductNotFound() throws ValidationException {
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

        when(merchProductValidator.validatePurchaseMerchandiseWithLoyaltyPointsDto(dto))
            .thenReturn(true);
        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of());

        NotFoundException ex = assertThrows(NotFoundException.class, () ->
            merchProductService.buyMerchProductWithLoyaltyPoints(dto)
        );
        assertTrue(ex.getMessage().contains("Could not find MerchProducts with id"));
    }

    @Test
    void buyMerchProductWithLoyaltyPoints_shouldThrowUsernameNotFoundException_whenUserNotFound() throws ValidationException {
        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(1L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );


        when(merchProductValidator.validatePurchaseMerchandiseWithLoyaltyPointsDto(dto))
            .thenReturn(true);
        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of(mockMerchProduct));

        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        when(applicationUserRepository.findUserByEmail("test@example.com"))
            .thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () ->
            merchProductService.buyMerchProductWithLoyaltyPoints(dto)
        );
    }

    @Test
    void BuyMerchProductsWithLoyaltyPoints_shouldSucceed_whenInputIsValid() throws ValidationException, MessagingException {
        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(1L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductValidator.validatePurchaseMerchandiseWithLoyaltyPointsDto(dto))
            .thenReturn(true);

        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of(mockMerchProduct));

        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setEmail("test@example.com");
        mockUser.setCity(dto.city());
        mockUser.setCountry(dto.country());
        mockUser.setFirstName(dto.firstname());
        mockUser.setLastName(dto.lastname());
        mockUser.setHouseNr(dto.houseNr());
        mockUser.setStreet(dto.street());
        mockUser.setZipCode(dto.zipCode());
        mockUser.setLoyaltyPoints(1000000);

        when(applicationUserRepository.findUserByEmail("test@example.com"))
            .thenReturn(mockUser);

        when(orderRepository.save(Mockito.any(Order.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the email service to avoid NullPointerException
        Mockito.doNothing().when(emailService)
            .sendPurchaseEmailForMerchandiseAsHtml(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList()
            );

        merchProductService.buyMerchProductWithLoyaltyPoints(dto);

        Mockito.verify(orderRepository).save(Mockito.any(Order.class));
        Mockito.verify(emailService).sendPurchaseEmailForMerchandiseAsHtml(
            Mockito.anyString(),
            Mockito.anyString(),
            Mockito.anyString(),
            Mockito.anyList()
        );

        assertEquals(1, mockMerchProduct.getOrders().size());
    }

    @Test
    void buyMerchProductWithPaymentCard_shouldSucceed_whenInputIsValid() throws ValidationException, MessagingException {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(1L),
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

        when(merchProductValidator.validatePurchaseMerchandiseDto(dto))
            .thenReturn(true);

        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of(mockMerchProduct));

        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setEmail("test@example.com");
        mockUser.setCity(dto.city());
        mockUser.setCountry(dto.country());
        mockUser.setFirstName(dto.firstname());
        mockUser.setLastName(dto.lastname());
        mockUser.setHouseNr(dto.houseNr());
        mockUser.setStreet(dto.street());
        mockUser.setZipCode(dto.zipCode());

        when(applicationUserRepository.findUserByEmail("test@example.com"))
            .thenReturn(mockUser);

        when(orderRepository.save(Mockito.any(Order.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Mockito.doNothing().when(emailService)
            .sendPurchaseEmailForMerchandiseAsHtml(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList()
            );

        merchProductService.buyMerchProductWithPaymentCard(dto);

        Mockito.verify(orderRepository).save(Mockito.any(Order.class));
        Mockito.verify(emailService).sendPurchaseEmailForMerchandiseAsHtml(
            Mockito.anyString(),
            Mockito.anyString(),
            Mockito.anyString(),
            Mockito.anyList()
        );

        assertEquals(1, mockMerchProduct.getOrders().size());
    }

    @Test
    void BuyMerchProductsWithLoyaltyPoints_shouldThrowValidationException_whenUserCannotAffordWithLoyaltyPoints() throws ValidationException {
        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(1L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductValidator.validatePurchaseMerchandiseWithLoyaltyPointsDto(dto))
            .thenReturn(true);

        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of(mockMerchProduct));

        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setEmail("test@example.com");
        mockUser.setCity(dto.city());
        mockUser.setCountry(dto.country());
        mockUser.setFirstName(dto.firstname());
        mockUser.setLastName(dto.lastname());
        mockUser.setHouseNr(dto.houseNr());
        mockUser.setStreet(dto.street());
        mockUser.setZipCode(dto.zipCode());
        mockUser.setLoyaltyPoints(0);

        when(applicationUserRepository.findUserByEmail("test@example.com"))
            .thenReturn(mockUser);

        assertThrows(ValidationException.class, () -> {
            merchProductService.buyMerchProductWithLoyaltyPoints(dto);
        });
    }

    @Test
    void BuyMerchProductsWithLoyaltyPoints_shouldThrowValidationException_whenArticleCannotBeBoughtWithLoyaltyPoints() throws ValidationException {
        mockMerchProduct = new MerchProduct();
        mockMerchProduct.setId(100L);
        mockMerchProduct.setName("Test Product");
        mockMerchProduct.setDescription("Test Description");
        mockMerchProduct.setPrice(999L);
        mockMerchProduct.setItemsLeft(10);
        mockMerchProduct.setReward(false);
        mockMerchProduct.setCategory(MerchCategory.CLOTHING);
        mockMerchProduct.setSigned(true);

        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(mockMerchProduct.getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductValidator.validatePurchaseMerchandiseWithLoyaltyPointsDto(dto))
            .thenReturn(true);

        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of(mockMerchProduct));

        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        ApplicationUser mockUser = new ApplicationUser();
        mockUser.setEmail("test@example.com");
        mockUser.setCity(dto.city());
        mockUser.setCountry(dto.country());
        mockUser.setFirstName(dto.firstname());
        mockUser.setLastName(dto.lastname());
        mockUser.setHouseNr(dto.houseNr());
        mockUser.setStreet(dto.street());
        mockUser.setZipCode(dto.zipCode());
        mockUser.setLoyaltyPoints(0);

        when(applicationUserRepository.findUserByEmail("test@example.com"))
            .thenReturn(mockUser);

        assertThrows(ValidationException.class, () -> {
            merchProductService.buyMerchProductWithLoyaltyPoints(dto);
        });
    }

    @Test
    @Transactional
    void buyMerchProductWithPaymentCard_thenThrowValidationException_whenDtoIsInvalid() throws ValidationException {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(1L),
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

        when(merchProductValidator.validatePurchaseMerchandiseDto(dto))
            .thenThrow(new ValidationException("Validation failed", List.of("Firstname is required")));

        assertThrows(ValidationException.class, () ->
            merchProductService.buyMerchProductWithPaymentCard(dto)
        );
    }

    @Test
    void buyMerchProductWithPaymentCard_shouldThrowNotFoundException_whenMerchProductNotFound() throws ValidationException {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(1L),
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

        when(merchProductValidator.validatePurchaseMerchandiseDto(dto))
            .thenReturn(true);
        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of());

        NotFoundException ex = assertThrows(NotFoundException.class, () ->
            merchProductService.buyMerchProductWithPaymentCard(dto)
        );
        assertTrue(ex.getMessage().contains("Could not find MerchProducts with id"));
    }

    @Test
    void buyMerchProductWithPaymentCard_shouldThrowUsernameNotFoundException_whenUserNotFound() throws ValidationException {
        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(1L),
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


        when(merchProductValidator.validatePurchaseMerchandiseDto(dto))
            .thenReturn(true);
        when(merchProductRepository.findAllById(dto.idList()))
            .thenReturn(List.of(mockMerchProduct));

        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        when(applicationUserRepository.findUserByEmail("test@example.com"))
            .thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () ->
            merchProductService.buyMerchProductWithPaymentCard(dto)
        );
    }

    @Test
    void getMerchProductsByFilters_withAllFilters_returnsFilteredProducts() throws ValidationException {

        Artist artist1 = new Artist();
        artist1.setArtistName("Test Artist 1");
        Artist artist2 = new Artist();
        artist2.setArtistName("Test Artist 2");

        MerchProduct merch1 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(1L)
            .withArtist(artist1)
            .withPrice(500L)
            .withCategory(MerchCategory.CLOTHING)
            .withReward(true)
            .build();

        MerchProduct merch2 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(2L)
            .withArtist(artist2)
            .withPrice(1000L)
            .withCategory(MerchCategory.ACCESSOIRE)
            .withReward(false)
            .build();


        SearchForMerchDto dto = new SearchForMerchDto(
            null,
            "Test Artist 1",  // artistName
            800L,             // maxPrice
            "CLOTHING",      // category
            true              // isReward
        );


        MerchInfoDto expectedDto = new MerchInfoDto(1L, 500L, true, null, null, "Test Artist 1");


        when(merchProductRepository.findMerchProductByFilter(
            null,
            "Test Artist 1",
            800L,
            MerchCategory.CLOTHING,
            0L,  // (not relevant for this test)
            true  // onlyAffordableRewards
        )).thenReturn(List.of(merch1));

        when(merchProductMapper.entityToInfoDto(merch1)).thenReturn(expectedDto);


        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(dto, "user@example.com");
        List<MerchInfoDto> resultList = result.toList();


        assertAll(
            () -> assertEquals(1, resultList.size()),
            () -> assertEquals(1L, resultList.get(0).merchId()),
            () -> assertEquals("Test Artist 1", resultList.get(0).artistName()),
            () -> assertEquals(500L, resultList.get(0).price()),
            () -> assertTrue(resultList.get(0).isReward())
        );
    }

    @Test
    void getMerchProductsByFilters_withPartialFilters_returnsMatchingProducts() throws ValidationException {

        Artist artist1 = new Artist();
        artist1.setArtistName("Test Artist");
        Artist artist2 = new Artist();
        artist2.setArtistName("Another Artist");

        MerchProduct merch1 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(1L)
            .withArtist(artist1)
            .withPrice(500L)
            .withCategory(MerchCategory.CLOTHING)
            .withReward(true)
            .build();

        MerchProduct merch2 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(2L)
            .withArtist(artist2)
            .withPrice(300L)
            .withCategory(MerchCategory.CLOTHING)
            .withReward(false)
            .build();


        SearchForMerchDto dto = new SearchForMerchDto(
            null,
            null,
            null,
            "CLOTHING",
            false
        );


        MerchInfoDto expectedDto1 = new MerchInfoDto(1L, 500L, true, null, null, "Test Artist");
        MerchInfoDto expectedDto2 = new MerchInfoDto(2L, 300L, false, null, null, "Another Artist");


        when(merchProductRepository.findMerchProductByFilter(
            null,
            null,
            null,
            MerchCategory.CLOTHING,
            0L,   // userPoints
            false // onlyAffordableRewards
        )).thenReturn(List.of(merch1, merch2));

        when(merchProductMapper.entityToInfoDto(merch1)).thenReturn(expectedDto1);
        when(merchProductMapper.entityToInfoDto(merch2)).thenReturn(expectedDto2);


        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(dto, "user@example.com");
        List<MerchInfoDto> resultList = result.toList();


        assertAll(
            () -> assertEquals(2, resultList.size()),
            () -> assertTrue(resultList.stream().anyMatch(d -> d.merchId().equals(1L))),
            () -> assertTrue(resultList.stream().anyMatch(d -> d.merchId().equals(2L)))
        );
    }

    @Test
    void getMerchProductsByFilters_withOnlyRewardFilter_returnsRewardProducts() throws ValidationException {

        MerchProduct merch1 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(1L)
            .withPrice(500L)
            .withReward(true)
            .build();

        MerchProduct merch2 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(2L)
            .withPrice(1000L)
            .withReward(false)
            .build();

        SearchForMerchDto dto = new SearchForMerchDto(
            null,
            null,
            null,
            null,
            true
        );


        MerchInfoDto expectedDto = new MerchInfoDto(1L, 500L, true, null, null, null);


        when(merchProductRepository.findMerchProductByFilter(
            null,
            null,
            null,
            null,
            0L,
            true
        )).thenReturn(List.of(merch1));

        when(merchProductMapper.entityToInfoDto(merch1)).thenReturn(expectedDto);


        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(dto, "user@example.com");
        List<MerchInfoDto> resultList = result.toList();


        assertAll(
            () -> assertEquals(1, resultList.size()),
            () -> assertEquals(1L, resultList.get(0).merchId()),
            () -> assertTrue(resultList.get(0).isReward())
        );
    }

    @Test
    void getMerchProductsByFilters_withUserPoints_returnsAffordableRewards() throws ValidationException {

        MerchProduct merch1 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(1L)
            .withPrice(500L)  // 50 points (since 10pts = 100Cent)
            .withReward(true)
            .build();

        MerchProduct merch2 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withId(2L)
            .withPrice(1500L) // 150 points - too expensive
            .withReward(true)
            .build();


        SearchForMerchDto dto = new SearchForMerchDto(
            null,
            null,
            null,
            null,
            true
        );


        MerchInfoDto expectedDto = new MerchInfoDto(1L, 500L, true, null, null, null);


        ApplicationUser user = new ApplicationUser();
        user.setLoyaltyPoints(100);

        when(applicationUserRepository.findUserByEmail("user@example.com"))
            .thenReturn(user);


        when(merchProductRepository.findMerchProductByFilter(
            null,
            null,
            null,
            null,
            1000L, // userPoints in cents (100 * 10)
            true   // onlyAffordableRewards
        )).thenReturn(List.of(merch1));

        when(merchProductMapper.entityToInfoDto(merch1)).thenReturn(expectedDto);


        Stream<MerchInfoDto> result = merchProductService.getMerchProductsByFilters(dto, "user@example.com");
        List<MerchInfoDto> resultList = result.toList();


        assertAll(
            () -> assertEquals(1, resultList.size()),
            () -> assertEquals(1L, resultList.get(0).merchId()),
            () -> assertTrue(resultList.get(0).isReward()),
            () -> assertEquals(500L, resultList.get(0).price())
        );
    }

    @Test
    void buyMerchProductsWithLoyaltyPointsAndPaymentCard_shouldThrowNotFoundException_whenMerchProductsMissing() {
        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(1L),
            new PaymentCardForPaymentDto("test", 5555555555554444L, 123L, LocalDate.now().plusYears(2)),
            true,
            List.of(2L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductRepository.findAllById(dto.idListCard())).thenReturn(List.of());
        when(merchProductRepository.findAllById(dto.idListPoints())).thenReturn(List.of());

        assertThrows(NotFoundException.class,
            () -> merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto));
    }

    @Test
    void buyMerchProductsWithLoyaltyPointsAndPaymentCard_shouldThrowUsernameNotFoundException_whenUserNotFound() {
        MerchProduct cardProduct = new MerchProduct();
        cardProduct.setId(10L);
        cardProduct.setPrice(500L);
        cardProduct.setItemsLeft(3);
        cardProduct.setReward(false);
        cardProduct.setName("test");
        cardProduct.setCategory(MerchCategory.CLOTHING);
        cardProduct.setSigned(true);

        MerchProduct pointsProduct = new MerchProduct();
        pointsProduct.setId(20L);
        pointsProduct.setPrice(300L);
        pointsProduct.setItemsLeft(2);
        cardProduct.setReward(true);
        cardProduct.setName("test");
        cardProduct.setCategory(MerchCategory.CLOTHING);
        cardProduct.setSigned(true);

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(10L),
            new PaymentCardForPaymentDto("test", 5555555555554444L, 123L, LocalDate.now().plusYears(2)),
            true,
            List.of(20L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductRepository.findAllById(dto.idListCard())).thenReturn(new ArrayList<>(List.of(cardProduct)));
        when(merchProductRepository.findAllById(dto.idListPoints())).thenReturn(new ArrayList<>(List.of(pointsProduct)));

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("unknown@example.com");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        when(applicationUserRepository.findUserByEmail("unknown@example.com")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class,
            () -> merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto));
    }

    @Test
    void buyMerchProductsWithLoyaltyPointsAndPaymentCard_shouldThrowValidationException_whenUserCannotAffordWithLoyaltyPoints() {
        MerchProduct cardProduct = new MerchProduct();
        cardProduct.setId(10L);
        cardProduct.setPrice(500L);
        cardProduct.setItemsLeft(3);
        cardProduct.setReward(false);
        cardProduct.setName("test");
        cardProduct.setCategory(MerchCategory.CLOTHING);
        cardProduct.setSigned(true);

        MerchProduct pointsProduct = new MerchProduct();
        pointsProduct.setId(20L);
        pointsProduct.setPrice(3000000000L);
        pointsProduct.setItemsLeft(2);
        cardProduct.setReward(true);
        cardProduct.setName("test");
        cardProduct.setCategory(MerchCategory.CLOTHING);
        cardProduct.setSigned(true);

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(10L),
            new PaymentCardForPaymentDto("test", 5555555555554444L, 123L, LocalDate.now().plusYears(2)),
            false,
            List.of(20L),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductRepository.findAllById(dto.idListCard())).thenReturn(List.of(cardProduct));
        when(merchProductRepository.findAllById(dto.idListPoints())).thenReturn(List.of(pointsProduct));

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        ApplicationUser user = new ApplicationUser();
        user.setEmail("test@example.com");
        user.setLoyaltyPoints(0);
        when(applicationUserRepository.findUserByEmail("test@example.com")).thenReturn(user);

        assertThrows(ValidationException.class,
            () -> merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto));
    }

    @Test
    void buyMerchProductsWithLoyaltyPointsAndPaymentCard_shouldThrowValidationException_whenProductSoldOut() {
        mockMerchProduct.setItemsLeft(0);

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(mockMerchProduct.getId()),
            new PaymentCardForPaymentDto("test", 5555555555554444L, 123L, LocalDate.now().plusYears(2)),
            false,
            List.of(),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductRepository.findAllById(dto.idListCard()))
            .thenReturn(List.of(mockMerchProduct));

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        ApplicationUser user = new ApplicationUser();
        user.setEmail("test@example.com");
        user.setLoyaltyPoints(1000);
        when(applicationUserRepository.findUserByEmail("test@example.com")).thenReturn(user);

        when(orderRepository.save(any(Order.class)))
            .thenAnswer(inv -> { Order o = inv.getArgument(0); o.setId(1L); return o; });

        assertThrows(ValidationException.class,
            () -> merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto));

        verify(orderRepository).deleteOrder(1L);
    }

    @Test
    void buyMerchProductsWithLoyaltyPointsAndPaymentCard_shouldSucceed_whenInputIsValid() throws ValidationException, MessagingException {
        MerchProduct cardProduct = new MerchProduct();
        cardProduct.setId(10L);
        cardProduct.setPrice(500L);
        cardProduct.setItemsLeft(3);
        cardProduct.setReward(false);
        cardProduct.setName("test");
        cardProduct.setCategory(MerchCategory.CLOTHING);
        cardProduct.setSigned(true);

        MerchProduct pointsProduct = new MerchProduct();
        pointsProduct.setId(20L);
        pointsProduct.setPrice(300L);
        pointsProduct.setItemsLeft(2);
        cardProduct.setReward(true);
        cardProduct.setName("test");
        cardProduct.setCategory(MerchCategory.CLOTHING);
        cardProduct.setSigned(true);

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(cardProduct.getId()),
            new PaymentCardForPaymentDto("test", 5555555555554444L, 123L, LocalDate.now().plusYears(2)),
            true,
            List.of(pointsProduct.getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        when(merchProductRepository.findAllById(dto.idListCard())).thenReturn(List.of(cardProduct));
        when(merchProductRepository.findAllById(dto.idListPoints())).thenReturn(List.of(pointsProduct));

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("test@example.com");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        ApplicationUser user = new ApplicationUser();
        user.setEmail("test@example.com");
        user.setLoyaltyPoints(100);
        when(applicationUserRepository.findUserByEmail("test@example.com")).thenReturn(user);

        when(orderRepository.save(any(Order.class)))
            .thenAnswer(inv -> { Order o = inv.getArgument(0); o.setId(99L); return o; });

        merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto);

        verify(orderRepository).save(any(Order.class));
        assertAll(
            () -> assertEquals(1, cardProduct.getOrders().size()),
            () -> assertEquals(1, pointsProduct.getOrders().size()),
            () -> assertEquals(2, cardProduct.getItemsLeft()),
            () -> assertEquals(1, pointsProduct.getItemsLeft())
        );
    }


}

