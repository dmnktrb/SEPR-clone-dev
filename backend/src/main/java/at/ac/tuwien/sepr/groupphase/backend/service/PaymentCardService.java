package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.List;

public interface PaymentCardService {

    public List<SavedCardDisplayDto> getCardsOfUser() throws ValidationException;

    public void saveCard(PaymentCardForPaymentDto paymentCardForPaymentDto) throws ValidationException;

    public void deleteCard(Long id) throws ValidationException;

    public PaymentCardForPaymentDto getCardWithId(Long id) throws ValidationException;
}
