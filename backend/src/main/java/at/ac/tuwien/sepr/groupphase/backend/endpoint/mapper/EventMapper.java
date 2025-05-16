package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10SingleDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;


@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(target = "eventId", source = "event.id")
    @Mapping(target = "title", source = "event.name")
    @Mapping(target = "image", source = "image")
    @Mapping(target = "saleFigures", source = "saleFigures")
    EventTop10SingleDto eventToSingleDto(EventSalesProjection event, Long saleFigures, byte[] image);

    @Mapping(target = "id", source = "event.id")
    @Mapping(target = "name", source = "event.name")
    MinimalEventInfoDto eventToMinimalEventInfoDto(Event event);

    @Mapping(source = "name", target = "title")
    @Mapping(source = "startDate", target = "beginDate", qualifiedByName = "toStringDate")
    @Mapping(source = "endDate", target = "endDate", qualifiedByName = "toStringDate")
    @Mapping(source = "artists", target = "artistName", qualifiedByName = "mapFirstArtistName")
    EventResponseDto eventToEventResponseDto(Event event);

    @Named("toStringDate")
    static String toStringDate(java.time.LocalDateTime date) {
        return date != null ? date.toString() : null;
    }

    @Named("mapFirstArtistName")
    static String mapFirstArtistName(List<Artist> artists) {
        if (artists == null || artists.isEmpty()) {
            return null;
        }
        return artists.get(0).getArtistName();
    }
}
