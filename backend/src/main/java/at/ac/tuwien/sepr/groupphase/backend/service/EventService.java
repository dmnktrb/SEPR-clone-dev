package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10AllCategoriesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;


import java.util.List;

public interface EventService {


    List<EventTop10Dto> getTop10EventsByMonth(String month);

    List<EventResponseBasedOnArtistIdDto> getEventsOfOneArtist(Long id);
    List<EventResponseDto> getEventsOfOneArtist(Long id);

    /**
     * Filters for Events with a list of attributs.
     *
     * @param searchForEventsDto the query for filtering
     * @return a list of events that are valid with this query
     */
    List<EventResponseDto> filterForEvents(SearchForEventsDto searchForEventsDto);
}
