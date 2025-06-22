package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseMixedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.MerchProductMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.MerchProductRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class MerchServiceIntegrationTest {

    @Autowired
    private MerchProductService merchProductService;

    @Autowired
    private MerchProductRepository merchProductRepository;

    @Autowired
    private MerchProductMapper merchProductMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @BeforeEach
    public void setup() {
        applicationUserRepository.deleteAll();
        merchProductRepository.deleteAll();

        MerchProduct product1 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("Shirt")
            .withDescription("Shirt Description")
            .withPrice(25L)
            .withReward(true)
            .withItemsLeft(100)
            .build();

        MerchProduct product2 = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("Poster")
            .withDescription("Poster Description")
            .withPrice(100L)
            .withReward(false)
            .withItemsLeft(200)
            .build();

        merchProductRepository.saveAll(List.of(product1, product2));

        ApplicationUser applicationUser = ApplicationUser.Builder.anApplicationUser()
            .withEmail("test@email.com")
            .withLastName("Test")
            .withFirstName("Test")
            .withPassword("123")
            .withAdmin(false)
            .withBanned(false)
            .withLoyaltyPoints(100000)
            .build();

        applicationUserRepository.save(applicationUser);
    }

    @Test
    public void getAllMerchProducts_withProducts_returnsAllMappedDtos() {

        List<MerchInfoDto> result = merchProductService.getAllMerchProducts().toList();

        assertAll(
            () -> assertEquals(2, result.size()),
            () -> assertTrue(result.stream().anyMatch(p -> p.name().equals("Shirt"))),
            () -> assertTrue(result.stream().anyMatch(p -> p.name().equals("Poster")))
        );
    }

    @Test
    public void getAllMerchProducts_withNoProducts_returnsEmptyList() {
        merchProductRepository.deleteAll();

        List<MerchInfoDto> result = merchProductService.getAllMerchProducts().toList();

        assertTrue(result.isEmpty());
    }

    @Test
    public void findOneImageLinkedToMerchProductByItsId_withImage_returnsImage() {
        merchProductRepository.deleteAll();

        Image image = Image.ImageBuilder.anImage()
            .withData(new byte[]{1, 2, 3})
            .withFiletype("image/png")
            .build();

        MerchProduct product = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("Shirt")
            .withPrice(250L)
            .withDescription("Shirt Description")
            .withImages(List.of(image))
            .withReward(false)
            .build();

        MerchProduct saved = merchProductRepository.save(product);

        Image result = merchProductService.findOneImageLinkedToMerchProductByItsId(saved.getId());

        assertAll(
            () -> assertNotNull(result)
        );
    }

    @Test
    public void findOneImageLinkedToMerchProductByItsId_withNoImage_returnsNull() {
        merchProductRepository.deleteAll();

        MerchProduct product = MerchProduct.MerchProductBuilder.aMerchProduct()
            .withName("NoImage")
            .withPrice(150L)
            .withImages(List.of())
            .withDescription("Shirt Description")
            .withReward(false)
            .build();

        MerchProduct saved = merchProductRepository.save(product);

        Image result = merchProductService.findOneImageLinkedToMerchProductByItsId(saved.getId());

        assertNull(result);
    }

    @Test
    public void findOneImageLinkedToMerchProductByItsId_withInvalidId_throwsNotFoundException() {
        long nonExistentId = -999L;

        assertThrows(NotFoundException.class, () ->
            merchProductService.findOneImageLinkedToMerchProductByItsId(nonExistentId)
        );
    }

  @Test
  @WithMockUser(value = "test@email.com")
  public void buyMerchProductWithPaymentCard_withValidDto_createsNewOrder() throws ValidationException, MessagingException {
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

      long countBefore = orderRepository.count();

      this.merchProductService.buyMerchProductWithPaymentCard(dto);

      long countAfter = orderRepository.count();

      assertTrue(countBefore < countAfter);
  }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithPaymentCard_withInvalidDto_throwsValidationException() throws ValidationException {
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


        assertThrows(ValidationException.class, () ->
            this.merchProductService.buyMerchProductWithPaymentCard(dto)
        );
    }

    @Test
    @WithMockUser(value = "invalid@email.com")
    public void buyMerchProductWithPaymentCard_withValidDtoAndInvalidUser_throwsUsernameNotFoundException() throws ValidationException {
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

        assertThrows(UsernameNotFoundException.class, () ->
            this.merchProductService.buyMerchProductWithPaymentCard(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithPaymentCard_withInvalidMerchProductId_throwsNotFoundException() throws ValidationException {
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

        assertThrows(NotFoundException.class, () ->
            this.merchProductService.buyMerchProductWithPaymentCard(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithPaymentCard_withProductWithNoStock_throwsValidationException() throws ValidationException {
        MerchProduct soldOut = merchProductRepository.save(MerchProduct.MerchProductBuilder
            .aMerchProduct()
            .withDescription("This item is sold out")
            .withPrice(100L)
            .withReward(true)
            .withName("Italian Brainrot Poster")
            .withSigned(false)
            .withItemsLeft(0)
            .build());

        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseDto dto = new PurchaseMerchandiseDto(
            List.of(soldOut.getId()),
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

        assertThrows(ValidationException.class, () ->
            this.merchProductService.buyMerchProductWithPaymentCard(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPoints_withValidDto_createsNewOrder() throws ValidationException, MessagingException {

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

        long countBefore = orderRepository.count();

        this.merchProductService.buyMerchProductWithLoyaltyPoints(dto);

        long countAfter = orderRepository.count();

        assertTrue(countBefore < countAfter);
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPoints_withInvalidDto_throwsValidationException() throws ValidationException {
        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(merchProductRepository.findAll().getFirst().getId()),
            "Street 1",
            "City",
            "Country",
            "",
            "Doe",
            "12A",
            1010
        );


        assertThrows(ValidationException.class, () ->
            this.merchProductService.buyMerchProductWithLoyaltyPoints(dto)
        );
    }

    @Test
    @WithMockUser(value = "invalid@email.com")
    public void buyMerchProductWithLoyaltyPoints_withValidDtoAndInvalidUser_throwsUsernameNotFoundException() throws ValidationException {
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

        assertThrows(UsernameNotFoundException.class, () ->
            this.merchProductService.buyMerchProductWithLoyaltyPoints(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPoints_withInvalidMerchProductId_throwsNotFoundException() throws ValidationException {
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

        assertThrows(NotFoundException.class, () ->
            this.merchProductService.buyMerchProductWithLoyaltyPoints(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPoints_withProductWithNoStock_throwsValidationException() throws ValidationException {
        MerchProduct soldOut = merchProductRepository.save(MerchProduct.MerchProductBuilder
            .aMerchProduct()
            .withDescription("This item is sold out")
            .withPrice(100L)
            .withReward(true)
            .withName("Italian Brainrot Poster")
            .withSigned(false)
            .withItemsLeft(0)
            .build());

        PurchaseMerchandiseWithLoyaltyPointsDto dto = new PurchaseMerchandiseWithLoyaltyPointsDto(
            List.of(soldOut.getId()),
            "Street 1",
            "City",
            "Country",
            "John",
            "Doe",
            "12A",
            1010
        );

        assertThrows(ValidationException.class, () ->
            this.merchProductService.buyMerchProductWithLoyaltyPoints(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPointsAndPaymentCard_withValidDto_createsNewOrder() throws ValidationException, MessagingException {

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

        long countBefore = orderRepository.count();

        this.merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto);

        long countAfter = orderRepository.count();

        assertTrue(countBefore < countAfter);
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPointsAndPaymentCard_withInvalidDto_throwsValidationException() throws ValidationException {
        PaymentCardForPaymentDto invalid = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            12L,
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
            "John",
            "Doe",
            "",
            1010
        );


        assertThrows(ValidationException.class, () ->
            this.merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto)
        );
    }

    @Test
    @WithMockUser(value = "invalid@email.com")
    public void buyMerchProductWithLoyaltyPointsAndPaymentCard_withValidDtoAndInvalidUser_throwsUsernameNotFoundException() throws ValidationException {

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

        assertThrows(UsernameNotFoundException.class, () ->
            this.merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPointsAndPaymentCard_withInvalidMerchProductId_throwsNotFoundException() throws ValidationException {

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

        assertThrows(NotFoundException.class, () ->
            this.merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto)
        );
    }

    @Test
    @WithMockUser(value = "test@email.com")
    public void buyMerchProductWithLoyaltyPointsAndPaymentCard_withProductWithNoStock_throwsValidationException() throws ValidationException {
        MerchProduct soldOut = merchProductRepository.save(MerchProduct.MerchProductBuilder
            .aMerchProduct()
            .withDescription("This item is sold out")
            .withPrice(100L)
            .withReward(true)
            .withName("Italian Brainrot Poster")
            .withSigned(false)
            .withItemsLeft(0)
            .build());


        PaymentCardForPaymentDto validCard = new PaymentCardForPaymentDto(
            "John Doe",
            1234567812345670L,
            123L,
            LocalDate.now().plusMonths(1)
        );

        PurchaseMerchandiseMixedDto dto = new PurchaseMerchandiseMixedDto(
            List.of(soldOut.getId()),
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

        assertThrows(ValidationException.class, () ->
            this.merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(dto)
        );
    }
}
