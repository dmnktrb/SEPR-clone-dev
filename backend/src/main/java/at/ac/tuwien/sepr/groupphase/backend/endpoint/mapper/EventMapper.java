package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10SingleDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import javax.sql.rowset.serial.SerialBlob;
import java.sql.Blob;
import java.sql.SQLException;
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

    @Mapping(target = "name", source = "dto.name")
    @Mapping(target = "category", source = "dto.category")
    @Mapping(target = "description", source = "dto.description")
    @Mapping(target = "startDate", source = "dto.startDate")
    @Mapping(target = "endDate", source = "dto.endDate")
    @Mapping(target = "stageName", source = "dto.stageName")
    @Mapping(target = "image", source = "dto.image")
    @Mapping(target = "mediaType", source = "dto.mediaType")
    @Mapping(target = "performances", ignore = true)
    Event createNewEventDtoToEvent(CreateNewEventDto dto);

    default Blob map(byte[] imageBytes) {
        if (imageBytes == null) {
            return null;
        }
        try {
            return new SerialBlob(imageBytes);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to convert byte[] to Blob", e);
        }
    }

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
