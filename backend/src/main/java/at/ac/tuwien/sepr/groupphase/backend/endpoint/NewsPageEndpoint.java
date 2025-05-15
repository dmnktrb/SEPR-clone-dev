package at.ac.tuwien.sepr.groupphase.backend.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageCreationResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;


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

    @Secured("ROLE_USER")
    @GetMapping
    @Operation(summary = "Get list of newsPage without details", security = @SecurityRequirement(name = "apiKey"))
    public List<SimpleNewsPageDto> findAll() {
        LOGGER.info("GET /api/v1/newsPages");
        return newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findAll());
    }

    @Secured("ROLE_USER")
    @GetMapping(path = "/simple")
    @Operation(summary = "Get list of newsPage without details", security = @SecurityRequirement(name = "apiKey"))
    public List<NewsPageCreationResponseDto> findAllResponseDto() {
        LOGGER.info("GET /api/v1/newsPages/simple");
        List<SimpleNewsPageDto> newspages = newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findAllWithImages());
        List<NewsPageCreationResponseDto> responseDtos = new ArrayList<>();
        for (SimpleNewsPageDto newspage : newspages) {
            responseDtos.add(mapToResponseDto(newspage));
        }
        return responseDtos;
    }

    @Secured("ROLE_USER")
    @GetMapping(path = "/image/{id}")
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id) {
        Image image = this.newsPageService.findOneById(id);
        return ResponseEntity
            .ok()
            .contentType(MediaType.parseMediaType(image.getFiletype()))
            .body(image.getData());
    }

    @Secured("ROLE_USER")
    @GetMapping(path = "events/{id}")
    public BasicEventInfoDto[] getEvets(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/events/{id}");
        return this.newsPageService.getEvents(id);
    }


    @Secured("ROLE_USER")
    @GetMapping(value = "/{id}")
    @Operation(summary = "Get detailed information about a specific newsPage", security = @SecurityRequirement(name = "apiKey"))
    public DetailedNewsPageDto find(@PathVariable(name = "id") Long id) {
        LOGGER.info("GET /api/v1/newsPages/{}", id);
        return newsPageMapper.newsPageToDetailedNewsPageDto(newsPageService.findOne(id));
    }

    @Secured("ROLE_ADMIN")
    @GetMapping(value = "/{id}/simple")
    public NewsPageCreationResponseDto findResponseDto(@PathVariable(name = "id") Long id) {
        LOGGER.info("GET /api/v1/newsPages/id/simple");
        DetailedNewsPageDto newsPageDto = newsPageMapper.newsPageToDetailedNewsPageDto(newsPageService.findOneWithImages(id));
        System.out.println(Arrays.toString(newsPageDto.getEventIds()));
        return mapToResponseDto(newsPageDto);
    }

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
        @RequestParam("filetype") List<String> filetypes,
        @RequestParam("image") MultipartFile[] image,
        @RequestParam("eventIds") String eventIdsJson) throws IOException {
        LOGGER.info("POST /api/v1/newsPages - id: {}, title: {}, summary: {}, text: {}, isDraft: {}, filetype: {}, eventIdsJson: {}",
            id, title, summary, text, isDraft, filetypes, eventIdsJson);
        DetailedNewsPageDto newspageDto = mapToDetailedNewsPageDto(id, title, summary, text, isDraft, image, filetypes, eventIdsJson);
        DetailedNewsPageDto savedNewsPage =  this.newsPageService.publishNewsPage(newspageDto);
        return mapToResponseDto(savedNewsPage);
    }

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
        @RequestParam("eventIds") String eventIdsJson) throws IOException {
        LOGGER.info("PUT /api/v1/newsPages - id: {}, title: {}, summary: {}, text: {}, isDraft: {}, filetype: {}, eventIdsJson: {}",
            id, title, summary, text, isDraft, filetypes, eventIdsJson);
        List<Long> idsOfImagesAlreadyHere = alreadyExistingImages;
        if (image == null) {
            image = new MultipartFile[0];
            filetypes = new ArrayList<>();
        }
        DetailedNewsPageDto newspageDto = mapToDetailedNewsPageDto(id, title, summary, text, isDraft, image, filetypes, eventIdsJson);
        DetailedNewsPageDto changedNewsPage = this.newsPageService.saveChanges(newspageDto, idsOfImagesAlreadyHere);
        return mapToResponseDto(changedNewsPage);
    }

    @Secured("ROLE_ADMIN")
    @ResponseStatus(HttpStatus.CREATED)
    @PutMapping(path = "/changeImages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public NewsPageCreationResponseDto changeImages(
        @RequestParam("id") Long id,
        @RequestParam(value = "filetypes", required = false) List<String> filetypes,
        @RequestParam(value = "NewImages", required = false) MultipartFile[] image
    ) throws IOException {
        LOGGER.info("PUT /api/v1/newsPages - id: {}, filetypes: {}", id, filetypes);
        DetailedNewsPageDto newsPageDto = mapToDetailedNewsPageDto(id, "", "", "", true, image, filetypes, null);
        DetailedNewsPageDto changedNewsPageWithImages = this.newsPageService.changeImages(newsPageDto);
        return mapToResponseDto(changedNewsPageWithImages);
    }

    @Secured("ROLE_ADMIN")
    @PutMapping(path = "/publish/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void publish(@PathVariable("id") Long id) {
        LOGGER.info("PUT publishing /api/v1/newsPages/publish/{}", id);
        this.newsPageService.publishDraft(id);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        LOGGER.info("DELETE /api/v1/newsPages/{}", id);
        newsPageService.delete(id);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping(path = "/image/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(@PathVariable("id") Long id) {
        LOGGER.info("DELETE /api/v1/newsPages/image/{}", id);
        newsPageService.deleteImage(id);
    }


    private DetailedNewsPageDto mapToDetailedNewsPageDto(Long id, String title, String summary, String text, boolean isDraft, MultipartFile[] image, List<String> filetypes, String eventIdsJson) throws IOException {
        DetailedNewsPageDto detailedNewsPageDto = new DetailedNewsPageDto();
        detailedNewsPageDto.setId(id);
        detailedNewsPageDto.setTitle(title);
        detailedNewsPageDto.setSummary(summary);
        detailedNewsPageDto.setText(text);
        detailedNewsPageDto.setDraft(isDraft);
        detailedNewsPageDto.setPublishedAt(null);
        if (image != null && filetypes != null && filetypes.size() == image.length) {
            List<Image> images = new ArrayList<>();

            for (int i = 0; i < image.length; i++) {
                Image newImage = new Image();
                newImage.setData(image[i].getBytes());
                newImage.setFiletype(filetypes.get(i));
                images.add(newImage);
            }
            detailedNewsPageDto.setImages(images);
        }
        ObjectMapper mapper = new ObjectMapper();
        if (eventIdsJson != null && !eventIdsJson.isBlank()) {
            Long[] ids = mapper.readValue(eventIdsJson, Long[].class);
            detailedNewsPageDto.setEventIds(ids.length == 0 ? new Long[0] : ids);
        } else {
            detailedNewsPageDto.setEventIds(new Long[0]);
        }
        return detailedNewsPageDto;
    }

    private NewsPageCreationResponseDto mapToResponseDto(DetailedNewsPageDto dto) {
        return new NewsPageCreationResponseDto.Builder()
            .withId(dto.getId())
            .withTitle(dto.getTitle())
            .withSummary(dto.getSummary())
            .withText(dto.getText())
            .withDraft(dto.isDraft())
            .withPublishedAt(dto.getPublishedAt())
            .withImageIds(
                Optional.ofNullable(dto.getImages())
                    .orElse(List.of())
                    .stream()
                    .map(Image::getId)
                    .toArray(Long[]::new)
            )
            .withEventIds(dto.getEventIds())
            .build();
    }

    private NewsPageCreationResponseDto mapToResponseDto(SimpleNewsPageDto dto) {
        return new NewsPageCreationResponseDto.Builder()
            .withId(dto.getId())
            .withTitle(dto.getTitle())
            .withSummary(dto.getSummary())
            .withDraft(dto.isDraft())
            .withPublishedAt(dto.getPublishedAt())
            .withImageIds(
                Optional.ofNullable(dto.getImages())
                    .orElse(List.of())
                    .stream()
                    .map(Image::getId)
                    .toArray(Long[]::new)
            )
            .withEventIds(dto.getEventIds())
            .build();
    }


    /**
     * Gets all the newspages a user has not read yet.
     *
     * @param ids all the ids of the newspages the user has already red.
     * @return a list of newspages that the user has not read yet.
     */
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    @PostMapping(value = "/unread")
    public List<SimpleNewsPageDto> findUnread(@RequestBody Long[] ids) {
        return newsPageMapper.newsPageToSimpleNewsPageDto(newsPageService.findUnread(ids));
    }


}
