package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import org.springframework.stereotype.Service;


import java.util.List;



public interface EventService {


    EventTop10Dto getTop10EventsByMonth(String month, String category);

    List<BasicEventInfoDto> getAllFutureEvents();

    /**
     * Filters for Events with a list of attributs.
     *
     * @param searchForEventsDto the query for filtering
     * @return a list of events that are valid with this query
     */
    List<EventResponseDto> filterForEvents(SearchForEventsDto searchForEventsDto);

    /**
     * Create a new event.
     *
     * @param event event dto containing information for creation
     * @throws ValidationException if a value is invalid
     * @throws IllegalArgumentException if a value is invalid
     * @throws NotFoundException if a given entity with id is not found
     */
    void create(CreateNewEventDto event) throws ValidationException, IllegalArgumentException, NotFoundException;


    EventResponseDto getEventByPerformanceId(Long performanceId);

    EventResponseDto getEventInfoDtoById(Long eventId);

    /**
     * Returns all future events where the Artist with the given Id will perform.
     *
     * @param artistId the id of the artist performing
     * @return a List of Events where the Artist will play
     */
    List<EventResponseDto> findAllFutureEventsBasedOnArtist(Long artistId);


}
