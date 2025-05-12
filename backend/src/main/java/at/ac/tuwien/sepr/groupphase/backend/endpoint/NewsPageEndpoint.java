package at.ac.tuwien.sepr.groupphase.backend.endpoint;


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
import java.util.List;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
        @RequestParam("filetype") List<String> filetypes,
        @RequestParam("image") MultipartFile[] image,
        @RequestParam("eventIds") String eventIdsJson) throws IOException {
        LOGGER.info("PUT /api/v1/newsPages - id: {}, title: {}, summary: {}, text: {}, isDraft: {}, filetype: {}, eventIdsJson: {}",
            id, title, summary, text, isDraft, filetypes, eventIdsJson);
        DetailedNewsPageDto newspageDto = mapToDetailedNewsPageDto(id, title, summary, text, isDraft, image, filetypes, eventIdsJson);
        DetailedNewsPageDto changedNewsPage = this.newsPageService.saveChanges(newspageDto);
        return mapToResponseDto(changedNewsPage);
    }

    private DetailedNewsPageDto mapToDetailedNewsPageDto(Long id, String title, String summary, String text, boolean isDraft, MultipartFile[] image, List<String> filetypes, String eventIdsJson) throws IOException {
        DetailedNewsPageDto detailedNewsPageDto = new DetailedNewsPageDto();
        System.out.println(1);
        detailedNewsPageDto.setId(id);
        System.out.println(2);
        detailedNewsPageDto.setTitle(title);
        System.out.println(3);
        detailedNewsPageDto.setSummary(summary);
        System.out.println(4);
        detailedNewsPageDto.setText(text);
        System.out.println(5);
        detailedNewsPageDto.setDraft(isDraft);
        System.out.println(6);
        detailedNewsPageDto.setPublishedAt(null);
        System.out.println(7);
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
        System.out.println(8);
        ObjectMapper mapper = new ObjectMapper();
        System.out.println(9);
        if (eventIdsJson != null && !eventIdsJson.isBlank()) {
            Long[] ids = mapper.readValue(eventIdsJson, Long[].class);
            detailedNewsPageDto.setEventIds(ids.length == 0 ? new Long[0] : ids);
        } else {
            detailedNewsPageDto.setEventIds(new Long[0]);
        }
        System.out.println(10);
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
            .withImageIds(dto.getImages().stream().map(Image::getId).toArray(Long[]::new))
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
            .withImageIds(dto.getImages().stream().map(Image::getId).toArray(Long[]::new))
            .withEventIds(dto.getEventIds())
            .build();
    }

}
