package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.PermitAll;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * REST controller for handling event-related API endpoints.
 * This controller provides endpoints for users to retrieve information
 * about events
 */
@RestController
@RequestMapping(value = "/api/v1/events")
@CrossOrigin(origins = "http://localhost:4200")
public class EventEndpoint {
    private final EventService eventService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public EventEndpoint(EventService eventService) {
        this.eventService = eventService;
    }

    @PermitAll
    @GetMapping("/all")
    public ResponseEntity<List<BasicEventInfoDto>> getAllEventsInFuture() {
        LOGGER.info("Get all events from future");
        List<BasicEventInfoDto> events = eventService.getAllFutureEvents();
        return ResponseEntity.ok(events);
    }


    /**
     * Retrieves the top 10 most popular events for a given month.
     *
     * @param month the month for which to retrieve the top 10 events.
     * @return a {@link ResponseEntity} containing a list of {@link EventTop10Dto} objects and an HTTP status 200 (OK).
     */
    @PermitAll
    @GetMapping("/top10/{category}/{month}")
    public ResponseEntity<EventTop10Dto> getTop10EventsByMonth(@PathVariable("month") String month, @PathVariable("category") String category) {
        LOGGER.info("GET /api/v1/events/top10/{}/{}", category, month);
        EventTop10Dto top10Events = eventService.getTop10EventsByMonth(month, category);
        return ResponseEntity.ok(top10Events);
    }


    @PermitAll
    @Operation(summary = "Get list of Event hat fit Event Search Criteria")
    @GetMapping(path = "/upcoming/search/events")
    public List<EventResponseDto> getEventBySearchParam(@ModelAttribute SearchForEventsDto searchForEventsDto) {
        LOGGER.info("Getting events for search parameter {}", searchForEventsDto);
        return this.eventService.filterForEvents(searchForEventsDto);
    }

    @Secured("ROLE_USER")
    @Operation(summary = "Get event by performance ID")
    @GetMapping(path = "/upcoming/{id}")
    public EventResponseDto getEventByPerformanceId(@PathVariable("id") Long id) {
        LOGGER.info("Getting event for performance ID: {}", id);
        return this.eventService.getEventByPerformanceId(id);
    }

    @Secured("ROLE_USER")
    @Operation(summary = "Get EventInfoDto by event ID")
    @GetMapping(path = "/search/{id}")
    public EventResponseDto getEventInfoDtoById(@PathVariable("id") Long id) {
        LOGGER.info("Fetching EventInfoDto for event ID: {}", id);
        return this.eventService.getEventInfoDtoById(id);
    }


    @Secured("ROLE_ADMIN")
    @Operation(summary = "Create new event")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Event created successfully", content = @Content()),
        @ApiResponse(responseCode = "400", description = "Invalid input data (e.g., missing name or malformed JSON)",
            content = @Content(mediaType = "application/problem+json")),
        @ApiResponse(responseCode = "422", description = "Validation error (e.g., startDate after endDate)",
            content = @Content(mediaType = "application/problem+json")),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(mediaType = "application/problem+json"))
    })
    @PostMapping
    public ResponseEntity<Void> create(
        @Valid @RequestPart("eventData") CreateNewEventDto eventData,
        @RequestPart(value = "imageFile", required = false) MultipartFile imageFile
    ) throws ValidationException {
        LOGGER.info("POST /api/v1/events/create/{}", eventData);

        try {
            CreateNewEventDto eventWithImage = new CreateNewEventDto(
                eventData.name(),
                eventData.category(),
                eventData.description(),
                eventData.performances(),
                imageFile != null ? imageFile.getBytes() : null,
                imageFile != null ? imageFile.getContentType() : null
            );
            LOGGER.info("{}==========", eventWithImage.name());
            eventService.create(eventWithImage);
            return ResponseEntity.noContent().build();

        } catch (IOException e) {
            LOGGER.error("Error processing image file", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Error a needed argument was not given", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (NotFoundException e) {
            LOGGER.error("Given element could not be found {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    /**
     * Retrieves all Events where the artist is performing.
     *
     * @param artistId the id of the performing artist.
     *
     * @return a List of Events where the artist plays
     */
    @PermitAll
    @GetMapping(path = "/upcoming/search/artist/{id}")
    public List<EventResponseDto> getUpcomingEventsByArtist(@PathVariable(name = "id") Long artistId) {
        LOGGER.info("GET /api/v1/events/search/artists/{}", artistId);
        return this.eventService.findAllFutureEventsBasedOnArtist(artistId);
    }
}