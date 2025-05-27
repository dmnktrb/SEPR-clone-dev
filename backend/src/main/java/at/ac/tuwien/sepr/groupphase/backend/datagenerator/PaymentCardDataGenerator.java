package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class PaymentCardDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> cardHolderNames = List.of(
        "Alice Johnson",
        "Bob Smith",
        "Charlie Davis",
        "Diana Evans",
        "Edward Frank"
    );

    private static final List<Long> cardNumbers = List.of(
        4111111111111111L, // Visa
        4012888888881881L, // Visa
        5555555555554444L, // Mastercard
        5105105105105100L, // Mastercard
        2223003122003222L  // Mastercard
    );

    private static final List<Long> cvvNumbers = List.of(
        123L,
        456L,
        789L,
        321L,
        654L
    );

    private static final List<LocalDate> expiryDates = List.of(
        LocalDate.now().plusYears(2),
        LocalDate.now().plusYears(3),
        LocalDate.now().plusYears(1),
        LocalDate.now().plusYears(4),
        LocalDate.now().plusYears(2)
    );

    private final PaymentCardRepository paymentCardRepository;
    private final ApplicationUserRepository applicationUserRepository;

    @Autowired
    public PaymentCardDataGenerator(PaymentCardRepository paymentCardRepository, ApplicationUserRepository applicationUserRepository) {
        this.paymentCardRepository = paymentCardRepository;
        this.applicationUserRepository = applicationUserRepository;
    }

    @Transactional
    public void generatePaymentCards() {
        LOGGER.info("=== Starting data generation for PaymentCard ===");

        if (paymentCardRepository.count() > 0) {
            LOGGER.info("Payment cards already generated");
            return;
        }

        // For demo, just take the first ApplicationUser (adjust as necessary)
        ApplicationUser user = applicationUserRepository.findAll().stream().findFirst().orElse(null);
        if (user == null) {
            LOGGER.warn("No ApplicationUser found, cannot generate payment cards");
            return;
        }

        List<PaymentCard> cardsToSave = new ArrayList<>();

        for (int i = 0; i < cardNumbers.size(); i++) {
            PaymentCard card = PaymentCard.PaymentCardBuilder.aPaymentCard()
                .withCardHolderName(cardHolderNames.get(i))
                .withCardNumber(cardNumbers.get(i))
                .withCvvNumber(cvvNumbers.get(i))
                .withExpiryDate(expiryDates.get(i))
                .withApplicationUser(user)
                .build();

            LOGGER.debug("Generated payment card: {}", card);
            cardsToSave.add(card);
        }

        paymentCardRepository.saveAll(cardsToSave);
        LOGGER.info("Saved {} payment cards", cardsToSave.size());
    }
}
