package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SearchByArtistService {

    /**
     * Searches for all events where a specific artists performs.
     *
     * @param searchByArtistDto the information about the artists in question
     * @return a list with information about all events where the artists performs
     */
    List<EventInfoDto> searchForEventsByArtist(SearchByArtistDto searchByArtistDto) throws ValidationException;

}
