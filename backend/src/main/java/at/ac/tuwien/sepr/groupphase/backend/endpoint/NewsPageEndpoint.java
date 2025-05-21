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

    /**
     * Retrieves all news pages as simple DTOs.
     */
    @PermitAll
    @GetMapping
    @Operation(summary = "Get list of newsPage without details")
    public List<SimpleNewsPageDto> findAll() {
        LOGGER.info("GET /api/v1/newsPages");
        return newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findAll());
    }

    @PermitAll
    @GetMapping(path = "/notDraft")
    @Operation(summary = "Gest a simplified list of all NewsPages that are not frafts")
    public List<NewsPageCreationResponseDto> findAllNotDraft() {
        LOGGER.info("GET /api/v1/newsPages/notDraft");
        return newsPageService.findAllNotDraft();
    }

    /**
     * Retrieves all news pages and maps them into response DTOs with image and event references.
     */
    @PermitAll
    @GetMapping(path = "/simple")
    @Operation(summary = "Get list of newsPage without details")
    public List<NewsPageCreationResponseDto> findAllResponseDto() {
        LOGGER.info("GET /api/v1/newsPages/simple");
        List<SimpleNewsPageDto> newspages = newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findAllWithImages());
        List<NewsPageCreationResponseDto> responseDtos = new ArrayList<>();
        for (SimpleNewsPageDto newspage : newspages) {
            responseDtos.add(this.newsPageMapper.mapToResponseDto(newspage));
        }
        return responseDtos;
    }

    /**
     * Returns a specific image blob for a news page image.
     */
    @PermitAll
    @GetMapping(path = "/image/{id}")
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id) throws ValidationException {
        Image image = this.newsPageService.findOneImageLinkedToNewsPageByItsId(id);
        return ResponseEntity
            .ok()
            .contentType(MediaType.parseMediaType(image.getFiletype()))
            .body(image.getData());
    }

    /**
     * Retrieves all events linked to a specific news page.
     */
    @Secured("ROLE_USER")
    @GetMapping(path = "events/{id}")
    public BasicEventInfoDto[] getEvents(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("GET /api/v1/events/{id}");
        return this.newsPageService.getEvents(id);
    }

    /**
     * Gets detailed information about a single news page by ID.
     */
    @PermitAll
    @GetMapping(value = "/{id}")
    @Operation(summary = "Get detailed information about a specific newsPage")
    public DetailedNewsPageDto find(@PathVariable(name = "id") Long id) throws ValidationException {
        LOGGER.info("GET /api/v1/newsPages/{}", id);
        return newsPageMapper.newsPageToDetailedNewsPageDto(newsPageService.findOne(id));
    }

    /**
     * Retrieves a specific news page as a creation response DTO.
     */
    @PermitAll
    @GetMapping(value = "/{id}/simple")
    public NewsPageCreationResponseDto findResponseDto(@PathVariable(name = "id") Long id) throws ValidationException {
        LOGGER.info("GET /api/v1/newsPages/id/simple");
        DetailedNewsPageDto newsPageDto = newsPageMapper.newsPageToDetailedNewsPageDto(newsPageService.findOneWithImages(id));
        return this.newsPageMapper.mapToResponseDto(newsPageDto);
    }

    /**
     * Publishes a new news page using multipart form data.
     */
    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Publish a new newsPage", security = @SecurityRequirement(name = "apiKey"))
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

    /**
     * Updates an existing news page with new data and images.
     */
    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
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

    /**
     * Adds or replaces images for an existing news page.
     */
    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PutMapping(path = "/changeImages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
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

    /**
     * Publishes a draft news page by setting its published date.
     */
    @Secured("ROLE_ADMIN")
    @PutMapping(path = "/publish/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void publish(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("PUT publishing /api/v1/newsPages/publish/{}", id);
        this.newsPageService.publishDraft(id);
    }

    /**
     * Deletes a news page entirely.
     */
    @Secured("ROLE_ADMIN")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("DELETE /api/v1/newsPages/{}", id);
        newsPageService.delete(id);
    }

    /**
     * Deletes a specific image associated with a news page.
     */
    @Secured("ROLE_ADMIN")
    @DeleteMapping(path = "/image/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(@PathVariable("id") Long id) throws ValidationException {
        LOGGER.info("DELETE /api/v1/newsPages/image/{}", id);
        newsPageService.deleteImage(id);
    }

    /**
     * Returns all unread news pages by filtering out the IDs passed in the request body.
     *
     * @param ids IDs of news pages that the user has already read
     * @return list of NewsPageCreationResponseDto for unread pages
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @PostMapping(value = "/unread")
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
