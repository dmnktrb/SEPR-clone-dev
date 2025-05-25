package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.sql.Blob;
import java.time.LocalDate;

public interface EventSalesProjection {
    Long getId();

    String getName();

    String getDescription();

    Blob getImage();

    String getVenue();

    String getMediaType();

    String getStageName();

    String getCategory();

    LocalDate getStartDate();

    LocalDate getEndDate();

    Double getTotalSales();
}