package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.PermitAll;
import jakarta.websocket.server.PathParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/v1/merch")
public class MerchProductEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final MerchProductService merchProductService;

    @Autowired
    public MerchProductEndpoint(MerchProductService merchProductService) {
        this.merchProductService = merchProductService;
    }

    @PermitAll
    @GetMapping("/{id}")
    @Operation(summary = "Find a merchandise product by ID", description = "Returns the merchandise product with the specified ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Found the merchandise product"),
        @ApiResponse(responseCode = "404", description = "Merchandise product not found")
    })
    public ResponseEntity<MerchProductDetailDto> findById(@PathVariable("id") Long id) {
        try {
            MerchProductDetailDto dto = merchProductService.findById(id);
            return ResponseEntity.ok(dto);
        } catch (NotFoundException e) {
            LOGGER.error("Merch product could not be found {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    @PermitAll
    @GetMapping(path = "/search")
    public Stream<MerchInfoDto> searchMerchProducts(@RequestBody SearchForMerchDto dto) throws ValidationException {

        String userEmail = getCurrentUserEmailIfAvailable(); //email if user, null if not
        LOGGER.info("Searching merch with filters: filters={}", dto);

        try {
            return merchProductService.getMerchProductsByFilters(dto, userEmail);
        } catch (ValidationException e) {
            throw new RuntimeException(e);
        }
    }

    private String getCurrentUserEmailIfAvailable() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
            && authentication.isAuthenticated()
            && !(authentication instanceof AnonymousAuthenticationToken)) {

            return authentication.getName(); // usually the email or username
        }

        return null; // no user or anonymous
    }

}
