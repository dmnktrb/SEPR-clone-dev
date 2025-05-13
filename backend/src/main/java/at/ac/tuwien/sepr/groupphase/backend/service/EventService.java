package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;

import java.util.List;
import java.util.stream.Stream;

public interface EventService {

    List<EventResponseBasedOnArtistIdDto> getEventsOfOneArtist(Long id);

}
