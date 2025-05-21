package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PaymentCardMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PaymentCardService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.PaymentCardValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Service
public class PaymentCardServiceImpl implements PaymentCardService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PaymentCardRepository paymentCardRepository;
    private final PaymentCardMapper paymentCardMapper;
    private final PaymentCardValidator paymentCardValidator;

    private final ApplicationUserRepository applicationUserRepository;

    @Autowired
    public PaymentCardServiceImpl(PaymentCardRepository paymentCardRepository,
                                  ApplicationUserRepository applicationUserRepository,
                                  PaymentCardMapper paymentCardMapper,
                                  PaymentCardValidator paymentCardValidator) {
        this.paymentCardRepository = paymentCardRepository;
        this.applicationUserRepository = applicationUserRepository;
        this.paymentCardMapper = paymentCardMapper;
        this.paymentCardValidator = paymentCardValidator;
    }


    @Override
    public List<SavedCardDisplayDto> getCardsOfUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        ApplicationUser user = applicationUserRepository.findUserByEmail(email);

        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        List<PaymentCard> cardList = paymentCardRepository.findAllByApplicationUserId(user.getId());

        List<SavedCardDisplayDto> result = cardList.stream()
            .map(paymentCardMapper::mapPaymentCardToSavedCardDisplayDto)
            .toList();


        return result;
    }

    @Transactional
    @Override
    public void saveCard(PaymentCardForPaymentDto paymentCardForPaymentDto) throws ValidationException {
        LOGGER.info(paymentCardForPaymentDto.cardNumber().toString());
        paymentCardValidator.validatePaymentCardForPaymentDtoForSaving(paymentCardForPaymentDto);
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        ApplicationUser user = applicationUserRepository.findUserByEmail(email);

        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        PaymentCard paymentCard = PaymentCard.PaymentCardBuilder.aPaymentCard()
            .withCardNumber(paymentCardForPaymentDto.cardNumber())
            .withExpiryDate(paymentCardForPaymentDto.expiryDate())
            .withCardHolderName(paymentCardForPaymentDto.cardHolderName())
            .withCvvNumber(paymentCardForPaymentDto.cvvNumber())
            .withApplicationUser(user)
            .build();

        paymentCardRepository.save(paymentCard);
    }

    @Override
    public void deleteCard(Long id) {

    }

    @Override
    public void getCardWithId(Long id) {

    }
}
