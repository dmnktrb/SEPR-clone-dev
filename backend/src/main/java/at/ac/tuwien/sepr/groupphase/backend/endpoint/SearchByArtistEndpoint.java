package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.SearchByArtistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * REST controller for handling artist-based search operations.
 * Provides an endpoint to find artists by optional name components,
 * which can be used to find related events.
 */
@RestController
@RequestMapping(value = "/api/v1/search/artist")
public class SearchByArtistEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SearchByArtistService searchByArtistService;

    public SearchByArtistEndpoint(SearchByArtistService searchByArtistService) {
        this.searchByArtistService = searchByArtistService;
    }

    /**
     * Endpoint to search for all matching artists based on provided name components.
     * Accepts optional parameters for filtering by first name, last name, or stage/artist name.
     * Only accessible to authenticated users with the 'ROLE_USER' role.
     *
     * @param firstname  optional first name of the artist
     * @param lastname   optional last name of the artist
     * @param artistname optional stage/artist name
     * @return list of matching artists as SearchByArtistDto
     * @throws ValidationException if validation of input fails
     */
    @PermitAll
    @GetMapping(path = "/all")
    @Operation(
        summary = "Search for artists",
        description = "Search for all artists matching the given name components (first name, last name, artist name)"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of matching artists"),
        @ApiResponse(responseCode = "400", description = "Invalid input parameters")
    })
    public List<SearchByArtistDto> getAllMatchingArtists(
        @RequestParam(name = "firstname", required = false) String firstname,
        @RequestParam(name = "lastname", required = false) String lastname,
        @RequestParam(name = "artistname", required = false) String artistname
    ) throws ValidationException {
        LOGGER.info("GET /api/v1/search/artist/all with parameters: firstname:{} lastname: {} artistname: {}", firstname, lastname, artistname);
        SearchByArtistDto searchByArtistDto = new SearchByArtistDto(0L, firstname, lastname, artistname);
        return this.searchByArtistService.getAllMatchingArtists(searchByArtistDto);
    }

}
