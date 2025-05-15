package at.ac.tuwien.sepr.groupphase.backend.service;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;


import java.util.List;

public interface EventService {


    EventTop10Dto getTop10EventsByMonth(String month, String category);

    List<EventResponseBasedOnArtistIdDto> getEventsOfOneArtist(Long id);

}
