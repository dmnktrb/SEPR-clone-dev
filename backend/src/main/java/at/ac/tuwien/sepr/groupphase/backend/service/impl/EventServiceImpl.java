package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.List;

/**
 * Service implementation for handling event-related operations.
 * Specifically, this class contains logic to retrieve events associated with a given artist.
 */

@Service
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public List<BasicEventInfoDto> getAllFutureEvents() {
        LOGGER.info("Getting all future events");
        return eventRepository.findByStartDateGreaterThan(LocalDate.now()).stream()
            .map(event -> new BasicEventInfoDto(
                event.getName(),
                event.getDescription(),
                event.getId()
            ))
            .toList();
    }

    /**
     * Retrieves all events associated with a specific artist ID.
     * Converts each Event entity into a simplified DTO for API responses.
     *
     * @param id the ID of the artist
     * @return list of event response DTOs related to the given artist
     */
    @Override
    public List<EventResponseBasedOnArtistIdDto> getEventsOfOneArtist(Long id) {
        LOGGER.info("Getting events of one artist with id {}", id);
        List<Event> matchingEvents = this.eventRepository.findByArtists_Id(id);
        return matchingEvents.stream().map(event -> {
            EventResponseBasedOnArtistIdDto dto = new EventResponseBasedOnArtistIdDto();
            dto.setId(event.getId());
            dto.setTitle(event.getName());
            dto.setVenue(event.getVenue());
            dto.setStageName(event.getStageName());
            dto.setBeginDate(event.getStartDate().toString());
            dto.setEndDate(event.getEndDate().toString());
            return dto;
        }).toList();
    }
}
