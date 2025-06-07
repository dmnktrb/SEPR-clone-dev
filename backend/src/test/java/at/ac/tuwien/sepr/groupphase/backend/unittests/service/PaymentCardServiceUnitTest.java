package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.PaymentCardServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.PaymentCardValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentCardType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PaymentCardMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@Transactional
public class PaymentCardServiceUnitTest {
    @Mock
    private PaymentCardRepository paymentCardRepository;

    @Mock
    private ApplicationUserRepository applicationUserRepository;

    @Mock
    private PaymentCardMapper paymentCardMapper;

    @Mock
    private PaymentCardValidator paymentCardValidator;

    @InjectMocks
    private PaymentCardServiceImpl service;

    private ApplicationUser testUser;

    @BeforeEach
    void setUp() {
        paymentCardRepository.deleteAll();
        applicationUserRepository.deleteAll();

        testUser = ApplicationUser.Builder.anApplicationUser()
            .withId(1L)
            .withEmail("test@test.com")
            .build();

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(testUser.getEmail(), null)
        );

        when(applicationUserRepository.findUserByEmail(any()))
            .thenReturn(testUser);
    }

    @Test
    void getCardsOfUser_returnsListOfCards_whenUserHasCards() throws ValidationException {
        PaymentCard card = new PaymentCard();
        card.setApplicationUser(testUser);

        SavedCardDisplayDto mockCard = new SavedCardDisplayDto(
            1L,
            "1111",
            "Max Mustermann",
            Date.from(LocalDate.now().plusYears(2).atStartOfDay(ZoneId.systemDefault()).toInstant()),
            PaymentCardType.VISA
        );

        when(paymentCardRepository.findAllByApplicationUserId(testUser.getId()))
            .thenReturn(List.of(card));
        when(paymentCardMapper.mapPaymentCardToSavedCardDisplayDto(card)).thenReturn(mockCard);

        List<SavedCardDisplayDto> result = service.getCardsOfUser();
        Assertions.assertAll(
            () -> Assertions.assertEquals(1, result.size()),
            () -> Assertions.assertEquals("VISA", result.get(0).paymentCardType().toString())
        );
        verify(paymentCardRepository).findAllByApplicationUserId(testUser.getId());
    }

    @Test
    void saveCard_savesCard_whenCardValid() throws ValidationException {
        PaymentCardForPaymentDto dto = new PaymentCardForPaymentDto(
            "Max Mustermann",
            4111111111111111L,
            123L,
            LocalDate.now().plusYears(2)
        );

        when(paymentCardValidator.validatePaymentCardForPaymentDtoForSaving(dto)).thenReturn(true);

        service.saveCard(dto);

        verify(paymentCardValidator).validatePaymentCardForPaymentDtoForSaving(dto);
        verify(paymentCardRepository).save(any(PaymentCard.class));
    }

    @Test
    void deleteCard_deletesCardSuccessfully_whenCardExists() throws ValidationException {
        PaymentCard card = new PaymentCard();
        card.setId(1L);
        card.setApplicationUser(testUser);

        when(paymentCardRepository.findById(1L)).thenReturn(Optional.of(card));

        service.deleteCard(1L);

        verify(paymentCardRepository).delete(card);
    }

    @Test
    void deleteCard_throwsValidationException_whenNotPermittedUserCallsMethod() {
        ApplicationUser anotherUser = ApplicationUser.Builder.anApplicationUser()
            .withId(2L)
            .withEmail("other@test.com")
            .build();

        PaymentCard card = new PaymentCard();
        card.setId(1L);
        card.setApplicationUser(anotherUser);

        when(paymentCardRepository.findById(1L)).thenReturn(Optional.of(card));

        ValidationException exception = Assertions.assertThrows(ValidationException.class, () -> service.deleteCard(1L));
    }

    @Test
    void getCardWithId_returnsCard_whenCorrectUserCallsMethod() throws ValidationException {
        PaymentCard card = new PaymentCard();
        card.setId(1L);
        card.setApplicationUser(testUser);

        PaymentCardForPaymentDto dto = new PaymentCardForPaymentDto("Max Mustermann", 4111111111111111L, 123L, LocalDate.now().plusYears(1));

        when(paymentCardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(paymentCardMapper.mapPaymentCardToPaymentCardForPaymentDto(card)).thenReturn(dto);

        PaymentCardForPaymentDto result = service.getCardWithId(1L);

        Assertions.assertEquals("Max Mustermann", result.cardHolderName());
        verify(paymentCardRepository).findById(1L);
    }

    @Test
    void getCardWithId_throwsValidationException_whenNotPermittedUserCallsMethod() throws ValidationException {
        ApplicationUser anotherUser = ApplicationUser.Builder.anApplicationUser()
            .withId(2L)
            .withEmail("other@test.com")
            .build();

        PaymentCard card = new PaymentCard();
        card.setId(1L);
        card.setApplicationUser(anotherUser);

        when(paymentCardRepository.findById(1L)).thenReturn(Optional.of(card));

        ValidationException exception = Assertions.assertThrows(ValidationException.class, () -> service.getCardWithId(1L));
    }

    @Test
    void getCardWithId_throwsNotFoundException_whenCardNotFound() {
        when(paymentCardRepository.findById(99L)).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> service.getCardWithId(99L));
    }

    @Test
    void deleteCard_throwsValidationException_whenCardNotFound() {
        Long cardId = 123L;

        when(paymentCardRepository.findById(cardId)).thenReturn(Optional.empty());

        NotFoundException ex = Assertions.assertThrows(NotFoundException.class, () ->
            service.deleteCard(cardId)
        );

        verify(paymentCardRepository).findById(cardId);
    }
}


