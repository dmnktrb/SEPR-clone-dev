package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SearchByArtistService {

    List<SearchByArtistDto> getAllMatchingArtists(SearchByArtistDto searchByArtistDto) throws ValidationException;

}
