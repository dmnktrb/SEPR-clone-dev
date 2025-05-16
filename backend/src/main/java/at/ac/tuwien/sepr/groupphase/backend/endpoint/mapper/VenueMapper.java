package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleVenueDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface VenueMapper {
    @Mapping(target = "id", source = "venue.id")
    @Mapping(target = "name", source = "venue.name")
    @Mapping(target = "street", source = "venue.street")
    @Mapping(target = "city", source = "venue.city")
    @Mapping(target = "country", source = "venue.country")
    @Mapping(target = "zipCode", source = "venue.zipCode")
    SimpleVenueDto venueToSimpleVenueDto(Venue venue);

}
