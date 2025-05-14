package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10AllCategoriesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping(value = "/api/v1/events")
public class EventEndpoint {
    private final EventService eventService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public EventEndpoint(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * Retrieves the top 10 most popular events for a given month.
     *
     * @param month the month for which to retrieve the top 10 events.
     * @return a {@link ResponseEntity} containing a list of {@link EventTop10Dto} objects and an HTTP status 200 (OK).
     */
    @PermitAll
    @GetMapping("/top10/{month}")
    public ResponseEntity<List<EventTop10Dto>> getTop10EventsByMonth(@PathVariable("month") String month) {
        LOGGER.info("GET /api/v1/events/top10/{}", month);
        List<EventTop10Dto> top10Events = eventService.getTop10EventsByMonth(month);
        return ResponseEntity.ok(top10Events);
    }



}
