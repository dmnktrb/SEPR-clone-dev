package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;

public interface PaymentCardService {

    public void getCardWithUserId(Long userId);

    public void saveCard(PaymentCard paymentCard);

    public void deleteCard(Long id);

    public void getCardWithId(Long id);
}
