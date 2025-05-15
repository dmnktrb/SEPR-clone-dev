package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDate;

public interface EventSalesProjection {
    Long getId();
    String getName();
    String getDescription();
    byte[] getImage();
    String getVenue();
    String getStageName();
    String getCategory();
    LocalDate getStartDate();
    LocalDate getEndDate();
    Double getTotalSales();
}