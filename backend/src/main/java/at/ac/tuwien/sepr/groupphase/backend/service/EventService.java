package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;

import java.util.List;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;


public interface EventService {

    List<EventResponseBasedOnArtistIdDto> getEventsOfOneArtist(Long id);

    List<BasicEventInfoDto> getAllFutureEvents();

}
