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
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Operation(
        summary = "Get all upcoming events",
        description = "Returns a list of all events that are scheduled in the future."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "List of future events", content = @Content(array = @ArraySchema(schema = @Schema(implementation = BasicEventInfoDto.class)))
            )
    })
    public ResponseEntity<List<BasicEventInfoDto>> getAllEventsInFuture() {
        LOGGER.info("Get all events from future");
        List<BasicEventInfoDto> events = eventService.getAllFutureEvents();
        return ResponseEntity.ok(events);
    }

    @PermitAll
    @GetMapping("/top10/{category}/{month}")
    @Operation(
        summary = "Get top 10 events for a category in a month",
        description = "Returns the top 10 most popular events for a given category and month."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Top 10 events successfully retrieved",
            content = @Content(schema = @Schema(implementation = EventTop10Dto.class))),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid category or month format"),
        @ApiResponse(
            responseCode = "404",
            description = "No events found for the given category and month")
    })
    public ResponseEntity<EventTop10Dto> getTop10EventsByMonth(@PathVariable("month") String month, @PathVariable("category") String category) {
        LOGGER.info("GET /api/v1/events/top10/{}/{}", category, month);
        EventTop10Dto top10Events = eventService.getTop10EventsByMonth(month, category);
        return ResponseEntity.ok(top10Events);
    }


    @PermitAll
    @GetMapping(path = "/upcoming/search/events")
    @Operation(
        summary = "Get list of upcoming events by search parameters",
        description = "Returns a list of upcoming events that match the specified search criteria such as location, category, or time period.",
        tags = { "Events" }
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Events matching the search criteria",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EventResponseDto.class)))),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid search parameters")
    })
    public List<EventResponseDto> getEventBySearchParam(@ModelAttribute SearchForEventsDto searchForEventsDto) {
        LOGGER.info("Getting events for search parameter {}", searchForEventsDto);
        return this.eventService.filterForEvents(searchForEventsDto);
    }

    @PermitAll
    @GetMapping(path = "/upcoming/{id}")
    @Operation(
        summary = "Get event by performance ID",
        description = "Retrieves the event associated with the given performance ID."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Event found",
            content = @Content(schema = @Schema(implementation = EventResponseDto.class))),
        @ApiResponse(
            responseCode = "404",
            description = "No event found for the given performance ID")
    })
    public EventResponseDto getEventByPerformanceId(@PathVariable("id") Long id) {
        LOGGER.info("Getting event for performance ID: {}", id);
        return this.eventService.getEventByPerformanceId(id);
    }

    @PermitAll
    @GetMapping(path = "/search/{id}")
    @Operation(
        summary = "Get event info by event ID",
        description = "Fetches detailed information about an event using its ID."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Event found",
            content = @Content(schema = @Schema(implementation = EventResponseDto.class))),
        @ApiResponse(
            responseCode = "404",
            description = "Event not found for the given ID")
    })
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

    @PermitAll
    @GetMapping(path = "/upcoming/search/artist/{id}")
    @Operation(
        summary = "Get upcoming events for a specific artist",
        description = "Returns a list of all future events in which the specified artist is scheduled to perform."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "List of upcoming events for the artist",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EventResponseDto.class)))),
        @ApiResponse(
            responseCode = "404",
            description = "Artist not found or no upcoming events for this artist")
    })
    public List<EventResponseDto> getUpcomingEventsByArtist(@PathVariable(name = "id") Long artistId) {
        LOGGER.info("GET /api/v1/events/search/artists/{}", artistId);
        return this.eventService.findAllFutureEventsBasedOnArtist(artistId);
    }
}