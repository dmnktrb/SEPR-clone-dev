package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceSeatingPlanDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/performance")
public class PerformanceEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceService performanceService;
    private final TicketService ticketService;

    public PerformanceEndpoint(PerformanceService performanceService, TicketService ticketService) {
        this.performanceService = performanceService;
        this.ticketService = ticketService;
    }

    @PermitAll
    @GetMapping(value = "/search/venues")
    @Operation(
        summary = "Get all performances of a venue",
        description = "Returns a list of all performances that take place in the specified venue."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of performances",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = SimplePerformanceDto.class)))),
        @ApiResponse(responseCode = "404", description = "Venue not found")
    })
    public List<SimplePerformanceDto> getAllPerformancesOfVenue(@RequestParam("venueId") Long venueId) {
        try {
            LOGGER.info("GET /api/v1/performance/{}", venueId);
            return performanceService.getAllPerformancesOfVenue(venueId);
        } catch (NotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }


    @PermitAll
    @PostMapping ("/search")
    @Operation(
        summary = "Search for performances with filters",
        description = "Returns a stream of performances that match the given search criteria."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of performances",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PerformanceInfoDto.class)))),
        @ApiResponse(responseCode = "400", description = "Invalid search filters provided")
    })
    public Stream<PerformanceInfoDto> searchPerformances(@RequestBody SearchForPerformanceDto dto) throws ValidationException {

        LOGGER.info("Searching performances with filters: filters={}", dto);

        try {
            return performanceService.getPerformancesByFilters(dto);
        } catch (ValidationException e) {
            throw new RuntimeException(e);
        }
    }

    @PermitAll
    @GetMapping("/search/events")
    @Operation(
        summary = "Get all performances of an event",
        description = "Returns a list of all performances that are part of a given event."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of performances",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = SimplePerformanceDto.class)))),
        @ApiResponse(responseCode = "404", description = "Event not found")
    })
    public List<SimplePerformanceDto> getAllPerformancesOfEvent(@RequestParam("eventId") Long eventId) {
        LOGGER.info("GET /api/v1/performance/search/event{}", eventId);
        try {
            return performanceService.getAllPerformancesOfEvent(eventId);
        } catch (NotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @PermitAll
    @GetMapping("/{performanceId}/seats")
    @Operation(
        summary = "Get seating information for a performance (which seats are already booked/reserved)",
        description = "Retrieves all seat information (row, column, status) for already gone seats (booked/reserved) for a specific performance"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",  description = "Successfully retrieved seat information",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = SeatInfoDto.class)))),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid performance ID provided"),
        @ApiResponse(
            responseCode = "404",
            description = "Performance not found")
    }
    )
    public ResponseEntity<List<SeatInfoDto>> getSeatingInfoForPerformance(
        @PathVariable("performanceId") Long performanceId) {

        if (performanceId == null || performanceId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        List<SeatInfoDto> seats = ticketService.getSeatingInfoForPerformance(performanceId)
            .collect(Collectors.toList());

        return ResponseEntity.ok(seats);
    }

    @PermitAll
    @GetMapping("/{performanceId}/seatinfo")
    @Operation(
        summary = "Get information for a performance's seat selection page",
        description = "Retrieves all necessary information about a performance for displaying on the seat selection page (e.g., name, time, prices)."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved performance information",
            content = @Content(schema = @Schema(implementation = PerformanceSeatingPlanDto.class))),
        @ApiResponse(responseCode = "404", description = "Performance not found")
    })
    public ResponseEntity<PerformanceSeatingPlanDto> getPerformanceSeatSelectionInfos(
        @PathVariable("performanceId") Long performanceId) {
        return ResponseEntity.ok(performanceService.getPerformanceSeatSelectionInfos(performanceId));
    }

}
