package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;

import java.util.List;

public interface EventService {

    List<EventResponseBasedOnArtistIdDto> getEventsOfOneArtist(Long id);

    /**
     * Filters for Events with a list of attributs.
     *
     * @param searchForEventsDto the query for filtering
     * @return a list of events that are valid with this query
     */
    List<Event> filterForEvents(SearchForEventsDto searchForEventsDto);
}
