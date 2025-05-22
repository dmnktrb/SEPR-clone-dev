package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10SingleDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import javax.sql.rowset.serial.SerialBlob;
import java.sql.Blob;
import java.sql.SQLException;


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
    @Mapping(source = "category", target = "categoryName", qualifiedByName = "mapCategoryToCategoryName")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "mediaType", target = "mediaType")
    @Mapping(source = "image", target = "image", qualifiedByName = "blobToByteArray")
    EventResponseDto eventToEventResponseDto(Event event);

    @Named("blobToByteArray")
    default byte[] blobToByteArray(Blob blob) {
        if (blob == null) {
            return null;
        }
        try {
            return blob.getBytes(1, (int) blob.length());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to convert Blob to byte[]", e);
        }
    }

    @Named("toStringDate")
    static String toStringDate(java.time.LocalDateTime date) {
        return date != null ? date.toString() : null;
    }

    @Named("mapCategoryToCategoryName")
    static String mapFirstArtistName(Category category) {
        return category.name();
    }
}
