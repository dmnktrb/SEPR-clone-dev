package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;

import java.util.stream.Stream;

public interface EventService {

    /**
     * Get the events which are still in the draft.
     */
    Stream<EventListDto> findEventsInDraft();

}
