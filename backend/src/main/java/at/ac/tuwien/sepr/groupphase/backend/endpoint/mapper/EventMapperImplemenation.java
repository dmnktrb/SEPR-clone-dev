package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10SingleDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.sql.Blob;
import java.util.ArrayList;
import java.util.List;

@Component
public class EventMapperImplemenation {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;


    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public EventMapperImplemenation(EventRepository eventRepository, EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;

    }

    /**
     * Converts a list of {@link Event} entities into a single {@link EventTop10Dto} object.

     * @param events the list of {@link Event} entities to be converted.
     * @param month  the month for which sales figures are retrieved.
     * @return an {@link EventTop10Dto} containing aggregated data for the top 10 events for a specific month.
     */
    public EventTop10Dto eventEntityToEventTop10Dto(List<EventSalesProjection> events, String month) {
        List<EventTop10SingleDto> singleDtos = new ArrayList<>();
        for (EventSalesProjection event : events) {
            Long totalSaleFigures = eventRepository.getTotalSaleFigures(event.getId(), month);
            byte[] image = convertBlobToBytes(event.getImage()); // <<< hier
            singleDtos.add(eventMapper.eventToSingleDto(event, totalSaleFigures, image));
        }

        List<Long> eventIds = new ArrayList<>();
        List<String> titles = new ArrayList<>();
        List<byte[]> imageUrls = new ArrayList<>();
        List<String> mediaType = new ArrayList<>();
        List<Long> saleFigures = new ArrayList<>();

        for (EventTop10SingleDto event : singleDtos) {
            eventIds.add(event.eventId());
            titles.add(event.title());
            imageUrls.add(event.image());
            mediaType.add(event.mediaType());
            saleFigures.add(event.saleFigures());
        }

        return new EventTop10Dto(eventIds, titles, imageUrls, mediaType, saleFigures);
    }


    private byte[] convertBlobToBytes(Blob blob) {
        if (blob == null) {
            return null;
        }
        try {
            return blob.getBytes(1, (int) blob.length());
        } catch (Exception e) {
            LOGGER.error("Failed to convert Blob to byte[]", e);
            return null;
        }
    }

}
