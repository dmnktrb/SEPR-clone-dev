package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.SearchByArtistService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * Endpoint used to search for events by artist.
 */
@RestController
@RequestMapping(value = "/api/v1/search/artist")
public class SearchByArtistEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SearchByArtistService searchByArtistService;

    public SearchByArtistEndpoint(SearchByArtistService searchByArtistService) {
        this.searchByArtistService = searchByArtistService;
    }

    @PreAuthorize("hasRole('ROLE_USER')")
    @GetMapping
    public List<EventInfoDto> searchForEventsByArtist(
        @RequestParam(name = "firstName", required = false) String firstName,
        @RequestParam(name = "lastName", required = false) String lastName,
        @RequestParam(name = "bandName", required = false) String bandName,
        @RequestParam(name = "stageName", required = false) String stageName) throws ValidationException {

        LOGGER.info("GET /api/v1/search/artist with parameters: firstName:{} lastName: {} bandName: {} stageName: {}", firstName, lastName, bandName, stageName);
        SearchByArtistDto searchByArtistDto = new SearchByArtistDto(firstName, lastName, bandName, stageName);
        return this.searchByArtistService.searchForEventsByArtist(searchByArtistDto);
    }

}
