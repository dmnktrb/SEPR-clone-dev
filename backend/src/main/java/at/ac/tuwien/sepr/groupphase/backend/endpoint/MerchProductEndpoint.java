package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseWithLoyaltyPointsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseMerchandiseMixedDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MerchProductDetailDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForMerchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.MerchProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.PermitAll;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.List;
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
    @PostMapping("/search")
    @Operation(summary = "Search Merchandise of user by input")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved Merch"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<List<MyMerchandiseDto>> getMyMerchandiseByInput(@RequestBody SearchMyTicketsDto searchForEventsDto) throws ValidationException {
        LOGGER.info("POST /api/v1/merch/search/{}", searchForEventsDto);
        LOGGER.debug("request parameters: {}", searchForEventsDto);
        List<MyMerchandiseDto> myMerchandiseDtos = merchProductService.getMyMerchandise(searchForEventsDto);
        return ResponseEntity.ok(myMerchandiseDtos);
    }

    @Secured("ROLE_USER")
    @GetMapping(path = "/searchForUsers")
    public Stream<MerchInfoDto> searchMerchProductsForUsers(
        @RequestParam(name = "productName", defaultValue = "", required = false) String productName,
        @RequestParam(name = "artistName", defaultValue = "", required = false) String artistName,
        @RequestParam(name = "maxPrice", defaultValue = "-1", required = false) Long maxPrice,
        @RequestParam(name = "category", defaultValue = "", required = false) String category,
        @RequestParam(name = "isReward", defaultValue = "false") boolean isReward
    ) throws ValidationException {
        LOGGER.info("Searching merch with filters: artistName={}, maxPrice={}, category={}, isReward={}", artistName, maxPrice, category, isReward);

        if (artistName == "") {
            artistName = null;
        }

        if (productName == "") {
            productName = null;
        }

        if (maxPrice == -1L) {
            maxPrice = null;
        }

        if (category == "") {
            category = null;
        }

        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        SearchForMerchDto dto = new SearchForMerchDto(productName, artistName, maxPrice, category, isReward);

        try {
            return merchProductService.getMerchProductsByFilters(dto, userEmail);
        } catch (ValidationException e) {
            throw new RuntimeException(e);
        }
    }


    @PermitAll
    @GetMapping(path = "/search")
    public Stream<MerchInfoDto> searchMerchProducts(
        @RequestParam(name = "productName", defaultValue = "", required = false) String productName,
        @RequestParam(name = "artistName", defaultValue = "", required = false) String artistName,
        @RequestParam(name = "maxPrice", defaultValue = "-1", required = false) Long maxPrice,
        @RequestParam(name = "category", defaultValue = "", required = false) String category,
        @RequestParam(name = "isReward", defaultValue = "false") boolean isReward
    ) throws ValidationException {
        LOGGER.info("Searching merch with filters: artistName={}, maxPrice={}, category={}, isReward={}", artistName, maxPrice, category, isReward);

        if (artistName == "") {
            artistName = null;
        }

        if (productName == "") {
            productName = null;
        }

        if (maxPrice == -1L) {
            maxPrice = null;
        }

        if (category == "") {
            category = null;
        }

        String userEmail = null;
        SearchForMerchDto dto = new SearchForMerchDto(productName, artistName, maxPrice, category, isReward);

        try {
            return merchProductService.getMerchProductsByFilters(dto, userEmail);
        } catch (ValidationException e) {
            throw new RuntimeException(e);
        }
    }

    @PermitAll
    @GetMapping(value = "/all")
    @Operation(
        summary = "Get all MerchProduts",
        description = "Returns a list of all MerchProducts in a simplified dto that are not sold out"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of merchProducts",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = SimplePerformanceDto.class)))),
    })
    public Stream<MerchInfoDto> getAllMerchProducts() {
        LOGGER.info("GET /api/v1/merch/all");
        return merchProductService.getAllMerchProducts();
    }

    @Secured("ROLE_USER")
    @PostMapping(value = "/buy/card")
    @Operation(
        summary = "Buy a MechProduct with a PaymentCard",
        description = "Create a merchProduct Order and validate payment information"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Order succesfully created and Payment Details succesfully validated"
            ),
        @ApiResponse(
            responseCode = "404",
            description = "User that made order is not found or merchProducts in the order are not found"
            ),
        @ApiResponse(
            responseCode = "400",
            description = "Validation has failed"
            )
    })
    public void buyMerchProductWithPaymentCard(@RequestBody PurchaseMerchandiseDto purchaseMerchandiseDto) {
        LOGGER.info("POST /api/v1/merch/buy/PaymentCard", purchaseMerchandiseDto);
        try {
            merchProductService.buyMerchProductWithPaymentCard(purchaseMerchandiseDto);
        } catch (NotFoundException | UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (ValidationException | MessagingException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @Secured("ROLE_USER")
    @PostMapping(value = "/buy/points")
    @Operation(
        summary = "Buy a MechProduct with loyalty points",
        description = "Create a merchProduct Order and validate amount of points"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Order succesfully created"
            ),
        @ApiResponse(
            responseCode = "404",
            description = "User that made order is not found or merchProducts in the order are not found"
            ),
        @ApiResponse(
            responseCode = "400",
            description = "Validation has failed"
            )
    })
    public void buyMerchProductWithLoyaltyPoints(@RequestBody PurchaseMerchandiseWithLoyaltyPointsDto purchaseMerchandiseWithLoyaltyPointsDto) {
        LOGGER.info("POST /api/v1/merch/buy/points", purchaseMerchandiseWithLoyaltyPointsDto);
        try {
            merchProductService.buyMerchProductWithLoyaltyPoints(purchaseMerchandiseWithLoyaltyPointsDto);
        } catch (NotFoundException | UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (ValidationException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    @PermitAll
    @GetMapping(value = "/{id}/image")
    @Operation(
        summary = "Get image of NewsPage by ID",
        description = "Returns a single image (byte[]) linked to a NewsPage."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Image successfully retrieved",
            content = @Content(mediaType = "image/jpeg")),
        @ApiResponse(responseCode = "404", description = "product not found")
    })
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id) throws ValidationException {
        try {
            Image image = this.merchProductService.findOneImageLinkedToMerchProductByItsId(id);
            if (image == null) {
                return null;
            }
            return ResponseEntity
                .ok()
                .contentType(MediaType.parseMediaType(image.getFiletype()))
                .body(image.getData());
        } catch (NotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }

    @Secured("ROLE_USER")
    @PostMapping(value = "/buy/mixed")
    @Operation(
        summary = "Buy all possible merch articles with loyalty points and the rest with a paymentCard",
        description = "Create a merchProduct Order and validate amount of points and payment card"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Order succesfully created"
            ),
        @ApiResponse(
            responseCode = "404",
            description = "User that made order is not found or merchProducts in the order are not found"
            ),
        @ApiResponse(
            responseCode = "400",
            description = "Validation has failed"
            )
    })
    public void buyMerchProductsWithLoyaltyPointsAndPaymentCard(@RequestBody PurchaseMerchandiseMixedDto purchaseMerchandiseMixedDto) {
        LOGGER.info("POST /api/v1/merch/buy/points", purchaseMerchandiseMixedDto);
        try {
            merchProductService.buyMerchProductsWithLoyaltyPointsAndPaymentCard(purchaseMerchandiseMixedDto);
        } catch (NotFoundException | UsernameNotFoundException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.NOT_FOUND;
            throw new ResponseStatusException(status, e.getMessage(), e);
        } catch (ValidationException | MessagingException e) {
            LOGGER.warn(e.getMessage());
            HttpStatus status = HttpStatus.BAD_REQUEST;
            throw new ResponseStatusException(status, e.getMessage(), e);
        }
    }
}
