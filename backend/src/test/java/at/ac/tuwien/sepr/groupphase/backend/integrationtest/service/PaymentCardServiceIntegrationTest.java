package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PaymentCardMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PaymentCardService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class PaymentCardServiceIntegrationTest {

    @Autowired
    private PaymentCardService paymentCardService;

    @Autowired
    private PaymentCardRepository paymentCardRepository;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private PaymentCardMapper paymentCardMapper;

    private final static String TEST_EMAIL = "test@test.com";

    private final static Long TEST_CARD_NUMBER = 5555555555554444L;

    @BeforeEach
    public void setup() {
        paymentCardRepository.deleteAll();
        applicationUserRepository.deleteAll();

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Test")
                .withLastName("Test")
                .withEmail(TEST_EMAIL)
                .withPassword("123456789")
                .withBanned(false)
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withReadNews(List.of())
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street")
                .withHouseNr("1/a")
                .withZipCode(1010)
                .withFailedLoginAttempts(0)
                .build()
        );

        PaymentCard paymentCard = PaymentCard.PaymentCardBuilder.aPaymentCard()
            .withCardNumber(TEST_CARD_NUMBER)
            .withCvvNumber(123L)
            .withCardHolderName("Test Test")
            .withExpiryDate(LocalDate.now().plusYears(5))
            .withApplicationUser(applicationUser)
            .build();

        paymentCardRepository.save(paymentCard);

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(TEST_EMAIL, applicationUser.getPassword())
        );
    }

    @AfterEach
    public void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @Transactional
    public void saveCard_withValidCard_savesCard() throws ValidationException {
        PaymentCardForPaymentDto toAdd = new PaymentCardForPaymentDto("test name", 8752333812916284L, 123L, LocalDate.now().plusYears(5));

        paymentCardService.saveCard(toAdd);

        ApplicationUser user = applicationUserRepository.findUserByEmail(TEST_EMAIL);

        List<PaymentCard> cardList = paymentCardRepository.findAllByApplicationUserId(user.getId());

        List<Long> cardNumberList = cardList.stream()
            .map(PaymentCard::getCardNumber)
            .toList();

        assertAll(
            () -> assertEquals(2, cardList.size()),
            () -> assertTrue(cardNumberList.contains(toAdd.cardNumber()))
        );
    }


    @Test
    @Transactional
    public void saveCard_withNonValidCard_throwsValidationException() throws ValidationException {
        PaymentCardForPaymentDto toAdd = new PaymentCardForPaymentDto("test name", 8752333814916284L, 12L, LocalDate.now().plusYears(5));

        assertThrows(ValidationException.class, () -> paymentCardService.saveCard(toAdd));
    }

    @Test
    @Transactional
    public void saveCard_withNonValidUser_throwsUsernameNotFoundException() throws ValidationException {
        PaymentCardForPaymentDto toAdd = new PaymentCardForPaymentDto("test name", 8752333812916284L, 123L, LocalDate.now().plusYears(5));

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("INVALID", "123")
        );

        assertThrows(UsernameNotFoundException.class, () -> paymentCardService.saveCard(toAdd));
    }

    @Test
    @Transactional
    public void getCardsOfUsers_withValidUser_returnsCorrectCards() throws ValidationException {
        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Test")
                .withLastName("Test")
                .withEmail(TEST_EMAIL + "2")
                .withPassword("123456789")
                .withBanned(false)
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withReadNews(List.of())
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street")
                .withHouseNr("1/a")
                .withZipCode(1010)
                .withFailedLoginAttempts(0)
                .build()
        );

        PaymentCard paymentCard = PaymentCard.PaymentCardBuilder.aPaymentCard()
            .withCardNumber(8752333812916284L)
            .withCvvNumber(123L)
            .withCardHolderName("Test Test")
            .withExpiryDate(LocalDate.now().plusYears(5))
            .withApplicationUser(applicationUser)
            .build();

        paymentCard = paymentCardRepository.save(paymentCard);

        List<SavedCardDisplayDto> cards = paymentCardService.getCardsOfUser();

        PaymentCard correctCard = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER);

        SavedCardDisplayDto correctCardDisplayDto = paymentCardMapper.mapPaymentCardToSavedCardDisplayDto(correctCard);

        SavedCardDisplayDto wrongCard = paymentCardMapper.mapPaymentCardToSavedCardDisplayDto(paymentCard);

        List<PaymentCard> correctCardList = paymentCardRepository.findAllByApplicationUserId(applicationUserRepository.findUserByEmail(TEST_EMAIL).getId());

        assertAll(
            () -> assertNotEquals(paymentCardRepository.count(), cards.size()),
            () -> assertTrue(cards.contains(correctCardDisplayDto)),
            () -> assertFalse(cards.contains(wrongCard)),
            () -> assertEquals(correctCardList.size(), cards.size())
        );
    }

    @Test
    @Transactional
    public void getCardsOfUsers_withNonValidUser_throwsUsernameNotFoundException() throws ValidationException {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("INVALID", "123")
        );

        assertThrows(UsernameNotFoundException.class, () -> paymentCardService.getCardsOfUser());
    }

    @Test
    @Transactional
    public void deleteCardOfUser_WithValidUser_deletesCorrectCard() {
        PaymentCard paymentCard = PaymentCard.PaymentCardBuilder.aPaymentCard()
            .withCardNumber(8752333812916284L)
            .withCvvNumber(123L)
            .withCardHolderName("Test Test")
            .withExpiryDate(LocalDate.now().plusYears(5))
            .withApplicationUser(applicationUserRepository.findUserByEmail(TEST_EMAIL))
            .build();

        paymentCard = paymentCardRepository.save(paymentCard);

        PaymentCard toDelete = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER);

        paymentCardRepository.delete(toDelete);

        List<PaymentCard> cards = paymentCardRepository.findAllByApplicationUserId(applicationUserRepository.findUserByEmail(TEST_EMAIL).getId());

        PaymentCard finalPaymentCard = paymentCard;
        assertAll(
            () -> assertFalse(cards.isEmpty()),
            () -> assertTrue(cards.contains(finalPaymentCard)),
            () -> assertFalse(cards.contains(toDelete))
        );
    }

    @Test
    @Transactional
    public void DeletingCard_withNonValidUser_throwsUsernameNotFoundException() throws ValidationException {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("INVALID", "123")
        );

        assertThrows(UsernameNotFoundException.class, () -> paymentCardService.deleteCard(paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId()));
    }

    @Test
    @Transactional
    public void DeletingCard_withNonValidCardId_throwsNotFoundException() throws ValidationException {

        assertThrows(NotFoundException.class, () -> paymentCardService.deleteCard(-10L));
    }

    @Test
    @Transactional
    public void DeletingCard_withExistingButNotPermittedUser_throwsValidationException() throws ValidationException {
        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Test")
                .withLastName("Test")
                .withEmail(TEST_EMAIL + "2")
                .withPassword("123456789")
                .withBanned(false)
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withReadNews(List.of())
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street")
                .withHouseNr("1/a")
                .withZipCode(1010)
                .withFailedLoginAttempts(0)
                .build()
        );


        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(TEST_EMAIL + "2", "123456789")
        );

        assertThrows(ValidationException.class, () -> paymentCardService.deleteCard(paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId()));
    }

    @Test
    @Transactional
    public void getCardWithId_withValidCardId_returnsCorrectCard() throws ValidationException {
        PaymentCard correctCard = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER);

        PaymentCardForPaymentDto result = paymentCardService.getCardWithId(correctCard.getId());

        assertAll(
            () -> assertEquals(correctCard.getCardNumber(), result.cardNumber()),
            () -> assertEquals(correctCard.getCardHolderName(), result.cardHolderName()),
            () -> assertEquals(correctCard.getCvvNumber(), result.cvvNumber()),
            () -> assertEquals(correctCard.getExpiryDate(), result.expiryDate())
        );
    }

    @Test
    @Transactional
    public void GetCardWithId_withNonValidCardId_throwsNotFoundException() throws ValidationException {

        assertThrows(NotFoundException.class, () -> paymentCardService.getCardWithId(-10L));
    }

    @Test
    @Transactional
    public void getCardWithId_withNonValidUser_throwsUsernameNotFoundException() throws ValidationException {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("INVALID", "123")
        );

        assertThrows(UsernameNotFoundException.class, () -> paymentCardService.getCardWithId(paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId()));
    }

    @Test
    @Transactional
    public void gettingCardWithId_withExistingButNotPermittedUser_throwsValidationException() throws ValidationException {
        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Test")
                .withLastName("Test")
                .withEmail(TEST_EMAIL + "2")
                .withPassword("123456789")
                .withBanned(false)
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withReadNews(List.of())
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street")
                .withHouseNr("1/a")
                .withZipCode(1010)
                .withFailedLoginAttempts(0)
                .build()
        );


        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(TEST_EMAIL + "2", "123456789")
        );

        assertThrows(ValidationException.class, () -> paymentCardService.getCardWithId(paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId()));
    }

}