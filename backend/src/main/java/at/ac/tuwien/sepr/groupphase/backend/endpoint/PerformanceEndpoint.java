package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.stream.Stream;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/performance")
public class PerformanceEndpoint {
    private final PerformanceService performanceService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public PerformanceEndpoint(PerformanceService performanceService) {
        this.performanceService = performanceService;
    }

    @PermitAll
    @GetMapping(value = "/search/venues")
    @Operation(summary = "Get list of all Performances in a venue")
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


    @Secured("ROLE_USER")
    @GetMapping("/search")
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
    @Operation(summary = "Gets all the performances of a event")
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
}
