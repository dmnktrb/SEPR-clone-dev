package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record SimpleMerchProductDto(
    Long id,
    String name,
    String description,
    Long price,
    boolean signed,
    boolean reward,
    int itemsLeft
) {}