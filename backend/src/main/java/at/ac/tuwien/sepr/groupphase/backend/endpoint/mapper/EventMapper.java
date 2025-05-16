package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10SingleDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;


@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(target = "eventId", source = "event.id")
    @Mapping(target = "title", source = "event.name")
    @Mapping(target = "image", source = "event.image")
    @Mapping(target = "saleFigures", source = "saleFigures")
    EventTop10SingleDto eventToSingleDto(Event event, Long saleFigures);

    @Mapping(target = "id", source = "event.id")
    @Mapping(target = "name", source = "event.name")
    MinimalEventInfoDto eventToMinimalEventInfoDto(Event event);

    @Mapping(target = "name", source = "dto.name")
    @Mapping(target = "category", source = "dto.category")
    @Mapping(target = "description", source = "dto.description")
    @Mapping(target = "startDate", source = "dto.startDate")
    @Mapping(target = "endDate", source = "dto.endDate")
    @Mapping(target = "stageName", source = "dto.stageName")
    @Mapping(target = "image", source = "dto.image")
    @Mapping(target = "mediaType", source = "dto.mediaType")
    @Mapping(target = "performances", ignore = true) // <-- this tells MapStruct to ignore setting this field
    Event createNewEventDtoToEvent(CreateNewEventDto dto);

    @Mapping(source = "name", target = "title")
    @Mapping(source = "startDate", target = "beginDate", qualifiedByName = "toStringDate")
    @Mapping(source = "endDate", target = "endDate", qualifiedByName = "toStringDate")
    EventResponseDto eventToEventResponseDto(Event event);


    @Named("toStringDate")
    static String toStringDate(java.time.LocalDateTime date) {
        return date != null ? date.toString() : null;
    }
}
