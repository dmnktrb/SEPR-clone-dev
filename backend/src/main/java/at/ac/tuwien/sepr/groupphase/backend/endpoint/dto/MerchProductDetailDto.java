package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MerchProductDetailDto(
    @NotNull
    Long id,

    @NotNull
    String name,

    @NotNull
    String description,

    @NotNull
    Long price,

    @NotNull
    int itemsLeft,

    @NotNull
    boolean isReward,

    @NotNull
    MerchCategory category,

    @NotNull
    boolean isSigned,

    String artistName,

    List<Long> imageIds,

    List<String> sizing




) {


}
