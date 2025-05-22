package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Mapper(componentModel = "spring")
public interface PaymentCardMapper {

    @Mapping(target = "lastFourDigits", source = "cardNumber", qualifiedByName = "mapLastFourDigits")
    @Mapping(target = "cartHolderName", source = "cardHolderName")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "expiryDate", source = "expiryDate", qualifiedByName = "mapToDate")
    SavedCardDisplayDto mapPaymentCardToSavedCardDisplayDto(PaymentCard paymentCard);

    @Mapping(source = "cardHolderName", target = "cardHolderName")
    @Mapping(source = "cardNumber", target = "cardNumber")
    @Mapping(source = "cvvNumber", target = "cvvNumber")
    @Mapping(source = "expiryDate", target = "expiryDate")
    PaymentCardForPaymentDto mapPaymentCardToPaymentCardForPaymentDto(PaymentCard paymentCard);

    @Named("mapLastFourDigits")
    default String mapLastFourDigits(Long cardNumber) {
        if (cardNumber == null) {
            return null;
        }
        String numberStr = cardNumber.toString();
        return numberStr.length() >= 4
            ? numberStr.substring(numberStr.length() - 4)
            : numberStr;
    }

    @Named("mapToDate")
    default Date mapToDate(LocalDate localDate) {
        return localDate == null
            ? null
            : Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }


}

