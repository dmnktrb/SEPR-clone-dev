package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageInquiryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;

import jakarta.validation.Valid;
import java.lang.invoke.MethodHandles;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/newsPages")
public class NewsPageEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NewsPageService newsPageService;
    private final NewsPageMapper newsPageMapper;

    @Autowired
    public NewsPageEndpoint(NewsPageService newsPageService, NewsPageMapper newsPageMapper) {
        this.newsPageService = newsPageService;
        this.newsPageMapper = newsPageMapper;
    }

    @Secured("ROLE_USER")
    @GetMapping
    @Operation(summary = "Get list of newsPage without details", security = @SecurityRequirement(name = "apiKey"))
    public List<SimpleNewsPageDto> findAll() {
        LOGGER.info("GET /api/v1/newsPages");
        return newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findAll());
    }

    @Secured("ROLE_USER")
    @GetMapping(value = "/{id}")
    @Operation(summary = "Get detailed information about a specific newsPage", security = @SecurityRequirement(name = "apiKey"))
    public DetailedNewsPageDto find(@PathVariable(name = "id") Long id) {
        LOGGER.info("GET /api/v1/newsPages/{}", id);
        return newsPageMapper.newsPageToDetailedNewsPageDto(newsPageService.findOne(id));
    }

    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    @Operation(summary = "Publish a new newsPage", security = @SecurityRequirement(name = "apiKey"))
    public DetailedNewsPageDto create(@Valid @RequestBody NewsPageInquiryDto newsPageDto) {
        LOGGER.info("POST /api/v1/newsPages body: {}", newsPageDto);
        return newsPageMapper.newsPageToDetailedNewsPageDto(
            newsPageService.publishNewsPage(newsPageMapper.newsPageInquiryDtoToNewsPage(newsPageDto)));
    }

    /**
     * Gets all the newspages a user has not read yet.
     *
     * @param readIds all the ids of the newspages the user has already red.
     * @return a list of newspages that the user has not read yet.
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping(value = "/unread")
    public List<SimpleNewsPageDto>  findUnread(@Valid @RequestBody Long[] readIds) {
        LOGGER.info("GET /api/v1/newsPages/unread");
        return newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findUnread(readIds));
    }

}
