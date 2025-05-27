package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

public interface InvoiceProjection {

    Long getInvoiceId();

    Long getOrderId();

    Long getCustomerId();

    String getCustomerName();

    String getCustomerEmail();

    String getCustomerCountry();

    String getCustomerStreet();

    String getCustomerHouseNumber();

    String getCustomerCity();

    String getEventName();

    String getVenueEvent();

    LocalDateTime getPerformanceDate();

    LocalDateTime getInvoiceDate();

    LocalDateTime getOrderDate();

    Long getTotalPrice();

    PaymentStatus getPaymentStatusEnum();

}
