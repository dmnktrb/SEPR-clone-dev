package at.ac.tuwien.sepr.groupphase.backend.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageCreationResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;


import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.multipart.MultipartFile;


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

    @PermitAll
    @GetMapping
    @Operation(
        summary = "Get all NewsPages (simple view)",
        description = "Returns a list of all news pages with minimal information (SimpleNewsPageDto)."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "List of news pages",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = SimpleNewsPageDto.class))))
    })
    public List<SimpleNewsPageDto> findAll() {
        LOGGER.info("GET /api/v1/newsPages");
        return newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findAll());
    }

    @PermitAll
    @GetMapping(path = "/notDraft")
    @Operation(
        summary = "Get all non-draft NewsPages",
        description = "Returns a list of all NewsPages that are published (not drafts)."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "List of non-draft news pages",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = NewsPageCreationResponseDto.class))))
    })
    public List<NewsPageCreationResponseDto> findAllNotDraft() {
        LOGGER.info("GET /api/v1/newsPages/notDraft");
        return newsPageService.findAllNotDraft();
    }

    @PermitAll
    @GetMapping(path = "/simple")
    @Operation(
        summary = "Get all NewsPages with image and event references",
        description = "Returns NewsPages mapped to NewsPageCreationResponseDto, including image and event references."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "List of NewsPages with extended response data",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = NewsPageCreationResponseDto.class))))
    })
    public List<NewsPageCreationResponseDto> findAllResponseDto() {
        LOGGER.info("GET /api/v1/newsPages/simple");
        List<SimpleNewsPageDto> newspages = newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findAllWithImages());
        List<NewsPageCreationResponseDto> responseDtos = new ArrayList<>();
        for (SimpleNewsPageDto newspage : newspages) {
            responseDtos.add(this.newsPageMapper.mapToResponseDto(newspage));
        }
        return responseDtos;
    }

    @PermitAll
    @GetMapping(path = "/image/{id}")
    @Operation(
        summary = "Get image of NewsPage by ID",
        description = "Returns a single image (byte[]) linked to a NewsPage."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Image successfully retrieved",
            content = @Content(mediaType = "image/jpeg")),
        @ApiResponse(responseCode = "404", description = "Image not found")
    })
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id) throws ValidationException {
        Image image = this.newsPageService.findOneImageLinkedToNewsPageByItsId(id);
        return ResponseEntity
            .ok()
            .contentType(MediaType.parseMediaType(image.getFiletype()))
            .body(image.getData());
    }

    @Secured("ROLE_USER")
    @GetMapping(path = "events/{id}")
    @Operation(
        summary = "Get events linked to a NewsPage",
        description = "Returns an array of BasicEventInfoDto objects linked to a NewsPage.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Events successfully retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = BasicEventInfoDto.class)))),
        @ApiResponse(responseCode = "404", description = "NewsPage or events not found")
    })
    public BasicEventInfoDto[] getEvents(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("GET /api/v1/events/{id}");
        return this.newsPageService.getEvents(id);
    }

    @PermitAll
    @GetMapping(value = "/{id}")
    @Operation(
        summary = "Get detailed NewsPage by ID",
        description = "Fetches a NewsPage with full details."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Detailed NewsPage found",
            content = @Content(schema = @Schema(implementation = DetailedNewsPageDto.class))),
        @ApiResponse(responseCode = "404", description = "NewsPage not found")
    })
    public DetailedNewsPageDto find(@PathVariable(name = "id") Long id) throws ValidationException {
        LOGGER.info("GET /api/v1/newsPages/{}", id);
        return newsPageMapper.newsPageToDetailedNewsPageDto(newsPageService.findOne(id));
    }

    @PermitAll
    @GetMapping(value = "/{id}/simple")
    @Operation(
        summary = "Get NewsPage as ResponseDto by ID",
        description = "Fetches a NewsPage and maps it to NewsPageCreationResponseDto."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "NewsPageCreationResponseDto retrieved",
            content = @Content(schema = @Schema(implementation = NewsPageCreationResponseDto.class))),
        @ApiResponse(responseCode = "404", description = "NewsPage not found")
    })
    public NewsPageCreationResponseDto findResponseDto(@PathVariable(name = "id") Long id) throws ValidationException {
        LOGGER.info("GET /api/v1/newsPages/id/simple");
        DetailedNewsPageDto newsPageDto = newsPageMapper.newsPageToDetailedNewsPageDto(newsPageService.findOneWithImages(id));
        return this.newsPageMapper.mapToResponseDto(newsPageDto);
    }

    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Create a new NewsPage",
        description = "Creates a new NewsPage with optional images and event links using multipart form data.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "NewsPage successfully created",
            content = @Content(schema = @Schema(implementation = NewsPageCreationResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public NewsPageCreationResponseDto create(
        @RequestParam("id") Long id,
        @RequestParam("title") String title,
        @RequestParam("summary") String summary,
        @RequestParam("text") String text,
        @RequestParam("isDraft") boolean isDraft,
        @RequestParam(value = "filetype", required = false) List<String> filetypes,
        @RequestParam(value = "image", required = false) MultipartFile[] image,
        @RequestParam("eventIds") String eventIdsJson) throws IOException, ValidationException {

        LOGGER.info("POST /api/v1/newsPages - id: {}, title: {}, summary: {}, text: {}, isDraft: {}, filetype: {}, eventIdsJson: {}",
            id, title, summary, text, isDraft, filetypes, eventIdsJson);

        if (image == null) {
            image = new MultipartFile[0];
            filetypes = new ArrayList<>();
        }

        DetailedNewsPageDto newspageDto = this.newsPageMapper.mapToDetailedNewsPageDto(id, title, summary, text, isDraft, image, filetypes, eventIdsJson);
        DetailedNewsPageDto savedNewsPage = this.newsPageService.publishNewsPage(newspageDto);
        return this.newsPageMapper.mapToResponseDto(savedNewsPage);
    }

    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Update an existing NewsPage",
        description = "Updates a NewsPage and optionally replaces images using multipart form data.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "NewsPage successfully updated",
            content = @Content(schema = @Schema(implementation = NewsPageCreationResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public NewsPageCreationResponseDto update(
        @RequestParam("id") Long id,
        @RequestParam("title") String title,
        @RequestParam("summary") String summary,
        @RequestParam("text") String text,
        @RequestParam("isDraft") boolean isDraft,
        @RequestParam(value = "filetype", required = false) List<String> filetypes,
        @RequestParam(value = "NewImages", required = false) MultipartFile[] image,
        @RequestParam("alreadyExistingImages") List<Long> alreadyExistingImages,
        @RequestParam("eventIds") String eventIdsJson) throws IOException, ValidationException {

        LOGGER.info("PUT /api/v1/newsPages - id: {}, title: {}, summary: {}, text: {}, isDraft: {}, filetype: {}, eventIdsJson: {}",
            id, title, summary, text, isDraft, filetypes, eventIdsJson);

        if (image == null) {
            image = new MultipartFile[0];
            filetypes = new ArrayList<>();
        }

        DetailedNewsPageDto newspageDto = this.newsPageMapper.mapToDetailedNewsPageDto(id, title, summary, text, isDraft, image, filetypes, eventIdsJson);
        DetailedNewsPageDto changedNewsPage = this.newsPageService.saveChanges(newspageDto, alreadyExistingImages);
        return this.newsPageMapper.mapToResponseDto(changedNewsPage);
    }

    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PutMapping(path = "/changeImages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Change images of an existing NewsPage",
        description = "Adds or replaces images for an existing NewsPage.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Images successfully updated",
            content = @Content(schema = @Schema(implementation = NewsPageCreationResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public NewsPageCreationResponseDto changeImages(
        @RequestParam("id") Long id,
        @RequestParam(value = "filetypes", required = false) List<String> filetypes,
        @RequestParam(value = "NewImages", required = false) MultipartFile[] image
    ) throws IOException, ValidationException {
        LOGGER.info("PUT /api/v1/newsPages - id: {}, filetypes: {}", id, filetypes);
        DetailedNewsPageDto newsPageDto = this.newsPageMapper.mapToDetailedNewsPageDto(id, "TITLE", "SUMMARY", "TEXT", true, image, filetypes, null);
        DetailedNewsPageDto changedNewsPageWithImages = this.newsPageService.changeImages(newsPageDto);
        return this.newsPageMapper.mapToResponseDto(changedNewsPageWithImages);
    }

    @Secured("ROLE_ADMIN")
    @PutMapping(path = "/publish/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Publish a draft NewsPage",
        description = "Sets the publication date of a draft NewsPage to mark it as published.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Draft successfully published"),
        @ApiResponse(responseCode = "404", description = "NewsPage not found")
    })
    public void publish(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("PUT publishing /api/v1/newsPages/publish/{}", id);
        this.newsPageService.publishDraft(id);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Delete a NewsPage",
        description = "Deletes an entire NewsPage by its ID.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "NewsPage successfully deleted"),
        @ApiResponse(responseCode = "404", description = "NewsPage not found")
    })
    public void delete(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("DELETE /api/v1/newsPages/{}", id);
        newsPageService.delete(id);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping(path = "/image/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Delete a specific image from a NewsPage",
        description = "Deletes an image associated with a NewsPage by its image ID.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Image successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Image not found")
    })
    public void deleteImage(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("DELETE /api/v1/newsPages/image/{}", id);
        newsPageService.deleteImage(id);
    }

    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @PostMapping(value = "/unread")
    @Operation(
        summary = "Get unread NewsPages",
        description = "Returns all NewsPages not included in the provided list of read NewsPage IDs.",
        security = @SecurityRequirement(name = "apiKey")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "List of unread NewsPages",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = NewsPageCreationResponseDto.class)))),
        @ApiResponse(responseCode = "400", description = "Invalid ID list format")
    })
    public List<NewsPageCreationResponseDto> findUnread(@RequestBody Long[] ids) {
        List<NewsPage> list = newsPageService.findUnread(ids);
        List<NewsPageCreationResponseDto> responseDtos = new ArrayList<>();

        for (NewsPage newsPage : list) {
            Long[] imageIds = newsPage.getImages() != null
                ? newsPage.getImages().stream().map(Image::getId).toArray(Long[]::new)
                : new Long[0];

            Long[] eventIds = newsPage.getEvents() != null
                ? newsPage.getEvents().stream().map(Event::getId).toArray(Long[]::new)
                : new Long[0];

            NewsPageCreationResponseDto dto = new NewsPageCreationResponseDto.Builder()
                .withId(newsPage.getId())
                .withTitle(newsPage.getTitle())
                .withSummary(newsPage.getSummary())
                .withText(newsPage.getText())
                .withDraft(newsPage.getIsDraft())
                .withImageIds(imageIds)
                .withEventIds(eventIds)
                .withPublishedAt(newsPage.getPublishedAt())
                .build();

            responseDtos.add(dto);
        }
        return responseDtos;
    }
}
