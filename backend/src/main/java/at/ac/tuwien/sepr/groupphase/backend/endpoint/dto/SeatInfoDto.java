package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record SeatInfoDto(
    @NotNull
    int rowNr,

    @NotNull
    int colNr,

    @NotNull
    PaymentStatus status
) {
}
