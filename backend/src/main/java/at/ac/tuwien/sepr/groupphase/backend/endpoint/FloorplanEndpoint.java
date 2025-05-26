package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FloorplanListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.service.FloorplanService;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/v1/floorplans")
public class FloorplanEndpoint {
    private final FloorplanService floorplanService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public FloorplanEndpoint(FloorplanService floorplanService) {
        this.floorplanService = floorplanService;
    }

    @PermitAll
    @GetMapping
    @Operation(
        summary = "Return all floorplans",
        description = "Retrieves all flooplans from the db and returns their name "
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",  description = "Successfully retrieved seat information",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = SeatInfoDto.class)))),
    })
    public ResponseEntity<List<FloorplanListDto>> getSeatingInfoForPerformance() {
        List<FloorplanListDto> seats = floorplanService.findAll();

        return ResponseEntity.ok(seats);
    }

}
