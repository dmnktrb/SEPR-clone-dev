package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * Service implementation for handling event-related operations.
 * Specifically, this class contains logic to retrieve events associated with a given artist.
 */

@Service
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public EventServiceImpl(EventRepository eventRepository, EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
    }

    /**
     * Retrieves all events associated with a specific artist ID.
     * Converts each Event entity into a simplified DTO for API responses.
     *
     * @param id the ID of the artist
     * @return list of event response DTOs related to the given artist
     */
    @Override
    public List<EventResponseDto> getEventsOfOneArtist(Long id) {
        LOGGER.info("Getting events of one artist with id {}", id);
        List<Event> matchingEvents = this.eventRepository.findByArtists_Id(id);
        return matchingEvents.stream().map(event -> {
            EventResponseDto dto = new EventResponseDto();
            dto.setId(event.getId());
            dto.setTitle(event.getName());
            dto.setStageName(event.getStageName());
            dto.setBeginDate(event.getStartDate().toString());
            dto.setEndDate(event.getEndDate().toString());
            return dto;
        }).toList();
    }

    @Override
    public List<EventResponseDto> filterForEvents(SearchForEventsDto searchForEventsDto) {
        String name;
        if (searchForEventsDto.name() != null) {
            name = searchForEventsDto.name();
        } else {
            name = null;
        }

        String content;
        if (searchForEventsDto.content() != null) {
            content = searchForEventsDto.content();
        } else {
            content = null;
        }

        Integer minDuration;
        Integer maxDuration;
        if (searchForEventsDto.duration() != null) {
            minDuration = searchForEventsDto.duration() - 30;
            maxDuration = searchForEventsDto.duration() + 30;
        } else {
            minDuration = null;
            maxDuration = null;
        }
        LOGGER.info("Search parameters: name: " + name + ", content: " + content + ", minDuration: " + minDuration + ", maxDuration: " + maxDuration);

        List<Event> result = eventRepository.findByAttributes(minDuration, maxDuration, name, content);

        return result.stream()
            .map(eventMapper::eventToEventResponseDto)
            .toList();
    }
}
