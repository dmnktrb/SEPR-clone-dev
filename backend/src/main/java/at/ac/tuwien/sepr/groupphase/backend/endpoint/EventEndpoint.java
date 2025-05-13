package at.ac.tuwien.sepr.groupphase.backend.endpoint;

<<<<<<< HEAD
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageInquiryDto;
=======
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseBasedOnArtistIdDto;
>>>>>>> dev
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
<<<<<<< HEAD
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
=======
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
>>>>>>> dev
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
<<<<<<< HEAD
import java.util.stream.Stream;
=======
import java.util.List;
>>>>>>> dev

/**
 * REST controller for handling event-related API endpoints.
 * This controller provides endpoints for users to retrieve information
 * about events, particularly events associated with a specific artist.
 */
@RestController
@RequestMapping(value = "/api/v1/events")
public class EventEndpoint {
    private final EventService eventService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public EventEndpoint(EventService eventService) {
        this.eventService = eventService;
    }

    @Secured("ROLE_ADMIN")
    @Operation(summary = "Get all draft events", description = "Retrieves all events that are marked as drafts")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved draft events"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/drafts")
    public Stream<EventListDto> findEventsInDraft() {
        LOGGER.info("GET " + "event/drafts");
        return eventService.findEventsInDraft();
    }

    /**
     * Retrieves all upcoming events for a specific artist by their ID.
     * Access is restricted to users with the "ROLE_USER" authority.
     *
     * @param artistId the ID of the artist to search events for
     * @return a list of events associated with the given artist
     */
    @Secured("ROLE_USER")
    @GetMapping(path = "/upcoming/search/events/artist/{artistId}")
    public List<EventResponseBasedOnArtistIdDto> getEvents(@PathVariable("artistId") Long artistId) {
        LOGGER.info("Getting events for artist {}", artistId);
        return this.eventService.getEventsOfOneArtist(artistId);
    }

}
