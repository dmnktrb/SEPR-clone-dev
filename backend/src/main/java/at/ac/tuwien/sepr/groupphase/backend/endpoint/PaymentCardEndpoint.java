package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.service.PaymentCardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/paymentCard")
public class PaymentCardEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PaymentCardService paymentCardService;

    @Autowired
    public PaymentCardEndpoint(PaymentCardService paymentCardService) {
        this.paymentCardService = paymentCardService;
    }


    public void getCardWithUserId(Long userId) {
        return;
    }

    public void saveCard(PaymentCard paymentCard) {
        return;

    }

    public void deleteCard(Long id) {
        return;
    }

    public void getCardWithId(Long id) {
        return;
    }

}
