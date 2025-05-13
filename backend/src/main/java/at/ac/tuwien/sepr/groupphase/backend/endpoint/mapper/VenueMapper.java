package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueWithPerformancesDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;


@Mapper(componentModel = "spring")
public interface VenueMapper {
    @Mapping(target = "id", source = "venue.id")
    @Mapping(target = "name", source = "venue.name")
    @Mapping(target = "street", source = "venue.street")
    @Mapping(target = "city", source = "venue.city")
    @Mapping(target = "country", source = "venue.country")
    @Mapping(target = "zipCode", source = "venue.zipCode")
    @Mapping(target = "performanceList", source = "performanceList")
    VenueWithPerformancesDto venueAndPerformancesToVenueWithPerformanceDto(Venue venue, List<Performance> performanceList);

}
