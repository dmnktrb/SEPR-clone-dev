package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.stream.Stream;

@RestController
@RequestMapping(value = "/api/v1/performance")
public class PerformanceEndpoint {
    private final PerformanceService performanceService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public PerformanceEndpoint(PerformanceService performanceService) {
        this.performanceService = performanceService;
    }

    @Secured("ROLE_USER")
    @GetMapping("/search")
    public Stream<PerformanceInfoDto> searchPerformances(
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate,
        @RequestParam(required = false) Long maxPrice,
        @RequestParam(required = false) Long eventId,
        @RequestParam(required = false) Long venueId) throws ValidationException {

        LOGGER.info("Searching performances with filters: startDate={}, endDate={}, maxPrice={}, eventId={}, venueId={}",
            startDate, endDate, maxPrice, eventId, venueId);

        SearchForPerformanceDto searchDto = new SearchForPerformanceDto(
            startDate,
            endDate,
            maxPrice,
            eventId,
            venueId
        );

        return performanceService.getPerformancesByFilters(searchDto);
    }
}
