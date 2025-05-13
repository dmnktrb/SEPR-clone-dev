package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;

import java.util.List;

public interface EventService {

    List<EventResponseBasedOnArtistIdDto> getEventsOfOneArtist(Long id);

}
