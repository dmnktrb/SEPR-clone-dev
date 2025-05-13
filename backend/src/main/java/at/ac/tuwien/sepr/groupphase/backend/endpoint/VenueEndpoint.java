package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByVenuesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueWithPerformancesDto;
import at.ac.tuwien.sepr.groupphase.backend.service.VenueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/venue")
public class VenueEndpoint {
    private final VenueService venueService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public VenueEndpoint(VenueService venueService) {
        this.venueService = venueService;
    }

    @Secured("ROLE_USER")
    @GetMapping(value = "/search")
    @Operation(summary = "Get list of Performances that fit Venue Search Criteria", security = @SecurityRequirement(name = "apiKey"))
    @PermitAll
    public List<VenueWithPerformancesDto> filterForVenues(@ModelAttribute SearchByVenuesDto searchByVenuesDto) {
        LOGGER.info("GET /api/v1/performance/{}", searchByVenuesDto);
        return venueService.filterForVenues(searchByVenuesDto);
    }
}
