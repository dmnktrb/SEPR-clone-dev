package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageCreationResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageInquiryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;


import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface NewsPageMapper {

    @Named("simpleNewsPage")
    SimpleNewsPageDto newsPageToSimpleNewsPageDto(NewsPage newsPage);

    /**
     * This is necessary since the SimpleNewsPageDto misses the text property and the collection mapper can't handle
     * missing fields.
     **/
    @IterableMapping(qualifiedByName = "simpleNewsPage")
    List<SimpleNewsPageDto> newsPageToSimpleNewsPageDto(List<NewsPage> newsPage);

    @Mapping(target = "eventIds", expression = "java(newsPage.getEvents() != null ? newsPage.getEvents().stream().map(e -> e.getId()).toArray(Long[]::new) : new Long[0])")
    DetailedNewsPageDto newsPageToDetailedNewsPageDto(NewsPage newsPage);

    NewsPage detailedNewsPageDtoToNewsPage(DetailedNewsPageDto detailedNewsPageDto);

    NewsPage newsPageInquiryDtoToNewsPage(NewsPageInquiryDto newsPageInquiryDto);

    NewsPageInquiryDto newsPageToNewsPageInquiryDto(NewsPage newsPage);

    /**
     * Converts DetailedNewsPageDto to NewsPage entity and resolves event references from repository.
     */
    default NewsPage mapForSaving(DetailedNewsPageDto dto, EventRepository eventRepository) {
        NewsPage entity = new NewsPage();
        entity.setId(dto.getId() == 0L ? null : dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setSummary(dto.getSummary());
        entity.setText(dto.getText());

        List<Image> images = dto.getImages();
        for (Image image : images) {
            image.setNewsPage(entity);
        }
        entity.setImages(images);

        entity.setEvents(Arrays.stream(dto.getEventIds())
            .map(id -> eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found: " + id)))
            .collect(Collectors.toSet()));

        entity.setPublishedAt(dto.getPublishedAt());
        entity.setIsDraft(dto.isDraft());
        return entity;
    }

    /**
     * Converts a NewsPage entity to a DetailedNewsPageDto after save/update.
     */
    default DetailedNewsPageDto mapForReturnAfterSaving(NewsPage newsPage) {
        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(newsPage.getId());
        dto.setTitle(newsPage.getTitle());
        dto.setSummary(newsPage.getSummary());
        dto.setText(newsPage.getText());
        dto.setImages(
            newsPage.getImages().stream()
                .map(img -> {
                    Image image = new Image();
                    image.setId(img.getId());
                    return image;
                })
                .collect(Collectors.toList()));
        dto.setPublishedAt(newsPage.getPublishedAt());
        dto.setDraft(newsPage.getIsDraft());

        if (newsPage.getEvents() != null) {
            dto.setEventIds(
                newsPage.getEvents().stream()
                    .map(Event::getId)
                    .toArray(Long[]::new));
        } else {
            dto.setEventIds(new Long[0]);
        }
        return dto;
    }

    /**
     * Maps multipart input into a DetailedNewsPageDto (used for POST/PUT endpoints).
     */
    default DetailedNewsPageDto mapToDetailedNewsPageDto(
        Long id,
        String title,
        String summary,
        String text,
        boolean isDraft,
        MultipartFile[] image,
        List<String> filetypes,
        String eventIdsJson
    ) throws IOException {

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

    /**
     * Converts a DetailedNewsPageDto to a NewsPageCreationResponseDto.
     */
    default NewsPageCreationResponseDto mapToResponseDto(DetailedNewsPageDto dto) {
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

    /**
     * Converts a SimpleNewsPageDto to a NewsPageCreationResponseDto.
     */
    default NewsPageCreationResponseDto mapToResponseDto(SimpleNewsPageDto dto) {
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
}
