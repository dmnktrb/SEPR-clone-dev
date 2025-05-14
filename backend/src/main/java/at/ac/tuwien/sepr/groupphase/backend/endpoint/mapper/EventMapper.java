package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface EventMapper {
    @Mapping(target = "id", source = "event.id")
    @Mapping(target = "name", source = "event.name")
    MinimalEventInfoDto eventToMinimalEventInfoDto(Event event);

}
