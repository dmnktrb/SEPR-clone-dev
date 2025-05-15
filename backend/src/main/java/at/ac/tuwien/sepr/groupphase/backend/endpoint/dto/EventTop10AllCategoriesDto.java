package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

/**
 * DTO representing all top 10 events for each category.
 */
public record EventTop10AllCategoriesDto(
    EventTop10Dto allCategories,
    EventTop10Dto concertCategory,
    EventTop10Dto theaterCategory,
    EventTop10Dto operaCategory,
    EventTop10Dto festivalCategory

) {
}
