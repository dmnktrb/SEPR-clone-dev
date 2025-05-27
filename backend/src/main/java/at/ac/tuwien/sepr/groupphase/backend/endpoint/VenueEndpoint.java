package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByVenuesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleVenueDto;
import at.ac.tuwien.sepr.groupphase.backend.service.VenueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Role;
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

    @PermitAll
    @GetMapping(value = "/search")
    @Operation(summary = "Search for venues based on name and/or location criteria")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully returned matching venues")
    })
    public List<SimpleVenueDto> filterForVenues(@ModelAttribute SearchByVenuesDto searchByVenuesDto) {
        LOGGER.info("GET /api/v1/venue/{}", searchByVenuesDto);
        return venueService.filterForVenues(searchByVenuesDto);
    }
}
